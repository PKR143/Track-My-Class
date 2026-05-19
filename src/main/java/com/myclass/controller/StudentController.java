
package com.myclass.controller;

import com.myclass.dto.*;
import com.myclass.service.StudentService;
import com.myclass.util.Util;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
//import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student")
@CrossOrigin(origins = "*")
@Slf4j
public class StudentController {

    @Autowired
    private StudentService studentService;

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<GeneralResponse> createStudent(
            @Valid @RequestBody StudentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Util.mapToGeneralResponse(studentService.createStudent(request), "CREATED","Student Added Successfully."));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GeneralResponse> getStudent(@PathVariable String id) {
        return ResponseEntity.ok(Util.mapToGeneralResponse(studentService.getStudentById(id),"SUCCESS","Student Exists."));
    }

    @GetMapping("/all")
    public ResponseEntity<Page<StudentResponse>> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String orderBy
    ) {
        return ResponseEntity.ok(studentService.getAllStudents(page, size, sortBy, orderBy));
    }

    @GetMapping("/all/passOut")
    public ResponseEntity<List<StudentResponse>> getAllPassOutStudents(
            @RequestParam(defaultValue = "2024") int year,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String orderBy
    ) {
        return ResponseEntity.ok(studentService.getAllPassOutStudents(year, page, size, sortBy, orderBy));
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<List<StudentResponse>> getStudentsByClass(@PathVariable Long classId) {
        return ResponseEntity.ok(studentService.getStudentsByClass(classId));
    }

    @PutMapping("/{registrationNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<GeneralResponse> updateStudent(
            @PathVariable String registrationNumber,
            @Valid @RequestBody StudentUpdateRequest request) {
        return ResponseEntity.ok(Util.mapToGeneralResponse(studentService.updateStudent(registrationNumber, request),"SUCCESS","Student Details Updated Successfully."));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStudent(@PathVariable String id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("all/course")
    public ResponseEntity<Page<StudentResponse>> getAllStudentsInACourse(
            @RequestParam(defaultValue = "0") String courseCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String orderBy
    ){
      log.info("Searching all students with in the course: {}",courseCode);
      return ResponseEntity.ok(studentService.getAllStudentsByCourse(courseCode,page,size,sortBy,orderBy));
    }

}




//package com.myclass.controller;
//
//
//import com.myclass.dto.GeneralResponse;
//import com.myclass.dto.StudentDto;
//import com.myclass.dto.StudentListResponse;
//import com.myclass.dto.StudentResponse;
//import com.myclass.exception.StudentException;
//import com.myclass.entity.CourseEntity;
//import com.myclass.entity.DepartmentEntity;
//import com.myclass.entity.StudentEntity;
//import com.myclass.service.CourseService;
//import com.myclass.service.DepartmentService;
//import com.myclass.service.StudentService;
//import jakarta.validation.Valid;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/v1/student")
//public class StudentController {
//
//
//    @Autowired
//    StudentService studentService;
//
//    @Autowired
//    DepartmentService departmentService;
//
//    @Autowired
//    CourseService courseService;
//
//    @GetMapping("/getAllStudent")
//    public List<StudentListResponse> getAllStudents(){
//        return studentService.getAll();
//    }
//
//    @PostMapping("/addStudent")
//    public ResponseEntity<StudentResponse> addStudent(
//            @Valid
//            @RequestBody
//            StudentDto request)
//            throws StudentException, MethodArgumentNotValidException, NumberFormatException, Exception{
//        System.out.println("Request"+request);
//        return studentService.addStudent(request);
//    }
//
//    @GetMapping("/getAllCourse")
//    public List<CourseEntity> getAllCourses(){
//        return courseService.getAll();
//    }
//
//    @PostMapping("/addCourse")
//    public ResponseEntity<GeneralResponse> addCourse(){
//        return courseService.addCourse();
//    }
//
//    @GetMapping("/getAllDepartment")
//    public List<DepartmentEntity> getAllDepartment(){
//        return departmentService.getAll();
//    }
//
//    @PostMapping("/addDepartment")
//    public ResponseEntity<GeneralResponse> addDepartment() throws StudentException, Exception {
//        return departmentService.addDepartment();
//    }
//
//}
