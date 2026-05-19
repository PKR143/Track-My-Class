package com.myclass.service;

import com.myclass.dto.StudentCreateRequest;
import com.myclass.dto.StudentResponse;
import com.myclass.dto.StudentUpdateRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface StudentService {
    StudentResponse createStudent(StudentCreateRequest request);

    StudentResponse getStudentById(String id);

    Page<StudentResponse> getAllStudents(int page, int size, String sortBy, String orderBy);

    List<StudentResponse> getStudentsByClass(Long classId);

    StudentResponse updateStudent(String id, StudentUpdateRequest request);

    void deleteStudent(String id);

    List<StudentResponse> getAllPassOutStudents(int year, int page, int size, String sortBy, String orderBy);

    Page<StudentResponse> getAllStudentsByCourse(String courseCode, int page, int size, String sortBy, String orderBy);


}
