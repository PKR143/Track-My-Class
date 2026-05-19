package com.myclass.service;

import com.myclass.dto.*;
import com.myclass.entity.*;
import com.myclass.exception.StudentException;
import com.myclass.repository.*;
import com.myclass.util.Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

@Service
@Slf4j
public class StudentServiceImpl implements StudentService{

    @Autowired
    private StudentRepo studentRepository;

    @Autowired
    private DepartmentRepo departmentRepository;

    @Autowired
    private CourseRepo courseRepository;

    @Autowired
    private ClassRepo classRepository;

    @Autowired
    private MailService mailService;

    @Autowired
    private AuthService authService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(5);

    @Transactional
    public StudentResponse createStudent(StudentCreateRequest request) throws StudentException{

        // Validate department
        DepartmentEntity department = departmentRepository.findByDepartmentCode(request.getDepartmentCode())
                .orElseThrow(() -> new StudentException("-1","Department not found"));

        if(!department.getIsActive()){
            log.info("{} department is not active!!",department.getDepartmentCode());
            throw new StudentException("-1", "Unable to add student in the Department of "+department.getDepartmentName()+", please try again after some times.");
        }

        // Validate course
        CourseEntity course = courseRepository.findByCourseCode(request.getCourseCode())
                .orElseThrow(() -> new StudentException("-1","Course not found"));

        // Validate class
//        ClassEntity studentClass = classRepository.findById(request.getClassId())
//                .orElseThrow(() -> new StudentException("-1","Class not found"));

        //check for duplicate request
        String mailId = request.getEmail();
        if(studentRepository.existsByEmail(mailId)){
            log.warn("Email already exists, please try with different mail id");
            throw new StudentException("-1","Mail id already exists, please provide different mail id");
        }

        // Create student
        StudentEntity student = new StudentEntity();
        student.setFirstName(request.getFirstName());
        student.setMiddleName(request.getMiddleName());
        student.setLastName(request.getLastName());
        student.setFatherName(request.getFatherName());
        student.setMotherName(request.getMotherName());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setGender(request.getGender());
        student.setAddress(request.getAddress());
        student.setNationality(request.getNationality());
        student.setCaste(request.getCaste());
        student.setEmail(request.getEmail());
        student.setContactNumber(request.getContactNumber());
        student.setAdmissionDate(LocalDate.now());
        student.setPassOutYear(student.getAdmissionDate().getYear() + course.getDurationYears());
        student.setDepartment(department);
        student.setCourse(course);
//        student.setStudentClass(studentClass);
        student.setIsActive(true);

        // Generate registration number
        student.setRegistrationNumber(generateRegistrationNumber(department, course));

        StudentEntity savedStudent = studentRepository.save(student);

        executorService.submit(()->mailService.sendMailForStudentAdmission(savedStudent));

        executorService.submit(()->authService.signUp(Util.mapToSignUpRequest(savedStudent)));

        log.info("Student added successfully: {}",student.getRegistrationNumber());

        return mapToStudentResponse(savedStudent);
    }

    private String generateRegistrationNumber(DepartmentEntity department, CourseEntity course) {
        LocalDate now = LocalDate.now();
        String year = String.valueOf(now.getYear()).substring(2);
        String month = String.format("%02d", now.getMonthValue());

        // Count existing students
        long count = studentRepository.count() + 1;
        String sequence = String.format("%04d", count);

        return year + month + department.getDepartmentCode() + course.getCourseCode() + sequence;
    }

    public StudentResponse getStudentById(String id) {
        StudentEntity student = studentRepository.findByRegistrationNumber(id)
                .orElseThrow(() -> new StudentException("-1","Student not found"));
        return mapToStudentResponse(student);
    }

    public Page<StudentResponse> getAllStudents(int page, int size, String sortBy, String orderBy) {
        Sort sort = orderBy.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<StudentEntity> students = studentRepository.findAllByIsActiveTrue(pageable);
        return students.map(this::mapToStudentResponse);
    }

    public List<StudentResponse> getStudentsByClass(Long classId) {
        return studentRepository.findByStudentClassId(classId)
                .stream()
                .map(this::mapToStudentResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentResponse updateStudent(String id, StudentUpdateRequest request) {
        StudentEntity student = studentRepository.findByRegistrationNumber(id)
                .orElseThrow(() -> new StudentException("-1","Student not found"));

        if (request.getMiddleName() != null) {
            student.setMiddleName(request.getMiddleName());
        }
        if (request.getAddress() != null) {
            student.setAddress(request.getAddress());
        }
        if (request.getContactNumber() != null) {
            student.setContactNumber(request.getContactNumber());
        }
        if (request.getEmail() != null) {
            student.setEmail(request.getEmail());
        }
//        if (request.getClassId() != null) {
//            ClassEntity newClass = classRepository.findById(request.getClassId())
//                    .orElseThrow(() -> new StudentException("-1","Class not found"));
//            student.setStudentClass(newClass);
//        }

        student.setUpdatedAt(LocalDate.now());
        StudentEntity updated = studentRepository.save(student);
        return mapToStudentResponse(updated);
    }

    @Transactional
    public void deleteStudent(String id) {
        StudentEntity student = studentRepository.findByRegistrationNumber(id)
                .orElseThrow(() -> new StudentException("-1","Student not found"));
        student.setIsActive(false);
        studentRepository.save(student);
    }

    @Override
    public List<StudentResponse> getAllPassOutStudents(int year, int page, int size, String sortBy, String orderBy) {
        Sort sort = orderBy.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<StudentEntity> students = studentRepository.findAllByIsActiveFalse(pageable);
        CourseEntity course = null;
        return students.stream().filter(student->student.getPassOutYear()==year).map(this::mapToStudentResponse).toList();
//        return students.map(this::mapToStudentResponse);
    }

    @Override
    public Page<StudentResponse> getAllStudentsByCourse(String courseCode, int page, int size, String sortBy, String orderBy) {
        Sort sort = orderBy.equals("desc")? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        CourseEntity course = courseRepository.findByCourseCode(courseCode).orElseThrow(()->new StudentException("-1","Invalid Course Code provide!"));
        Page<StudentEntity> students = studentRepository.findAllByCourseAndIsActiveTrue(course, pageable);
        return students.map(this::mapToStudentResponse);
    }

    private StudentResponse mapToStudentResponse(StudentEntity student) {
        StudentResponse response = new StudentResponse();
        response.setId(student.getId());
        response.setRegistrationNumber(student.getRegistrationNumber());
        response.setFullName(getFullName(student));
        response.setEmail(student.getEmail());
        response.setContactNumber(student.getContactNumber());
        response.setDateOfBirth(student.getDateOfBirth());
        response.setAge(calculateAge(student.getDateOfBirth()));
        response.setGender(student.getGender());
        response.setAddress(student.getAddress());
        response.setDepartmentName(student.getDepartment().getDepartmentName());
        response.setCourseName(student.getCourse().getCourseName());
//        response.setClassName(student.getStudentClass().getClassName());
        response.setAdmissionDate(student.getAdmissionDate());
        response.setIsActive(student.getIsActive());
        return response;
    }

    private String getFullName(StudentEntity student) {
        StringBuilder name = new StringBuilder(student.getFirstName());
        if (student.getMiddleName() != null && !student.getMiddleName().isEmpty()) {
            name.append(" ").append(student.getMiddleName());
        }
        name.append(" ").append(student.getLastName());
        return name.toString();
    }

    private Integer calculateAge(LocalDate dob) {
        if (dob == null) return null;
        return Period.between(dob, LocalDate.now()).getYears();
    }
}



//package com.myclass.service;
//
//import com.myclass.dto.StudentDto;
//import com.myclass.dto.StudentListResponse;
//import com.myclass.dto.StudentResponse;
//import com.myclass.exception.StudentException;
//import com.myclass.entity.StudentEntity;
//import com.myclass.repository.StudentRepo;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Service
//public class StudentServiceImpl implements StudentService{
//
//    @Autowired
//    StudentRepo studentRepo;
//
//    @Autowired
//    CoreService coreService;
//
//    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);
//
//    @Override
//    public ResponseEntity<StudentResponse> addStudent(StudentDto request) throws StudentException, NumberFormatException {
//
//            logger.info("add student request: {}",request);
//            StudentEntity studentEntity = new StudentEntity();
//            studentEntity = coreService.mapStudent(request);
//            studentRepo.save(studentEntity);
//            StudentResponse response = coreService.prepareStudentResponse(studentEntity);
//            logger.info("Student added successfully!!");
//            logger.info("studentId: {}, studentName: {}, department: {}, course: {}",response.getId(), response.getName(),response.getDepartmentName(), response.getCourseName());
//            return new ResponseEntity<>(response, HttpStatus.CREATED);
//    }
//
//    @Override
//    public List<StudentListResponse> getAll(){
//        List<StudentListResponse> list = new ArrayList<>();
//        List<StudentEntity> studentList = studentRepo.findAll();
//        studentList.forEach(s->list.add(coreService.mapToStudentResponse(s)));
//        logger.info("{}",list);
//        return list;
//    }
//
//    @Override
//    public ResponseEntity<StudentResponse> updateStudent(StudentDto student, Long id) {
//        logger.info(id+" processing student update request "+student);
//
//    }
//
//
//}
