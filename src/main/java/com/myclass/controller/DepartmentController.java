package com.myclass.controller;


import com.myclass.dto.DepartmentCreateRequest;
import com.myclass.dto.DepartmentResponse;
import com.myclass.dto.DepartmentUpdateRequest;
import com.myclass.dto.GeneralResponse;
import com.myclass.exception.StudentException;
import com.myclass.repository.DepartmentRepo;
import com.myclass.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/department")
@Slf4j
public class DepartmentController {

    @Autowired
    DepartmentService service;

    @Autowired
    DepartmentRepo repo;

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> add(
            @Valid @RequestBody DepartmentCreateRequest request
            )throws StudentException {

            log.info("Department create request received: {}",request);
            if(request == null){
                log.info("Request body is missing!!!");
                throw new StudentException("DEP_001","Invalid request to create a new department!");
            }
        DepartmentResponse response = service.createDepartment(request);

            if(response == null || response.getDepartmentId() == null){
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new GeneralResponse(response,"-1","Something went wrong while creating the department, please try after some times!!"));
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(new GeneralResponse(response,"1","Department Created Successfully."));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Page<DepartmentResponse>> getAllDepartments(
            @RequestParam (defaultValue = "0") int page,
            @RequestParam (defaultValue = "10") int size,
            @RequestParam (defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String orderBy
    ){

        log.info("Request to fetch all available departments.");

        return ResponseEntity.ok(service.getAllDepartments(page, size, sortBy, orderBy));

    }

    @PostMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> update(@RequestBody DepartmentUpdateRequest request) throws StudentException {

        log.info("Department update request received: {}", request);

        if(request.getDepartmentCode() == null){
            throw new StudentException("DEP_003", "Department ID is required for update.");
        }

        DepartmentResponse response = service.updateDepartment(request);

        return ResponseEntity.ok(new GeneralResponse(response,"1","Department updated successfully."));
    }

    @GetMapping("/{departmentCode}")
    public ResponseEntity<?> getById(@PathVariable String departmentCode) throws StudentException {
        log.info("Fetching department: {}", departmentCode);

        DepartmentResponse response = service.getDepartmentById(departmentCode);

        return ResponseEntity.ok(new GeneralResponse(response,"1","Department details fetched."));
    }


    @DeleteMapping("/{departmentCode}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable String departmentCode) throws StudentException {

        log.info("Delete request for ID: {}", departmentCode);

        boolean result = service.deleteDepartment(departmentCode);

        return ResponseEntity.ok(new GeneralResponse(null, result ? "1":"-1",
                result ? "Department deleted successfully." : "Unable to delete department."));
    }

    @PostMapping("/activate/{departmentCode}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> activate(@PathVariable String departmentCode) throws StudentException {

        boolean result = service.activateDepartment(departmentCode);

        return ResponseEntity.ok(new GeneralResponse(null,"1","Department activated successfully."));
    }

    @PostMapping("/deactivate/{departmentCode}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> deActivate(@PathVariable String departmentCode) throws StudentException {

        boolean result = service.deActivateDepartment(departmentCode);

        return ResponseEntity.ok(new GeneralResponse(null,"1","Department deactivated successfully."));
    }

}
