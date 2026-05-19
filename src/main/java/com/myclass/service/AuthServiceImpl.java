package com.myclass.service;

import com.myclass.dto.*;
import com.myclass.entity.OtpToken;
import com.myclass.entity.UserEntity;
import com.myclass.exception.StudentException;
import com.myclass.repository.OtpTokenRepo;
import com.myclass.repository.UserRepo;
import com.myclass.util.Util;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.net.Socket;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    @Value("${server.port}")
    private int port;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    UserDetailsService userDetailsService;

    @Autowired
    JwtService jwtService;

    @Autowired
    OtpTokenRepo otpTokenRepo;

    @Autowired
    MailService mailService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(5);


    @Override
    @Transactional
    public void signUp(SignUpRequest request) {
        request.setPassword(encoder.encode(request.getPassword()));
        log.info("Processing User signup request: {}",request);
        Optional<UserEntity> userOpt = userRepo.findByUsername(request.getUsername());

        if(userOpt.isPresent()){
            log.info("Username already exists!");
            throw new StudentException("AUTH_ERR_001","Username already exists!");
        }

        if(userRepo.existsByEmail(request.getEmail())){
            log.info("Email already exists!");
            throw new StudentException("AUTH_ERR_004","Email already exists!");
        }

        UserEntity user = UserEntity.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .email(request.getEmail())
                .role(request.getRole())
                .build();

        user = userRepo.save(user);
        log.info("New User inserted successfully: {}",user.getUsername());

//        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
//        String accessToken = jwtService.generateToken(userDetails);
//        String refreshToken = jwtService.generateRefreshToken(userDetails);

    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Optional<UserEntity> userOpt = userRepo.findByUsername(request.getUsername());
        if(userOpt.isEmpty()){
            log.info("Invalid Username provided: {}",request.getUsername());
            throw new StudentException("AUTH_ERR_002","Invalid Username or Password!");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        log.info("{} log in successful",request.getUsername());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .code("200")
                .message("Login Successful!")
                .username(request.getUsername())
                .build();
    }

    @Override
    @Transactional
    public String generateOtp(String username) {
        if(username == null || username.isEmpty()){
            log.warn("username can't be null or empty");
            throw new StudentException("400","username id is required.");
        }

        UserEntity user = userRepo.findByUsername(username).orElseThrow(()->new StudentException("-1","Something went wrong, please try again after some times"));

//        if(!userRepo.existsByEmail(email)){
//            log.warn("Invalid email provided!");
//            throw new StudentException("-1","Mail Id not Registered! please contact to admin.");
//        }



        if(user.getLastPasswordResetAt() != null && user.getLastPasswordResetAt().isEqual(LocalDate.now())){
            log.warn("Password reset can done only once per day.");
            throw new StudentException("-1","You can reset password tomorrow.");
        }

        String otp = String.format("%06d", new SecureRandom().nextInt(999999));

        otpTokenRepo.findTopByUserAndUsedFalse(user).ifPresent(token->{
            token.setUsed(true);
            otpTokenRepo.save(token);
        });

        OtpToken token = OtpToken.builder()
                .otpHash(encoder.encode(otp))
                .used(false)
                .expiryDate(LocalDateTime.now().plusMinutes(10))
                .user(user)
                .build();
        otpTokenRepo.save(token);

        executorService.submit(()->mailService.sendOtpMail(user.getEmail(), otp));

        String maskedMail = mailService.maskEmail(user.getEmail());
        log.info("{} OTP generated successfully, and sent to {}.",username,maskedMail);
        return maskedMail;
    }

    @Override
    @Transactional
    public void changePassword(PasswordChangeRequest request) {

        if(request.getUsername() == null || request.getOldPassword() == null || request.getNewPassword() == null){
            log.info("Invalid request provided.");
            throw new IllegalArgumentException("Invalid Argument provided!");
        }

        UserEntity user = userRepo.findByUsername(request.getUsername()).orElseThrow(()->new StudentException("-1", "Invalid User!"));

        if(!user.isFirstLogin()){
            log.info("{} Password already changed!!",user.getUsername());
            throw new StudentException("-1","Password has been already changed!");
        }

        if(!encoder.matches(request.getOldPassword(), user.getPassword())){
            log.info("Invalid Password provided!");
            throw new StudentException("-1","Invalid Password");
        }

        user.setPassword(encoder.encode(request.getNewPassword()));
        user.setFirstLogin(false);
        userRepo.save(user);

        log.info("{} password changed successfully.",request.getUsername());

    }


    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request){
        if(request == null){
            log.info("Reset password request can't be null.");
            throw new StudentException("-1","Something went wrong, please try again after sometimes.");
        }

        UserEntity user = userRepo.findByUsername(request.getUsername()).orElseThrow(()->new StudentException("-1","User Not Found!!"));

        OtpToken token = otpTokenRepo.findTopByUserAndUsedFalse(user).orElseThrow(()->new StudentException("-1","Otp not Found!!"));

        if(token.getExpiryDate().isBefore(LocalDateTime.now())){
            log.warn("Otp expired!");
            throw new StudentException("-1", "Otp Expired!");
        }

        if(!encoder.matches(request.getOtp(), token.getOtpHash())){
            log.warn("Otp mismatch!");
            throw new StudentException("-1","Otp Mismatch, please provide valid Otp");
        }

        token.setUsed(true);
        otpTokenRepo.save(token);

        user.setPassword(encoder.encode(request.getNewPassword()));
        user.setLastPasswordResetAt(LocalDate.now());
        user.setFirstLogin(false);
        userRepo.save(user);

        log.info("{} password reset successful.",request.getUsername());

    }



    @Override
    public HeartBeatResponse checkHeartBeat() {
        HeartBeatResponse response = new HeartBeatResponse();
        String serverIP = "127.0.0.1";
        int serverPort = port;
        Long DateTime = Long.valueOf(Util.generateUid());
        String ts = Util.generateTS();
        log.info(" Server status check. On this Port:" + serverPort);
        try {
            if (isServerRunning(serverIP, serverPort)) {
                log.info(" Server is running. On this Port:" + serverPort);
                log.info(" VM status: " + "Success");

                response.setApi("HbtChk");
                response.setReqMsgId(DateTime);
                response.setStatus("SUCCESS");
                response.setStatusCode("200");
                response.setTs(ts);
                response.setServiceName("STUDENT-SERVICE");
                response.setMessage("STUDENT-SERVICE SERVICE IS RUNNING ALRIGHT!!");
            } else {
                response.setApi("HbtChk");
                response.setReqMsgId(DateTime);
                response.setStatus("Failed");
                response.setStatusCode("-1");
                response.setTs(ts);
                response.setServiceName("STUDENT-SERVICE");
                response.setMessage("THE STUDENT-SERVICE SERVER IS DOWN!!");
                log.info(" Server is not running/the connection cannot be established." + serverPort);
            }
            return response;
        } catch (Exception e) {
            response.setApi("HbtChk");
            response.setReqMsgId(DateTime);
            response.setStatus("Failed");
            response.setStatusCode("-1");
            response.setServiceName("STUDENT-SERVICE");
            response.setTs(ts);
            response.setMessage("Exception Occurred while checking VM status check ");
            log.info(serverPort + "Exception Occurred while checking VM status check " + e.getMessage());
            return response;
        }
    }

    public boolean isServerRunning(String serverIP, int serverPort) {
        try (Socket socket = new Socket(serverIP, serverPort)) {
            log.info(" SERVER IS RUNNING FINE!!");
            return true;
        } catch (Exception e) {
            log.info(" Exception Occurred in Server check Time:" + e.getMessage());
            return false;
        }
    }

}
