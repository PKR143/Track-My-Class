package com.myclass.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class TeacherResponse implements Response{

    private Long id;
    private String registrationNumber;
    private String name;
    private String departmentName;
    private String gender;
    private String specification;
    private String qualification;
    private String contact;


}
