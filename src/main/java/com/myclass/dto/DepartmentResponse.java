package com.myclass.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class DepartmentResponse implements Response{

    private Long departmentId;
    private String departmentName;
    private String departmentCode;
    private String hodName;
    private Boolean isActive;

}
