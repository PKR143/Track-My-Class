package com.myclass.service;

import com.myclass.dto.GeneralResponse;
import com.myclass.dto.StudentCreateRequest;
import com.myclass.dto.StudentListResponse;
import com.myclass.dto.StudentResponse;
import com.myclass.exception.StudentException;
import com.myclass.entity.StudentEntity;

import java.time.LocalDate;

public interface CoreService {

    StudentEntity mapStudent(StudentCreateRequest student);
    String findCourse(Long id);
    StudentResponse prepareStudentResponse(StudentEntity student) throws StudentException;
    GeneralResponse prepareGeneralResponse(String code, String msg);
    Integer calculateAge(LocalDate dob);
    StudentListResponse mapToStudentResponse(StudentEntity s);

}
