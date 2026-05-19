package com.myclass.service;

import com.myclass.dto.CourseRequest;
import com.myclass.dto.CourseResponse;
import com.myclass.dto.CourseResponseForSearch;
import com.myclass.dto.StudentResponse;
import com.myclass.entity.CourseEntity;
import com.myclass.entity.DepartmentEntity;
import com.myclass.entity.StudentEntity;
import com.myclass.exception.StudentException;
import com.myclass.repository.CourseRepo;
import com.myclass.repository.DepartmentRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@Slf4j
public class CourseService{

    @Autowired
    CourseRepo courseRepo;

    @Autowired
    DepartmentRepo deptRepo;

    public CourseResponse addCourse(CourseRequest course) throws StudentException{
        log.info("Validating the request for adding course."+course.toString());
        CourseEntity entity = null;
        Optional<DepartmentEntity> deptOpt = Optional.empty();
        Optional<CourseEntity> opt = Optional.empty();
        CourseResponse response = null;
        DepartmentEntity dept = null;
        try{

            opt = courseRepo.findByCourseCode(course.getCourseCode());
            if(opt.isPresent()){
                log.info("Course is already present "+opt.get().toString());
                throw new StudentException("COURSE_006","Course code can't be duplicate, please try with another course code.");
            }
            deptOpt = deptRepo.findByDepartmentCode(course.getDepartmentCode());
            if(deptOpt.isEmpty()){
                log.info("Invlaid department provided in request."+course.getDepartmentCode());
                throw new StudentException("COURSE_007", "Department not exists, please try with a valid department code");
            }
            dept = deptOpt.get();
            if(!dept.getIsActive()){
                log.info("{} department is not active!!",dept.getDepartmentCode());
                throw new StudentException("-1", "Unable to add course in the Department of "+dept.getDepartmentName()+", please try again after some times.");
            }
            entity = mapToCourseEntity(course, deptOpt.get());
            entity = courseRepo.save(entity);
            log.info("Department Added successfully."+entity.toString());

            response = mapToCourseResponse(entity);
            return response;
        }catch(StudentException e){
            throw e;
        } catch (Exception e) {
            log.info("Exception occurred while adding new course.");
            throw e;
        }
    }

    public Page<CourseResponse> getAllCourses(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<CourseEntity> courses = courseRepo.findAll(pageable);
        return courses.map(this::mapToCourseResponse);
    }

//    private List<CourseResponse> getActiveCourses(Page<CourseResponse> responses){
//
//    }

    public CourseResponse updateCourse(CourseRequest request) throws StudentException {

        log.info("Validating the request for updating course: " + request);

        CourseEntity existing = courseRepo.findByCourseCode(request.getCourseCode())
                .orElseThrow(() -> new StudentException("COURSE_008","Course not found with given ID."));

        // Validate department
        DepartmentEntity dept = deptRepo.findByDepartmentCode(request.getDepartmentCode())
                .orElseThrow(() -> new StudentException("COURSE_009","Invalid department code."));
        if(!dept.getIsActive()){
            log.info("{} department is not active!!",dept.getDepartmentCode());
            throw new StudentException("-1", "Unable to update course in the Department of "+dept.getDepartmentName()+", please try again after some times.");
        }
        // Update fields
        existing.setCourseCode(request.getCourseCode());
        existing.setCourseName(request.getCourseName());
        existing.setTotalFees(request.getTotalFees());
        existing.setDurationYears(request.getDurationYears());
        existing.setDurationSemesters(request.getDurationSemesters());
        existing.setDepartment(dept);

        CourseEntity updated = courseRepo.save(existing);

        log.info("Course updated successfully: " + updated);

        return mapToCourseResponse(updated);
    }

    // ---------------------- DELETE ----------------------
    public String deleteCourse(String courseCode) throws StudentException {

        CourseEntity entity = courseRepo.findByCourseCode(courseCode)
                .orElseThrow(() -> new StudentException("COURSE_010","Course not found."));

        // Soft delete recommended
        entity.setIsActive(false);
        courseRepo.save(entity);

        return "Course deleted successfully.";
    }

    // ---------------------- SEARCH ----------------------
    public CourseResponseForSearch searchCourse(String courseCode) throws StudentException {

        CourseEntity entity = courseRepo.findByCourseCode(courseCode)
                .orElseThrow(() -> new StudentException("COURSE_011","Course not found."));

        return mapToCourseResponseForSearch(entity);
    }

    private CourseResponseForSearch mapToCourseResponseForSearch(CourseEntity entity) {
        return CourseResponseForSearch.builder()
                .courseCode(entity.getCourseCode())
                .courseName(entity.getCourseName())
                .id(entity.getId())
                .department(entity.getDepartment())
                .durationYears(entity.getDurationYears())
                .durationSemesters(entity.getDurationSemesters())
                .totalFees(entity.getTotalFees())
                .isActive(entity.getIsActive())
                .build();
    }

    private CourseResponse mapToCourseResponse(CourseEntity entity) {
        return CourseResponse.builder()
                .courseCode(entity.getCourseCode())
                .courseId(entity.getId().toString())
                .courseName(entity.getCourseName())
                .durationYears(entity.getDurationYears())
                .isActive(entity.getIsActive())
                .build();
    }


    private CourseEntity mapToCourseEntity(CourseRequest course, DepartmentEntity dept) {
        return CourseEntity.builder()
                .courseCode(course.getCourseCode())
                .courseName(course.getCourseName())
                .totalFees(course.getTotalFees())
                .durationYears(course.getDurationYears())
                .durationSemesters(course.getDurationSemesters())
                .department(dept)
                .isActive(true)
                .build();
    }

}
























//package com.myclass.service;
//
//import com.myclass.classUtils.CSE;
//import com.myclass.classUtils.MCA;
//import com.myclass.dto.GeneralResponse;
//import com.myclass.exception.StudentException;
//import com.myclass.entity.CourseEntity;
//import com.myclass.entity.DepartmentEntity;
//import com.myclass.repository.CourseRepo;
//import com.myclass.repository.DepartmentRepo;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class CourseService {
//
//    @Autowired
//    CourseRepo courseRepo;
//
//    @Autowired
//    DepartmentRepo departmentRepo;
//
//    @Autowired
//    CoreService service;
//
//    private static final Logger logger = LoggerFactory.getLogger(CourseService.class);
//
//    public ResponseEntity<GeneralResponse> addCourse() throws StudentException {
//        logger.info("request to add course");
//        CourseEntity course = new CourseEntity();
//        course.setCourseId(MCA.COURSE_ID);
//        Optional<DepartmentEntity> departmentOpt = departmentRepo.findById(CSE.DEPARTMENT_ID);
//        if(departmentOpt.isEmpty()){
//            throw new StudentException("-1", "department is not found!!");
//        }
//        course.setDepartment(departmentOpt.get());
//        course.setCourseDuration(MCA.COURSE_DURATION.toString());
//        course.setCourseName(MCA.COURSE_NAME);
//        courseRepo.save(course);
//        logger.info("course added successfully");
//        logger.info("CourseId: {}, course name: {}, course duration: {}",course.getCourseId(), course.getCourseName(), course.getCourseDuration());
//        return new ResponseEntity<>(service.prepareGeneralResponse("1", "course added successfully"), HttpStatus.CREATED);
//    }
//
//    public List<CourseEntity> getAll(){
//        return courseRepo.findAll();
//    }
//
//}
