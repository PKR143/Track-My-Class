package com.myclass.controller;

import com.myclass.dto.*;
import com.myclass.exception.StudentException;
import com.myclass.service.CourseService;
import com.myclass.service.ModuleService;
import com.myclass.service.SubjectService;
import com.myclass.service.SyllabusService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/course")
@Slf4j
public class CourseController {

    @Autowired
    CourseService courseService;

    @Autowired
    SubjectService subjectService;

    @Autowired
    ModuleService moduleService;

    @Autowired
    SyllabusService syllabusService;

    @CrossOrigin("*")
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> addCousre(
            @RequestBody
            @Valid
            CourseRequest request
    ) throws StudentException
    {
        log.info("Add course request received.");
        if(request == null){
            log.info("course request is missing");
            throw new StudentException("COURSE_001","Course request is missing, please provide a request.");
        }
        CourseResponse response = courseService.addCourse(request);
        log.info("Response received "+response);
        if(response == null || response.getCourseId() == null){
            log.info("unable to add course "+response);
            throw new StudentException("COURSE_002","Something went wrong while adding course");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(new GeneralResponse(response,"1","Course Added successfully."));
    }

    @CrossOrigin("*")
    @PostMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> updateCourse(
            @Valid @RequestBody CourseRequest request
    )throws StudentException
    {
        log.info("Update course request received.");

        if(request == null || request.getCourseCode() == null){
            throw new StudentException("COURSE_003","Course ID is missing for update.");
        }

        CourseResponse response = courseService.updateCourse(request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(new GeneralResponse(response,"1","Course updated successfully."));
    }

    // ---------------------- DELETE ----------------------
    @CrossOrigin("*")
    @PostMapping("/delete")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> deleteCourse(
            @RequestBody CourseRequest request
    )throws StudentException
    {
        log.info("Delete course request received.");

        if(request == null || request.getCourseCode() == null){
            throw new StudentException("COURSE_004","Course ID is required for deletion.");
        }

        String msg = courseService.deleteCourse(request.getCourseCode());

        return ResponseEntity.status(HttpStatus.OK)
                .body(new GeneralResponse(null,"1",msg));
    }

    // ---------------------- SEARCH ----------------------
    @CrossOrigin("*")
    @PostMapping("/search")
    public ResponseEntity<?> searchCourse(
            @RequestBody CourseRequest request
    )throws StudentException
    {
        log.info("Search course request received.");

        if(request == null || request.getCourseCode() == null){
            throw new StudentException("COURSE_005","Course code is required for search.");
        }

        CourseResponseForSearch response = courseService.searchCourse(request.getCourseCode());

        return ResponseEntity.ok(new GeneralResponse(response,"1","Course details fetched."));
    }

    @CrossOrigin("*")
    @GetMapping("/all")
    public ResponseEntity<Page<CourseResponse>> getAll(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "id") String sortBy
    )
    {
        return ResponseEntity.ok(courseService.getAllCourses(page, size, sortBy));
    }

    //add subjects in courses
    @CrossOrigin("*")
    @PostMapping("/addSubject")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> addSubjects(
            @RequestBody
            @Valid
            SubjectRequest subject
    )throws StudentException
    {
        log.info("Add subject request received: {}",subject);
        SubjectResponse response = subjectService.addSubject(subject);
        if(response == null || response.getSubjectCode().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new GeneralResponse(response,"-1","Something went wrong, please try again after sometimes!!"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new GeneralResponse(response, "1", "Subject added successfully!"));
    }

    @GetMapping("/getAllSubject")
    public ResponseEntity<Page<SubjectResponse>> getAllSubjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String orderBy
    )
    {
        return ResponseEntity.ok(subjectService.getAllSubjects(page, size, sortBy, orderBy));
    }

    @GetMapping("searchSubject/{subjectCode}")
    public ResponseEntity<?> searchSubject(
            @PathVariable String subjectCode
    )throws StudentException
    {
        SubjectResponse response = subjectService.searchForSubject(subjectCode);
        if(response == null || response.getSubjectCode() == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new GeneralResponse(response, "-1", "Something went wrong! please try again after some times."));
        }
        log.info("Response returned to application: {}",response);
        return ResponseEntity.status(HttpStatus.OK).body(new GeneralResponse(response, "1", "Subject Exists."));
    }

    @PutMapping("/updateSubject/{subjectCode}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> updateSubject(
            @PathVariable String subjectCode,
            @RequestBody @Valid SubjectRequest request
    )throws StudentException
    {
        SubjectResponse response = subjectService.updateSubject(subjectCode, request);
        if(response == null || response.getSubjectCode() == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new GeneralResponse(response, "-1", "Something went wrong! please try again after some times."));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new GeneralResponse(response, "1", "Subject Updated successfully."));
    }

    @DeleteMapping("/deleteSubject/{subjectCode}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> deleteSubject(
            @PathVariable String subjectCode
    )throws StudentException{
        boolean delete = subjectService.deleteSubject(subjectCode);
//        return ResponseEntity.ok(Map.of("response","OK","status","1","message","subject deleted successfully."));
        if(!delete){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new GeneralResponse(null,"-1","Something went wrong please try again after some times."));
        }
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("response","OK","status","1","message","subject deleted successfully"));
    }

    @PostMapping("/addModule")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> addModule(
            @RequestBody @Valid ModuleRequest request
    ) throws StudentException
    {
        ModuleResponse response = moduleService.addModule(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new GeneralResponse(response, "1","Module inserted successfully."));

    }

    @PutMapping("/updateModule")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> updateModule(
            @RequestBody @Valid ModuleRequest request
    ) throws StudentException
    {
        ModuleResponse response = moduleService.updateModule(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new GeneralResponse(response, "OK", "Module updated successfully"));
    }

    @GetMapping("/getModules/{subjectCode}")
    public ResponseEntity<?> getModules(
            @NotNull(message = "Please provide subject code!")
            @PathVariable String subjectCode
    ){
        SubjectWithModulesResponse response = syllabusService.getSubjectWithModules(subjectCode);
        if(response.getModules() == null){
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new GeneralResponse(response, "OK","No Modules Added in this Subject, please contact Admin to add modules!!."));
        }
        return ResponseEntity.status(HttpStatus.OK)
                .body(new GeneralResponse(response, "OK","Modules Fetched Successfully."));
    }

    @GetMapping("/getSyllabus/semester/{sem}/{courseCode}")
    public ResponseEntity<?> getSyllabusUsingSemester(
            @NotNull(message = "Please provide semester!!")
            @PathVariable String sem,
            @NotNull(message = "Please provide course code!")
            @PathVariable String courseCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "subjectCode") String sortBy,
            @RequestParam(defaultValue = "asc") String orderBy
    )throws StudentException
    {
     SyllabusBySemesterResponse response = syllabusService.getSyllabusBySemester(sem, courseCode, page, size, sortBy, orderBy);
     if(response.getSubjects().isEmpty()){
         return ResponseEntity.ok(new GeneralResponse(response, "OK", String.format("No Subjects added in this course for semester %s, please contact Admin!",sem)));
     }
     log.info("Response returned to application: {}",response);
     return ResponseEntity.ok(new GeneralResponse(response, "OK", String.format("Syllabus fetched for semester %s Successfully!",sem)));
    }

}
