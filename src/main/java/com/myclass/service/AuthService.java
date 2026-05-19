package com.myclass.service;

import com.myclass.dto.*;

public interface AuthService {
    void signUp(SignUpRequest request);
    LoginResponse login(LoginRequest request);
    String generateOtp(String email);
    void changePassword(PasswordChangeRequest request);
    void resetPassword(ResetPasswordRequest request);
    HeartBeatResponse checkHeartBeat();
}
