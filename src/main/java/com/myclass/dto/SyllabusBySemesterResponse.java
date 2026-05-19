package com.myclass.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class SyllabusBySemesterResponse implements Response{

    private Integer semester;
    private String courseName;
    private List<SubjectWithModulesResponse> subjects;

}
