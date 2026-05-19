package com.myclass.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_session",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"schedule_id", "session_date"}
        )
)
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class AttendanceSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The specific schedule slot (period) for which attendance is being marked
    // This tells us: which class, which subject, which teacher, which day, what time
//    @ManyToOne(fetch = FetchType.LAZY)
    @ManyToOne
    @JoinColumn(name = "schedule_id", nullable = false)
    private ClassScheduleEntity schedule;

    // Teacher who actually marked the attendance
    // May differ from schedule.teacher (e.g. substitute teacher)
//    @ManyToOne(fetch = FetchType.LAZY)
    @ManyToOne
    @JoinColumn(name = "marked_by", nullable = false)
    private TeacherEntity markedBy;

    // Date on which this session was conducted
    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "created_at")
    private LocalDate createdAt = LocalDate.now();
}