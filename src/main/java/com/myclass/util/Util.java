package com.myclass.util;

import com.myclass.dto.GeneralResponse;
import com.myclass.dto.Response;
import com.myclass.dto.SignUpRequest;
import com.myclass.dto.TeacherUpdateRequest;
import com.myclass.entity.StudentEntity;
import com.myclass.entity.TeacherEntity;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Date;

public class Util {

    private static final String STUDENT_ROLE = "STUDENT";

    private static final String TEACHER_ROLE = "TEACHER";


    public static GeneralResponse mapToGeneralResponse(Response response, String status, String statusDesc ){
        return new GeneralResponse(response, status, statusDesc);
    }
    public static TeacherEntity updateTeacherDetails(TeacherUpdateRequest teacher, String regNo){
        return TeacherEntity.builder()
                .registrationNumber(regNo)
                .specification(teacher.getSpecification())
                .qualification(teacher.getQualification())
                .address(teacher.getAddress())
                .dob(teacher.getDob())
                .contact(teacher.getContact())
                .gender(teacher.getGender())
                .mailId(teacher.getMailId())
                .experience(teacher.getExperience())
                .name(teacher.getName())
                .updatedAt(LocalDateTime.now().toString())
                .build();
    }

    public  static String generateUid() {
        Date dNow = new Date();
        SimpleDateFormat ft = new SimpleDateFormat("yyyyMMddHHmmssSS");
        String datetime = ft.format(dNow);
        return datetime;
    }

    public static String generateTS() {
        ZonedDateTime currentDateTime = ZonedDateTime.now();
        ZonedDateTime istDateTime = currentDateTime.withZoneSameInstant(java.time.ZoneId.of("Asia/Kolkata"));
        DateTimeFormatter date = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return istDateTime.format(date);
    }

    public static String generatePassword(LocalDate dob){
        DateTimeFormatter date = DateTimeFormatter.ofPattern("ddMMyyyy");
        return date.format(dob);
    }

    public static SignUpRequest mapToSignUpRequest(StudentEntity student){
        return SignUpRequest.builder()
                .username(student.getRegistrationNumber())
                .password(generatePassword(student.getDateOfBirth()))
                .email(student.getEmail())
                .role(STUDENT_ROLE)
                .build();
    }

    public static SignUpRequest mapToSignUpRequest(TeacherEntity student){
        return SignUpRequest.builder()
                .username(student.getRegistrationNumber())
                .password(generatePassword(student.getDob()))
                .email(student.getMailId())
                .role(TEACHER_ROLE)
                .build();
    }

}
