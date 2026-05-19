package com.myclass.service;

import com.myclass.dto.SubjectRequest;
import com.myclass.dto.SubjectResponse;
import com.myclass.entity.CourseEntity;
import com.myclass.entity.DepartmentEntity;
import com.myclass.entity.SubjectEntity;
import com.myclass.exception.StudentException;
import com.myclass.repository.CourseRepo;
import com.myclass.repository.DepartmentRepo;
import com.myclass.repository.SubjectRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class SubjectServiceImpl implements SubjectService{

    @Autowired
    SubjectRepository subRepo;

    @Autowired
    DepartmentRepo deptRepo;

    @Autowired
    CourseRepo courseRepo;

    private  final Integer CREDIT_FOR_THEORY = 3;
    private  final Integer CREDIT_FOR_PRACTICAL = 2;

    @Override
    public SubjectResponse addSubject(SubjectRequest request) throws StudentException {
        DepartmentEntity dept = null;
        Optional<DepartmentEntity> deptOpt = Optional.empty();
        CourseEntity course = null;
        Optional<CourseEntity> courseOpt = Optional.empty();
        Optional<SubjectEntity> subOpt = Optional.empty();
        SubjectEntity subject = null;
        try{
            String subjectCode = request.getSubjectCode();

            if(subjectCode == null || subjectCode.isEmpty()){
                log.info("Subject code can't be null or empty!!");
                throw new StudentException("COURSE_013","Please provide the subject code!!");
            }

            log.info("{}, Processing subject add request: {}",subjectCode,request);
            deptOpt = deptRepo.findByDepartmentCode(request.getDepartmentCode());
            if(deptOpt.isEmpty()){
                log.info("{}, Department not exists with the given department code: {}",subjectCode,request.getDepartmentCode());
                throw new StudentException("COURSE_012","Invalid Department provided, please enter a valid department code!!");
            }
            dept = deptOpt.get();
            log.info("{}, Department fetched from DB is: {}",subjectCode,dept);

            if(!dept.getIsActive()){
                log.info("{} department is not active!!",dept.getDepartmentCode());
                throw new StudentException("-1", "Unable to add course in the Department of "+dept.getDepartmentName()+", please try again after some times.");
            }

            courseOpt = courseRepo.findByCourseCode(request.getCourseCode());
            if(courseOpt.isEmpty()){
                log.info("{}, Course not exists with the given course code: {}",subjectCode,request.getCourseCode());
                throw new StudentException("COURSE_014","Invalid course provided, please enter a valid course code!!");
            }
            course = courseOpt.get();
            log.info("{}, Course details fetched from DB: {}",subjectCode, course);

            if(course.getDurationSemesters() < Integer.parseInt(request.getSemester())){
                log.info("{}, Invalid semester provided, The course has {} semesters but in the request {} semesters provided.",subjectCode,course.getDurationSemesters(), request.getSemester());
                throw new StudentException("COURSE_015","Invalid semester provided for the course!!");
            }

            if(request.getSubjectType().equalsIgnoreCase("THEORY")){
                if(!request.getCreditPoints().equals(this.CREDIT_FOR_THEORY)){
                    log.info("{}, for theory type subject the credit points must be {}",subjectCode, this.CREDIT_FOR_THEORY);
                    throw new StudentException("COURSE_016","Invalid credit points entered!!");
                }
            }else if(request.getSubjectType().equalsIgnoreCase("PRACTICAL")){
                if(!request.getCreditPoints().equals(this.CREDIT_FOR_PRACTICAL)){
                    log.info("{}, for practical type subject the credit points must be {}",subjectCode, this.CREDIT_FOR_THEORY);
                    throw new StudentException("COURSE_017","Invalid credit points entered!!");
                }
            }else{
                log.info("{}, invalid subject type entered, it must be theory or practical",subjectCode);
                throw new StudentException("COURSE_018","Invalid subject type entered!!");
            }

            subOpt = subRepo.findBySubjectCode(subjectCode);
            if(subOpt.isPresent()){
                log.info("{}, subject is already present, please consider providing unique subject code",subjectCode);
                throw new StudentException("COURSE_019","Duplicate Subject Code provided, please provide unique subject code!!");
            }

            subject = mapToSubjectEntity(request, course, dept);
            subject = subRepo.save(subject);
            log.info("{}, subject added successfully!!",subject);
            return mapToSubjectResponse(subject);
        }catch(StudentException e){
            throw e;
        }catch(Exception e){
            log.warn("Exception occurred while adding subject, due to {}",e.getMessage());
            return SubjectResponse.builder().build();
        }
    }

    private SubjectResponse mapToSubjectResponse(SubjectEntity subject) {
        return SubjectResponse.builder()
                .subjectCode(subject.getSubjectCode().trim())
                .subjectName(subject.getSubjectName().trim())
                .courseName(subject.getCourse().getCourseName().trim())
                .departmentName(subject.getDepartment().getDepartmentName().trim())
                .semester(subject.getSemester())
                .subjectType(subject.getSubjectType())
                .textBooks(subject.getTextBooks().trim())
                .referenceBooks(subject.getReferenceBooks().trim())
                .creditPoints(subject.getCreditPoints())
                .build();
    }

    private SubjectEntity mapToSubjectEntity(SubjectRequest request, CourseEntity course, DepartmentEntity dept) {
        return SubjectEntity.builder()
                .course(course)
                .department(dept)
                .subjectCode(request.getSubjectCode())
                .subjectName(request.getSubjectName())
                .subjectType(request.getSubjectType())
                .semester(Integer.parseInt(request.getSemester()))
                .creditPoints(request.getCreditPoints())
                .textBooks(request.getTextBooks())
                .referenceBooks(request.getReferenceBooks())
                .build();
    }

    @Override
    public SubjectResponse searchForSubject(String subjectCode) throws StudentException{
        Optional<SubjectEntity> subOpt = Optional.empty();
        SubjectEntity subject = null;
        try{
            log.info("{}, Processing subject search operation",subjectCode);
            subjectCode = validateSubjectCode(subjectCode);
            log.info("After converting to upper case subject code is: {}",subjectCode);
            subject = findSubject(subjectCode);
            log.info("{}, subject fetched from DB: {}",subjectCode, subject);
            return mapToSubjectResponse(subject);
        }catch(StudentException e){
            throw e;
        }catch(Exception e){
            log.warn("Exception occurred while searching for the Subject!");
            return SubjectResponse.builder().build();
        }
    }

    @Override
    public Page<SubjectResponse> getAllSubjects(int page, int size, String sortBy, String orderBy) {
        log.info("fetching all subjects from DB");
        Sort sort = orderBy.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<SubjectEntity> pages = subRepo.findAll(pageable);
        return pages.map(this::mapToSubjectResponse);
    }

    @Override
    public SubjectResponse updateSubject(String subjectCode, SubjectRequest request) throws StudentException{
        SubjectEntity subject = null;
        Optional<CourseEntity> courseOpt = Optional.empty();
        CourseEntity course = null;
        try{
            log.info("{}, processing subject update request.",subjectCode);
            log.info("{}, update request received: {}",subjectCode, request);
            subjectCode = validateSubjectCode(subjectCode);
            subject = findSubject(subjectCode);
            log.info("{}, subject fetched from DB: {}",subjectCode, subject);

            if(!subjectCode.equals(request.getSubjectCode())){
                log.info("Subject Code mismatch, path value = {} and request body value = {}",subjectCode, request.getSubjectCode());
                throw new StudentException("COURSE_022","Subject code mismatch, please provide the same subject code in both request and uri");
            }

            if(request.getSubjectType().equalsIgnoreCase("THEORY")){
                if(!request.getCreditPoints().equals(CREDIT_FOR_THEORY)){
                    log.info("{}, for theory type subject the credit points must be {}",subjectCode, this.CREDIT_FOR_THEORY);
                    throw new StudentException("COURSE_016","Invalid credit points entered!!");
                }
            }else if(request.getSubjectType().equalsIgnoreCase("PRACTICAL")){
                if(!request.getCreditPoints().equals(this.CREDIT_FOR_PRACTICAL)){
                    log.info("{}, for practical type subject the credit points must be {}",subjectCode, this.CREDIT_FOR_THEORY);
                    throw new StudentException("COURSE_017","Invalid credit points entered!!");
                }
            }else{
                log.info("{}, invalid subject type entered, it must be theory or practical",subjectCode);
                throw new StudentException("COURSE_018","Invalid subject type entered!!");
            }


            courseOpt = courseRepo.findByCourseCode(request.getCourseCode());
            if(courseOpt.isEmpty()){
                log.info("{}, Course not exists with the given course code: {}",subjectCode,request.getCourseCode());
                throw new StudentException("COURSE_014","Invalid course provided, please enter a valid course code!!");
            }
            course = courseOpt.get();
            log.info("{}, Course details fetched from DB: {}",subjectCode, course);

            if(course.getDurationSemesters() < Integer.parseInt(request.getSemester())){
                log.info("{}, Invalid semester provided, The course has {} semesters but in the request {} semesters provided.",subjectCode,course.getDurationSemesters(), request.getSemester());
                throw new StudentException("COURSE_015","Invalid semester provided for the course!!");
            }

            subject = subRepo.save(mapToUpdateSubjectEntity(request, subject));
            return mapToSubjectResponse(subject);
        }catch(StudentException e){
            throw e;
        }catch(Exception e){
            log.warn("Exception occurred while updating subject!");
            return SubjectResponse.builder().build();
        }
    }

    private SubjectEntity mapToUpdateSubjectEntity(SubjectRequest request, SubjectEntity subject) {
        subject.setSubjectName(request.getSubjectName());
        subject.setSubjectType(request.getSubjectType());
        subject.setSemester(Integer.parseInt(request.getSemester()));
        subject.setTextBooks(request.getTextBooks());
        subject.setReferenceBooks(request.getReferenceBooks());
        subject.setCreditPoints(request.getCreditPoints());
        return subject;
    }

    @Override
    public boolean deleteSubject(String subjectCode) {
        Optional<SubjectEntity> subOpt = Optional.empty();
        SubjectEntity subject = null;
        try{
            log.info("{}, Processing subject delete request.",subjectCode);
            if(subjectCode == null || subjectCode.isEmpty()){
                log.info("Subject code is mandatory for delete operation.");
                throw new StudentException("","please provide subject code.");
            }
            subOpt = subRepo.findBySubjectCode(subjectCode);
            if(subOpt.isEmpty()){
                log.info("{} subject not exists!!",subjectCode);
                throw new StudentException("-1","Please enter a valid subject code");
            }
            subRepo.delete(subOpt.get());
            return true;
        }catch(StudentException e){
            throw e;
        } catch (Exception e) {
            log.info("Exception occurred while deleting subject.");
            return false;
        }
    }

    private String validateSubjectCode(String subjectCode)throws StudentException{
        if(subjectCode == null || subjectCode.isEmpty()){
            log.info("subjectCode is missing in the request!");
            throw new StudentException("COURSE_020","please provide subject code in the request.");
        }
        String prefix = subjectCode.substring(0,3);
        String code = prefix.toUpperCase();
        code = code + subjectCode.substring(3);
        return code;
    }

    private SubjectEntity findSubject(String subjectCode) throws StudentException{
        Optional<SubjectEntity> subOpt = Optional.empty();
        subOpt = subRepo.findBySubjectCode(subjectCode);
        if(subOpt.isEmpty()){
            log.info("{}, subject not exists in DB",subjectCode);
            throw new StudentException("COURSE_021","subject code not exists, please provide a valid subject code!!");
        }
        return subOpt.get();
    }

}
