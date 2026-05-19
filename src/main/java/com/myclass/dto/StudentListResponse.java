package com.myclass.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data

public class StudentListResponse {
    private Long id;
    private String name;
    private String departmentName;
    private String courseName;
    private Integer age;
    private String address;
    private String contactNumber;
}
