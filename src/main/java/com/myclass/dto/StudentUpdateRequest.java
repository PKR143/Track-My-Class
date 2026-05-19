package com.myclass.dto;


import lombok.Data;

@Data
public class StudentUpdateRequest {
    private String firstName;
    private String middleName;
    private String lastName;
    private String address;
    private String contactNumber;
    private String email;
    private Long classId;
}
