package com.myclass.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "module_entity")
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ModuleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Column(name = "module_number", nullable = false)
    private Integer moduleNumber;
    @Column(name = "number_of_periods")
    private Integer numberOfPeriods;
    @Column(name = "module_name")
    private String moduleName;
    @Column(name = "contents", columnDefinition = "TEXT")
    private String contents;
    @Column(name = "semester")
    private Integer semester;
    @Column(nullable = false)
    private String subjectCode;

    @ManyToOne(fetch = FetchType.LAZY)
    private SubjectEntity subject;


}
