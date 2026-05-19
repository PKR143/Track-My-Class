package com.myclass.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name="sequence_entity")
public class SequenceEntity {

    /**
     * the current field is used to track the sequence for a student,
     * it will help at the time of Student registration number/ id generation
     * for the first time means at the server startup the current value is set to zero,
     * then increment it by one and update the value in database;
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long current;

    private Long seq;

}
