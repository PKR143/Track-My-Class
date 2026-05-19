package com.myclass.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor @Data @NoArgsConstructor @Builder
public class CourseResponse implements Response {

    private String courseId;

    private String courseCode;

    private String courseName;

    private Integer durationYears;

    private Boolean isActive;

}
