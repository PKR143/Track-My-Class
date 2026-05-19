package com.myclass.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClassResponse implements Response {

    private Long id;
    private String className;
    private String section;
    private Integer semester;
    private Integer year;
    private String academicYear;
    private String courseCode;
    private String courseName;
    private Integer maxStudents;
    private Boolean isActive;
}