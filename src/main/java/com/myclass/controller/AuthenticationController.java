package com.myclass.controller;

import com.myclass.dto.*;
import com.myclass.service.AuthService;
import com.myclass.util.Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@Slf4j
public class AuthenticationController {

    @Autowired
    private AuthService authService;


    @PostMapping("/login")
    public ResponseEntity<GeneralResponse> login(
            @RequestBody
            LoginRequest request
    ){
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(Util.mapToGeneralResponse(response,"200","AUTHENTICATED"));
    }


    @PostMapping("/password/change")
    public ResponseEntity<GeneralResponse> changePassword(
            @RequestBody PasswordChangeRequest request
            ){
        authService.changePassword(request);
        return ResponseEntity.ok(Util.mapToGeneralResponse(null,"200","Password Changed Successfully."));
    }

    @PostMapping("/password/generateOtp")
    public ResponseEntity<GeneralResponse> generateOtp(
            @RequestParam String username
    ){
        String email = authService.generateOtp(username);
        return ResponseEntity.ok(Util.mapToGeneralResponse(null, "200", "Otp sent to registered mail id: "+email));
    }


    @PostMapping("/password/reset")
    public ResponseEntity<GeneralResponse> resetPassword(
            @RequestBody ResetPasswordRequest request
            ){
        authService.resetPassword(request);
        return ResponseEntity.ok(Util.mapToGeneralResponse(null,"200","Password reset Successful."));
    }

    @GetMapping("/HbtChk")
    public ResponseEntity<HeartBeatResponse> chkHbt(){
        return ResponseEntity.ok(authService.checkHeartBeat());
    }

    @PostMapping("/Admin")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> addAdmin(
            @RequestBody SignUpRequest request
    ){

        authService.signUp(request);
        return ResponseEntity.ok("OK");
    }

}
