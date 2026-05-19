package com.myclass.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class ResetPasswordRequest {

    private String username;
    private String otp;
    private String newPassword;

}
