package com.myclass.service;

import com.myclass.dto.ClassRequest;
import com.myclass.dto.ClassResponse;
import com.myclass.dto.ClassScheduleRequest;
import com.myclass.dto.ClassScheduleResponse;
import com.myclass.exception.StudentException;

import java.util.List;

public interface ClassService {

    // ── Class CRUD ──────────────────────────────────────────────────────────
    ClassResponse createClass(ClassRequest request) throws StudentException;

    ClassResponse getClassById(Long id) throws StudentException;

    List<ClassResponse> getAllClasses() throws StudentException;

    List<ClassResponse> getClassesByCourse(String courseCode) throws StudentException;

    List<ClassResponse> getClassesBySemester(Integer semester) throws StudentException;

    ClassResponse updateClass(Long id, ClassRequest request) throws StudentException;

    void deleteClass(Long id) throws StudentException;

    // ── Schedule CRUD ────────────────────────────────────────────────────────
    ClassScheduleResponse addSchedule(ClassScheduleRequest request) throws StudentException;

    List<ClassScheduleResponse> getScheduleByClass(Long classId) throws StudentException;

    List<ClassScheduleResponse> getScheduleByTeacher(String teacherRegNo) throws StudentException;

    ClassScheduleResponse updateSchedule(Long scheduleId, ClassScheduleRequest request) throws StudentException;

    void deleteSchedule(Long scheduleId) throws StudentException;
}