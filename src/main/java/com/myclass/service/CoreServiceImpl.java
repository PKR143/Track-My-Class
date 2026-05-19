//package com.myclass.service;
//
//import com.myclass.classUtils.MCA;
//import com.myclass.dto.GeneralResponse;
//import com.myclass.dto.StudentDto;
//import com.myclass.dto.StudentListResponse;
//import com.myclass.dto.StudentResponse;
//import com.myclass.exception.StudentException;
//import com.myclass.entity.DepartmentEntity;
//import com.myclass.entity.SequenceEntity;
//import com.myclass.entity.StudentEntity;
//import com.myclass.repository.DepartmentRepo;
//import com.myclass.repository.SequenceRepo;
//
//import org.apache.commons.lang3.StringUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class CoreServiceImpl implements CoreService{
//
//    @Autowired
//    SequenceRepo sequence;
//
//    @Autowired
//    DepartmentRepo departmentRepo;
//
//    private static final Logger logger = LoggerFactory.getLogger(CoreServiceImpl.class);
//
//    @Override
//    public StudentEntity mapStudent(StudentDto student) throws StudentException,NumberFormatException{
//        logger.info("mapping student dto to student entity");
//        StudentEntity studentEntity = new StudentEntity();
//
//
//
//        if(student.getName().trim().isEmpty()){
//            throw new StudentException("-1", "please try with valid name");
//        }
//        String[] name = student.getName().split(" ");
//        studentEntity.setFirstName(name[0]);
//        if(name.length == 2 || name.length == 3) {
//            if (name.length == 2) {
//                studentEntity.setMiddleName("");
//                studentEntity.setLastName(name[1]);
//            } else {
//                studentEntity.setMiddleName(name[1]);
//                studentEntity.setLastName(name[2]);
//            }
//        }
//        studentEntity.setFatherName(student.getFatherName());
//        studentEntity.setMotherName(student.getMotherName());
//        studentEntity.setAddress(student.getAddress());
//        studentEntity.setCaste(student.getCaste());
//        studentEntity.setDob(student.getDob());
//        studentEntity.setAdmissionDate(LocalDate.now());
//        studentEntity.setContactNumber(student.getContactNumber());
//        studentEntity.setMailId(student.getMailId());
//        studentEntity.setNationality(student.getNationality());
//        studentEntity.setGender(student.getGender());
//
//        DepartmentEntity departmentEntity ;
//        Optional<DepartmentEntity> departmentOpt = departmentRepo.findById(MCA.DEPARTMENT_ID);
//
//        if(departmentOpt.isEmpty()){
//            throw new StudentException("-1", "Please try again with a valid department");
//        }
//        departmentEntity = departmentOpt.get();
//        studentEntity.setDepartment(departmentEntity);
//        Long regNo = generateId(MCA.DEPARTMENT_ID, MCA.COURSE_ID);
//
//        studentEntity.setStudentId(regNo);
//        logger.info("successfully mapped student dto to student entity");
//        return studentEntity;
//    }
//
//    @Override
//    public String findCourse(Long id) {
//        logger.info("finding course via course id"+id);
//        String ids = id.toString();
//        ids = ids.substring(7,10);
//        if(ids.equals("151"))
//            return "MCA";
//        throw new StudentException("-1", id+"course not found");
//
//    }
//
//    @Override
//    public StudentResponse prepareStudentResponse(StudentEntity studentEntity) throws StudentException {
//        logger.info("preparing student response");
//        StudentResponse response = new StudentResponse();
//        response.setId(studentEntity.getStudentId());
//        if (studentEntity.getMiddleName().equals("")) {
//            response.setName(studentEntity.getFirstName() +" " + studentEntity.getLastName());
//        } else {
//            response.setName(studentEntity.getFirstName() + " " + studentEntity.getMiddleName() + " " + studentEntity.getLastName());
//        }
//        response.setDepartmentName(studentEntity.getDepartment().getDepartmentName());
//
//        String courseName = findCourse(studentEntity.getStudentId());
//
//        if (courseName == null || courseName.isEmpty()) {
//            throw new StudentException("-1", "unable to fetch course name, please try again after some time");
//        }
//        response.setCourseName(courseName);
//        response.setStatus("Student Added Successfully!");
//        return response;
//    }
//
//    @Override
//    public GeneralResponse prepareGeneralResponse(String code, String msg) {
//        logger.info("preparing general response");
//        GeneralResponse response = new GeneralResponse();
//        response.setStatus(code);
//        response.setStatusDesc(msg);
//        return  response;
//    }
//
//    @Override
//    public Integer calculateAge(LocalDate dob) {
//        return LocalDate.now().getYear() - dob.getYear();
//    }
//
//    public Long generateId(Long departmentId, Long courseId) throws StudentException, NumberFormatException {
//        logger.info("generating id for student");
//        LocalDate date = LocalDate.now();
//        Integer yearInt = date.getYear();
//        String year = yearInt.toString().substring(2);
//
//        Integer monthInt = date.getMonthValue();
//        String month = monthInt.toString();
//        month = StringUtils.leftPad(month, 2, "0");
//
//        String num = getSequence();
//
//        return Long.parseLong(year+month+departmentId+courseId+num);
//    }
//
//    private String getSequence() throws StudentException{
//        logger.info("generating sequence for student");
//        List<SequenceEntity> seqList= sequence.findAll();
//        SequenceEntity sequence1 = null;
//        //for the very first time at the server start up, and if the data is deleted in between
//        if(seqList.isEmpty()){
//            sequence1 = new SequenceEntity();
//            sequence1.setSeq(0L);
//            sequence.save(sequence1);
//            seqList = sequence.findAll();
//        }
//        sequence1 = seqList.get(0);
//        Optional<SequenceEntity> sequenceEntityOptional = sequence.findBySeq(sequence1.getSeq());
//        if(sequenceEntityOptional.isEmpty()){
//            throw new StudentException("-1", "error in fetching the sequence from database");
//        }
//        sequence1 = sequenceEntityOptional.get();
//        sequence1.setSeq(sequence1.getSeq()+1L);
//        sequence.save(sequence1);
//
//        return StringUtils.leftPad(sequence1.getSeq().toString(), 4, "0");
//    }
//    private StudentListResponse mapToStudentResponse(StudentEntity s) {
//        StudentListResponse response = new StudentListResponse();
//        response.setId(s.getStudentId());
//        response.setName(s.getFirstName()+" "+ ((s.getMiddleName() == null ?"":s.getMiddleName())+ " "+s.getLastName()));
//        response.setDepartmentName(s.getDepartment().getDepartmentName());
//        response.setCourseName(findCourse(s.getStudentId()));
//        response.setAge(calculateAge(s.getDob()));
//        response.setAddress(s.getAddress());
//        response.setContactNumber(s.getContactNumber());
//        return response;
//    }
//
//
//}
