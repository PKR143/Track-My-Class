package com.myclass.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class SubjectRequest {

    @NotBlank(message = "please provide department code!")
    private String departmentCode;
    @NotBlank(message = "please provide course code!")
    private String courseCode;
    @NotBlank(message = "please provide semester!")
    private String semester;
    @NotBlank(message = "please provide the subject code!!")
    private String subjectCode;
    @NotBlank(message = "please provide the subject name!")
    private String subjectName;

    private String textBooks;

    private String referenceBooks;

    @NotNull(message = "please provide credit points for the subject!!")
    private Integer creditPoints;
    @NotNull(message = "please provide the subject type (theory/practical)")
    private String subjectType;//theory or practical

}
