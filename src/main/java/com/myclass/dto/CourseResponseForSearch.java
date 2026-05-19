package com.myclass.dto;

import com.myclass.entity.DepartmentEntity;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CourseResponseForSearch implements Response{

    private Long id;

    private String courseCode;

    private String courseName;

    private Integer durationYears;

    private Integer durationSemesters;

    private Double totalFees;

    private DepartmentEntity department;

    private Boolean isActive;

}
