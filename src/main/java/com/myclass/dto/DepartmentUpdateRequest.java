package com.myclass.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class DepartmentUpdateRequest {

    private String departmentCode;
    private String hodName;
    private String hodEmail;
    private String hodContact;

}
