package com.myclass.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ModuleResponse implements Response{

    private String subjectName;
    private Integer moduleNumber;
    private String moduleName;
    private Integer semester;

}
