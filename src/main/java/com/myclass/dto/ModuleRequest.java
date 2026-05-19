package com.myclass.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ModuleRequest{

    @NotNull
    private Integer semester;

    @NotBlank(message = "Please provide subject code!")
    private String subjectCode;

    @NotNull(message = "please provide the module number!!")
    private Integer moduleNumber;

    @NotNull(message = "please provide the number of periods for the module!")
    private Integer numberOfPeriods;

    @NotBlank(message = "please provide module name!!")
    private String moduleName;

    @NotNull(message = "please provide the course of contents!!")
    private String contents;

}