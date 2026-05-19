package com.myclass.service;

import com.myclass.dto.TeacherCreateRequest;
import com.myclass.dto.TeacherResponse;
import com.myclass.dto.TeacherUpdateRequest;
import com.myclass.entity.TeacherEntity;
import org.springframework.data.domain.Page;

public interface TeacherService {
    TeacherResponse addTeacher(TeacherCreateRequest request);

    TeacherResponse getTeacherById(String id);

    TeacherResponse updateTeacher(String id, TeacherUpdateRequest request);

    Page<TeacherResponse> getAll(int page, int size, String sortBy, String orderBy);

    TeacherResponse deleteTeacher(String id);

}
