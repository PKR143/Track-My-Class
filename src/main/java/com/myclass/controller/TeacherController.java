package com.myclass.controller;

import com.myclass.dto.TeacherCreateRequest;
import com.myclass.dto.TeacherResponse;
import com.myclass.dto.TeacherUpdateRequest;
import com.myclass.entity.TeacherEntity;
import com.myclass.exception.StudentException;
import com.myclass.service.TeacherService;
import com.myclass.util.Util;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/teacher")
@Slf4j
public class TeacherController {


    @Autowired
    TeacherService teacherService;

    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> addTeacher(
            @RequestBody @Valid
            TeacherCreateRequest teacher
    ){
        log.info("Teacher add request received: {}",teacher);
        TeacherResponse response = null;
        try{
            if(teacher == null){
                log.info("Request body is missing ");
                throw new StudentException("-1","Please provide the request body!!");
            }

            response = teacherService.addTeacher(teacher);
            if(response == null){
                throw new StudentException("-1","Something went wrong, please try again after some times!");
            }
            log.info("Teacher Added successfully: {}",response);

            return ResponseEntity.status(HttpStatus.CREATED).body(Util.mapToGeneralResponse(response,"1", "Teacher Added successfully."));

        }catch(StudentException e){
            throw e;
        }catch(Exception e){
            log.info("Handling exception during adding student due to: {}",e.getMessage());
            throw e;
        }
    }

    @GetMapping("/get")
    public ResponseEntity<?> getTeacherById(
            @RequestParam(name = "registrationNumber",defaultValue = "") String regNo
    ){
        TeacherResponse response = null;
        try{
            log.info("registration number received for search: {}",regNo);
            if(regNo.isEmpty()){
                log.info("Registration number is required for searching...");
                throw new StudentException("-1", "Registration number is missing in the request!!");
            }
            response = teacherService.getTeacherById(regNo);
            if(response == null){
                throw new StudentException("-1","Something went wrong, please try again after some times!");
            }
            log.info("Response received: {}",response);
            return ResponseEntity.ok(Util.mapToGeneralResponse(response,"1","Teacher Exists."));
        }catch(StudentException e){
            log.info("Student exception occurred due to: {}",e.getMessage());
            throw e;
        }catch(Exception e){
            log.info("Exception occurred due to: {}",e.getMessage());
            throw e;
        }

    }

    @GetMapping("/getAll")
    public ResponseEntity<Page<TeacherResponse>> getAllTeacher(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String orderBy
    ){
        log.info("Fetching all teachers from DB");

        try{
            return ResponseEntity.ok(teacherService.getAll(page, size, sortBy,orderBy));
        }catch(StudentException e){
            log.info("Student exception occurred due to: {}",e.getMessage());
            throw e;
        }catch(Exception e){
            log.info("Exception occurred due to: {}",e.getMessage());
            throw e;
        }
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> updateTeacher(
            @RequestBody TeacherUpdateRequest request,
            @RequestParam(name = "registrationNumber", defaultValue = "") String regNo
            ){

        TeacherResponse response = null;
        try{

            log.info("{} Teacher update request: {}",regNo, request);
            if(regNo.isEmpty()){
                log.info("Registration number is required for updating teacher details.");
                throw new StudentException("-1","Please provide registration number for updating teacher details.");
            }

            response = teacherService.updateTeacher(regNo, request);

            if(response == null){
                throw new StudentException("-1","Something went wrong, please try again after some times!");
            }
            log.info("Teacher updated successfully: {}",response);

            return ResponseEntity.status(HttpStatus.OK).body(Util.mapToGeneralResponse(response,"1", "Teacher details updated successfully."));
        }catch(StudentException e){
            log.info("Student exception occurred due to: {}",e.getMessage());
            throw e;
        }catch(Exception e){
            log.info("Exception occurred due to: {}",e.getMessage());
            throw e;
        }
    }

    @DeleteMapping("/delete")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> deleteTeacher(
            @RequestParam("registrationNumber") String regNo
    ){
        TeacherResponse response = null;
        try{
            log.info("Teacher delete request with registration number: {}",regNo);

            if(regNo == null || regNo.isEmpty()){
                log.info("teacher registration number is required for delete operation.");
                throw new StudentException("-1","Please provide the registration number for delete operation!!");
            }

            response = teacherService.deleteTeacher(regNo);

            if(response == null){
                throw new StudentException("-1","Something went wrong, please try again after some times!");
            }

            log.info("Response received :  {}",response);
            return ResponseEntity.ok(Util.mapToGeneralResponse(response,"1", "Teacher deleted successfully."));

        }catch(StudentException e){
            log.info("Student exception occurred due to: {}",e.getMessage());
            throw e;
        }catch(Exception e){
            log.info("Exception occurred due to: {}",e.getMessage());
            throw e;
        }
    }


}
