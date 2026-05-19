package com.myclass.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubjectResponse implements Response{

    private String subjectCode;
    private String subjectName;
    private String courseName;
    private Integer semester;
    private String departmentName;
    private String numberOfPeriods;
//    private List<?> modules;
    private String textBooks;
    private String referenceBooks;
    private Integer creditPoints;
    private String subjectType;

}
