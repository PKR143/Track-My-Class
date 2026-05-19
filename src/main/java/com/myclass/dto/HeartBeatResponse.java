package com.myclass.dto;

import lombok.Data;

@Data
public class HeartBeatResponse {
    private String api;
    private Long reqMsgId;
    private String ts;
    private String serviceName;
    private String status;
    private String statusCode;
    private String message;

}