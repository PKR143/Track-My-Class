package com.myclass.service;

import com.myclass.dto.*;
import org.springframework.data.domain.Page;

public interface SubjectService {

    SubjectResponse addSubject(SubjectRequest request);
    SubjectResponse searchForSubject(String subjectCode);
    Page<SubjectResponse> getAllSubjects(int page, int size, String sortBy, String orderBy);
    SubjectResponse updateSubject(String subjectCode, SubjectRequest request);
    boolean deleteSubject(String subjectCode);

}
