package com.myclass.service;

import com.myclass.dto.TeacherCreateRequest;
import com.myclass.dto.TeacherResponse;
import com.myclass.dto.TeacherUpdateRequest;
import com.myclass.entity.DepartmentEntity;
import com.myclass.entity.StudentEntity;
import com.myclass.entity.TeacherEntity;
import com.myclass.exception.StudentException;
import com.myclass.repository.DepartmentRepo;
import com.myclass.repository.TeacherRepo;
import com.myclass.util.Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
public class TeacherServiceImpl implements TeacherService{


    @Autowired
    private TeacherRepo teacherRepo;

    @Autowired
    private DepartmentRepo deptRepo;

    @Autowired
    private MailService mailService;

    @Autowired
    private AuthService authService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(5);

    @Override
    public TeacherResponse addTeacher(TeacherCreateRequest request) throws StudentException{
        log.info("validating teacher add request: {}",request);
        TeacherResponse response = null;
        DepartmentEntity dept = null;
        Optional<TeacherEntity> optTeacher = Optional.empty();
        Optional<DepartmentEntity> optDept = Optional.empty();
        try{

            optTeacher = teacherRepo.findByRegistrationNumber(request.getRegistrationNumber());
            if(optTeacher.isPresent()){
                log.info(request.getRegistrationNumber()+" Duplicate teacher registration number provided {}",request.getRegistrationNumber());
                throw new StudentException("-1", "Teacher already exists with the registration number: "+request.getRegistrationNumber());
            }

            optDept = deptRepo.findByDepartmentCode(request.getDepartmentId());
            if(optDept.isEmpty()){
                log.info(request.getRegistrationNumber()+" Invalid department id provided in request: {}",request.getDepartmentId());
                throw new StudentException("-1", "Department doesn't exist with id: "+request.getDepartmentId());
            }
            dept = optDept.get();
            log.info(request.getRegistrationNumber()+" Department fetched from DB: {}",dept);

            TeacherEntity entity = mapToTeacherEntity(request, dept);

            TeacherEntity savedEntity = teacherRepo.save(entity);
            log.info("Teacher added to DB: {}",entity);

            executorService.submit(()->mailService.sendMailForTeacherRegistration(savedEntity));

            executorService.submit(()->authService.signUp(Util.mapToSignUpRequest(savedEntity)));

            response = mapToTeacherResponse(entity);
            log.info(request.getRegistrationNumber()+" Response prepared: "+response);

            return response;

        }catch(StudentException e){
            throw e;
        } catch (Exception e) {
            log.warn("Exception occurred while adding teacher");
            throw e;
        }
    }

    private TeacherResponse mapToTeacherResponse(TeacherEntity entity) {
        return TeacherResponse.builder()
                .id(entity.getId())
                .registrationNumber(entity.getRegistrationNumber())
                .name(entity.getName())
                .departmentName(entity.getDepartment().getDepartmentName())
                .contact(entity.getContact())
                .gender(entity.getGender())
                .qualification(entity.getQualification())
                .specification(entity.getSpecification())
                .build();
    }

    private TeacherEntity mapToTeacherEntity(TeacherCreateRequest request, DepartmentEntity dept) {
        return TeacherEntity.builder()
                .registrationNumber(request.getRegistrationNumber())
                .name(request.getName())
                .dob(request.getDob())
                .address(request.getAddress())
                .contact(request.getContact())
                .gender(request.getGender())
                .mailId(request.getMailId())
                .experience(request.getExperience())
                .qualification(request.getQualification())
                .specification(request.getSpecification())
                .department(dept)
                .createdAt(LocalDateTime.now().toString())
                .updatedAt(LocalDateTime.now().toString())
                .isActive(true)
                .build();
    }

    @Override
    public TeacherResponse getTeacherById(String regNo) {
        log.info("Processing teacher search operation: {}",regNo);
        Optional<TeacherEntity> optTeacher = Optional.empty();
        TeacherResponse response = null;
        TeacherEntity entity = null;
        try{
            optTeacher = teacherRepo.findByRegistrationNumber(regNo);
            if(optTeacher.isEmpty()){
                log.info("Teacher doesn't exists with registration number: {}",regNo);
                throw new StudentException("-1","Teacher doesn't exists!!");
            }
            entity = optTeacher.get();
            log.info("Teacher information fetched from DB: {}",entity);
            response = mapToTeacherResponse(entity);
            log.info("Response prepared : {}",response);
            return response;
        }catch(StudentException e){
            log.info("Student Exception occurred due to: {}",e.getMessage());
            throw e;
        }catch(Exception e){
            log.warn("Exception occurred while searching teacher details, due to: {}",e.getMessage());
            throw e;
        }
    }

    @Override
    public TeacherResponse updateTeacher(String regNo, TeacherUpdateRequest request) {
        TeacherResponse response = null;
        Optional<TeacherEntity> optTeacher = Optional.empty();
        TeacherEntity entity = null;
        try{
            log.info("Processing teacher update operation");

            optTeacher = teacherRepo.findByRegistrationNumber(regNo);

            if(optTeacher.isEmpty()){
                log.info("Teacher does not exists with registration number: {}",regNo);
                throw new StudentException("-1","Teacher Not Exists!!");
            }
            entity = optTeacher.get();
            log.info("{} teacher fetched from DB: {}",regNo, entity);

            entity = Util.updateTeacherDetails(request, regNo);

            teacherRepo.save(entity);

            response = mapToTeacherResponse(entity);

            log.info("Teacher details updated successfully.");

            return response;

        }catch(StudentException e){
            log.info("Student exception occurred due to: {}",e.getMessage());
            throw e;
        }catch(Exception e){
            log.info("Exception occurred due to: {}",e.getMessage());
            throw e;
        }
    }

    @Override
    public Page<TeacherResponse> getAll(int page, int size, String sortBy, String orderBy) {
        log.info("Processing fetch all teacher request.");
        try{
            Sort sort = orderBy.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<TeacherEntity> result = teacherRepo.findAll(pageable);
            log.info("Teachers fetched from DB: {}",result.toString());
            return result.map(this::mapToTeacherResponse);
        }catch(StudentException e){
            log.info("Student exception occurred due to: {}",e.getMessage());
            throw e;
        }catch(Exception e){
            log.info("Exception occurred due to: {}",e.getMessage());
            throw e;
        }
    }

    @Override
    public TeacherResponse deleteTeacher(String regNo) {
        TeacherResponse response = null;
        Optional<TeacherEntity> optTeacher = Optional.empty();
        TeacherEntity entity = null;
        try{
            log.info("Processing teacher delete request with registration number: {}",regNo);
            optTeacher = teacherRepo.findByRegistrationNumber(regNo);

            if(optTeacher.isEmpty()){
                log.info("Teacher does not exists with registration number: {}",regNo);
                throw new StudentException("-1","Teacher Not Exists!!");
            }
            entity = optTeacher.get();

            log.info("{} teacher fetched from DB: {}",regNo, entity);
            response = mapToTeacherResponse(entity);
            teacherRepo.delete(entity);
            log.info("Teacher delete response: {}",response);
            return response;

        }catch(StudentException e){
            log.info("Student exception occurred due to: {}",e.getMessage());
            throw e;
        }catch(Exception e){
            log.info("Exception occurred due to: {}",e.getMessage());
            throw e;
        }
    }
}
