package com.myclass.service;

import com.myclass.dto.SubjectWithModulesResponse;
import com.myclass.dto.SyllabusBySemesterResponse;
import com.myclass.entity.CourseEntity;
import com.myclass.entity.ModuleEntity;
import com.myclass.entity.SubjectEntity;
import com.myclass.exception.StudentException;
import com.myclass.repository.CourseRepo;
import com.myclass.repository.ModuleRepo;
import com.myclass.repository.SubjectRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class SyllabusServiceImpl implements SyllabusService{

    @Autowired
    SubjectRepository subjectRepo;

    @Autowired
    ModuleRepo moduleRepo;

    @Autowired
    CourseRepo courseRepo;

    @Override
    public SubjectWithModulesResponse getSubjectWithModules(String subjectCode) {
        if(subjectCode == null || subjectCode.isEmpty()){
            throw new StudentException("-1","Subject code is mandatory to perform this operation.");
        }
        log.info("Processing fetch subject with modules request with subject code: {}",subjectCode);
        SubjectEntity subject = subjectRepo.findBySubjectCode(subjectCode)
                .orElseThrow(()->new StudentException("-1","Invalid subject code entered!"));
        log.info("Subject fetched : {}",subject);
        List<ModuleEntity> modules = moduleRepo.fetchBySubjectCode(subjectCode);
        if(modules.isEmpty()){
            log.info("No modules Added in this subject: {}",subject.getSubjectName());
            return SubjectWithModulesResponse.builder()
                    .subjectType(subject.getSubjectType())
                    .subjectName(subject.getSubjectName())
                    .modules(null)
                    .totalNumberOfPeriods(0)
                    .credits(subject.getCreditPoints())
                    .semester(subject.getSemester())
                    .subjectCode(subject.getSubjectCode())
                    .courseName(subject.getCourse().getCourseName())
                    .build();
        }
        return mapToSubjectModuleResponse(subject, modules);
    }

    @Override
    public SyllabusBySemesterResponse getSyllabusBySemester(String sem, String courseCode, int page, int size, String sortBy, String orderBy) {
        Integer semester = Integer.parseInt(sem);
        log.info("Processing get syllabus by using semester: {} and course id: {}",semester,courseCode);
        CourseEntity course = courseRepo.findByCourseCode(courseCode)
                .orElseThrow(()->new StudentException("-1", "Invalid course details provided, please provide a valid course code!"));
        log.info("Course fetched from DB: {}",course);
        if(semester > course.getDurationSemesters()){
            log.info("Invalid semester provided, total number of semesters in the course is: {}, but provided semester is: {}",course.getDurationSemesters(),semester);
            throw new StudentException("-1","Please provide a valid semester!");
        }
        Sort sort = orderBy.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        List<SubjectEntity> subjectList = subjectRepo.findBySemesterAndCourse(semester, course, pageable);
        if(subjectList == null){
            log.info("No subjects assigned to the given course: {}",course);
            return mapToSyllabusBySemesterResponse(course, semester, new ArrayList<>());
        }
        log.info("Subjects fetched for the semester {}, are: {}",semester, subjectList);
        List<SubjectWithModulesResponse> modulesList = new ArrayList<>();
        SubjectWithModulesResponse module;
        for(SubjectEntity subject: subjectList){
            module = this.getSubjectWithModules(subject.getSubjectCode());
            modulesList.add(module);
        }

        return mapToSyllabusBySemesterResponse(course, semester, modulesList);

    }

    private SyllabusBySemesterResponse mapToSyllabusBySemesterResponse(CourseEntity course, Integer semester, List<SubjectWithModulesResponse> subjectList) {
        return SyllabusBySemesterResponse.builder()
                .semester(semester)
                .courseName(course.getCourseName())
                .subjects(subjectList)
                .build();
    }

    private SubjectWithModulesResponse mapToSubjectModuleResponse(SubjectEntity subject, List<ModuleEntity> modules) {

        int periods = modules.stream().mapToInt(ModuleEntity::getNumberOfPeriods).sum();

        List<SubjectWithModulesResponse.Modules> modulesList = new ArrayList<>();

        SubjectWithModulesResponse.Modules tempModule = null;

        for(ModuleEntity m:modules){
            tempModule = SubjectWithModulesResponse.Modules.builder()
                    .moduleName(m.getModuleName())
                    .moduleNumber(m.getModuleNumber())
                    .numberOfPeriods(m.getNumberOfPeriods())
                    .contents(m.getContents())
                    .build();
            modulesList.add(tempModule);
        }

        return SubjectWithModulesResponse.builder()
                .subjectName(subject.getSubjectName())
                .courseName(subject.getCourse().getCourseName())
                .subjectCode(subject.getSubjectCode())
                .subjectType(subject.getSubjectType())
                .semester(subject.getSemester())
                .credits(subject.getCreditPoints())
                .totalNumberOfPeriods(periods)
                .modules(modulesList)
                .build();
    }


}
