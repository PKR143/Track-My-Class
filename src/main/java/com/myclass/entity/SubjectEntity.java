package com.myclass.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "subject_entity")
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class SubjectEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Column(name = "subject_code")
    private String subjectCode;
    @Column(name = "subject_name")
    private String subjectName;
    @Column(name = "semester", nullable = false)
    private Integer semester;
    @Column(name = "text_books")
    private String textBooks;
    @Column(name = "reference_books")
    private String referenceBooks;
    @Column(name = "credit_points")
    private Integer creditPoints;
    @Column(name = "subject_type")
    private String subjectType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private DepartmentEntity department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private CourseEntity course;

}
