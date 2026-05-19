package com.myclass.dto;

import com.myclass.entity.ModuleEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class SubjectWithModulesResponse implements Response{

    private String subjectCode;
    private String subjectName;
    private String courseName;
    private Integer semester;
    private Integer credits;
    private Integer totalNumberOfPeriods;
    private String subjectType;
    private List<Modules> modules;

    @Data @AllArgsConstructor @NoArgsConstructor @Builder
    public static class Modules{
        private Integer moduleNumber;
        private String moduleName;
        private String contents;
        private Integer numberOfPeriods;
    }

}
