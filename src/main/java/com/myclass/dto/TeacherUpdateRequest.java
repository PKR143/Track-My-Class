package com.myclass.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TeacherUpdateRequest {

    @Pattern(
            regexp = "^[A-Za-z ]{2,50}$",
            message = "Please provide a valid name"
    )
    private String name;

    @Pattern(
            regexp = "^(Male|Female|Other)$",
            message = "Gender must be Male, Female, or Other"
    )
    private String gender;

    private LocalDate dob;

    private String specification;

    private String experience;

    private String qualification;

    @Pattern(
            regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10,15}$",
            message = "Please provide a valid contact number"
    )
    private String contact;

    @Email(message = "Please provide a valid mail id")
    private String mailId;

    private String address;

}
