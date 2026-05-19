package com.myclass.exception;

import lombok.Getter;

@Getter
public class StudentException extends RuntimeException{

    private String status;

    private String statusDesc;

    public StudentException(String code, String msg){
        super(msg);
        status = code;
        statusDesc = msg;
    }

}
