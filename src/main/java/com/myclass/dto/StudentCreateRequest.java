
package com.myclass.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class StudentCreateRequest {

    @NotBlank(message = "First name is required")
    @Pattern(regexp = "^[A-Za-z ]{2,50}$", message = "Please provide valid first name!!")
    private String firstName;

    @Pattern(regexp = "^[A-Za-z ]{2,50}$", message = "please provide valid middle name")
    private String middleName;

    @NotBlank(message = "Last name is required")
    @Pattern(regexp = "^[A-Za-z ]{2,50}$", message = "please provide valid last name")
    private String lastName;

    @NotBlank(message = "Father name is required")
    private String fatherName;

    @NotBlank(message = "Mother name is required")
    private String motherName;

    @Past(message = "Invalid Date of birth detected!!")
    private LocalDate dateOfBirth;

    @Pattern(regexp = "^(MALE|FEMALE|OTHERS|male|female|others)$", message = "Please provide the gender details like (MALE, FEMALE, OTHERS, male, female, others)")
    private String gender;

    private String address;

    @NotBlank(message = "You have to specify the nationality.")
    private String nationality;

    private String caste;

    @NotBlank(message = "mail id is required!!")
    @Email(message = "Invalid email")
    private String email;

    @NotBlank(message = "Contact number is required.")
    @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10,15}$", message = "Please provide a valid contact number!!")
    private String contactNumber;

    @NotBlank(message = "Department code is required")
    private String departmentCode;

    @NotBlank(message = "Course code is required")
    private String courseCode;

//    @NotBlank(message = "Class ID is required")
//    private Long classId;
}




//package com.myclass.dto;
//
//import jakarta.persistence.Column;
//import jakarta.validation.constraints.*;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//import java.time.LocalDate;
//
//@Data
//@NoArgsConstructor @AllArgsConstructor
//public class StudentDto {
//
//    @NotNull(message = "student name is required")
//    @Pattern(regexp = "^[A-Za-z ]{2,50}$", message = "Name must contain only letters & spaces (2–50 characters)")
//    private String name;
//
//    @NotNull(message = "father name is required")
//    @Pattern(regexp = "^[A-Za-z ]{2,50}$", message = "Father's name must be valid")
//    private String fatherName;
//
//    @NotNull(message = "mother name is required")
//    @Pattern(regexp = "^[A-Za-z ]{2,50}$", message = "Mother's name must be valid")
//    private String motherName;
//
//    @PastOrPresent(message = "Please enter a valid date")
//    private LocalDate dob;
//
//    @Pattern(regexp = "^[A-Za-z0-9.,\\-\\/ ]{5,100}$", message = "Address must be 5–100 characters and can include letters, numbers, commas, dots, hyphens, and slashes")
//    private String address;
//
//    @Pattern(regexp = "^(Male|Female|Other|MALE|male|FEMALE|female|other|OTHER)$", message = "Gender must be Male, Female, or Other")
//    private String gender;
//
//    @Pattern(regexp = "^[A-Za-z ]{2,30}$", message = "Nationality must contain only letters and spaces (2–30 characters)")
//    private String nationality;
//
//    @Pattern(regexp = "^[A-Za-z ]{2,30}$", message = "Caste must contain only letters and spaces (2–30 characters)")
//    private String caste;
//
//    @NotNull(message = "mail id is required")
//    @Email(message = "Invalid email format")
//    private String mailId;
//
//    @NotNull(message = "contact number is required")
//    @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10,15}$", message = "Contact number must be 10–15 digits and can include country code")
//    private String contactNumber;
//
////    @NotNull(message = "admission date is required")
////    @PastOrPresent(message = "Please try with a valid date")
////    private LocalDate admissionDate;
//
//    @Pattern(regexp = "^[A-Za-z ]{2,50}$", message = "Department name must contain only letters and spaces (2–50 characters)")
//    private String departmentName;
//
//    @Pattern(regexp = "^[A-Za-z0-9 ]{2,50}$", message = "Course name must contain only letters, numbers, and spaces (2–50 characters)")
//    private String courseName;
//
//
//}
