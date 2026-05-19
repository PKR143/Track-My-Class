package com.myclass.dto;

import com.myclass.entity.AttendanceSession;
import com.myclass.entity.StudentEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AttendanceRecordResponse {

    private Long id;

    private Long sessionId;

    private String studentRegistrationNumber;

    private String studentName;

    private String status;

}
