package com.myclass.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Entity
//@Table(name="fees_entity")
@Data
@AllArgsConstructor @NoArgsConstructor
public class FeesEntity {

    @Column(name="fees_id")
    private Long feesId;

    @OneToOne
    @JoinColumn(name="student_id", referencedColumnName = "student_id")
    private StudentEntity student;

    @Column(name="total_fees")
    private Double totalFees;

    @Column(name="fees_paid")
    private Double feesPaid;

    @Column(name="fees_due")
    private Double feesDue;


}
