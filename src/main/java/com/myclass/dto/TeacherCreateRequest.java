package com.myclass.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TeacherCreateRequest {

    @NotBlank(message = "Name is required")
    @Pattern(
            regexp = "^[A-Za-z ]{2,50}$",
            message = "Please provide a valid name"
    )
    private String name;


    @NotBlank(message = "registration number is required!!")
    private String registrationNumber;

    @NotBlank(message = "Gender is required")
    @Pattern(
            regexp = "^(Male|Female|Other)$",
            message = "Gender must be Male, Female, or Other"
    )
    private String gender;

    @NotNull(message = "Date of birth is required")
    private LocalDate dob;

    @NotBlank(message = "Specification is required")
    private String specification;

    @NotBlank(message = "Experience is required")
    private String experience;

    @NotBlank(message = "Qualification is required")
    private String qualification;

    @NotBlank(message = "Contact number is required")
    @Pattern(
            regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10,15}$",
            message = "Please provide a valid contact number"
    )
    private String contact;

    @NotBlank(message = "Mail id is required")
    @Email(message = "Please provide a valid mail id")
    private String mailId;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Department id is required")
    private String departmentId;


}
