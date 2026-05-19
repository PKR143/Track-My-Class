package com.myclass.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "attendance_record",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"session_id", "student_id"}
        )
)
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class AttendanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
//    @ManyToOne
    @JoinColumn(name = "session_id", nullable = false)
    private AttendanceSession session;

    @ManyToOne(fetch = FetchType.LAZY)
//    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private StudentEntity student;

    // PRESENT / ABSENT / LATE
    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "remarks")
    private String remarks;
}
