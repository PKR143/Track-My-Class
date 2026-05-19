package com.myclass.service;

import com.myclass.dto.DepartmentCreateRequest;
import com.myclass.dto.DepartmentResponse;
import com.myclass.dto.DepartmentUpdateRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface DepartmentService {

    DepartmentResponse createDepartment(DepartmentCreateRequest request);
    DepartmentResponse updateDepartment(DepartmentUpdateRequest request);
    Page<DepartmentResponse> getAllDepartments(int page, int size, String sortBy, String orderBy);
    DepartmentResponse getDepartmentById(String code);
    boolean deleteDepartment(String code);
    boolean deActivateDepartment(String code);
    boolean activateDepartment(String code);

}
