package com.myclass.service;

import com.myclass.dto.SubjectWithModulesResponse;
import com.myclass.dto.SyllabusBySemesterResponse;

public interface SyllabusService {
    SubjectWithModulesResponse getSubjectWithModules(String subjectCode);
    SyllabusBySemesterResponse getSyllabusBySemester(String semester, String courseCode, int page, int size, String sortBy, String orderBy);
}
