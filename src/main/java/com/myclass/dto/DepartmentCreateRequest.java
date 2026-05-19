package com.myclass.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor @Builder @ToString
public class DepartmentCreateRequest {

   @NotBlank(message = "Department code is required!!")
    private String departmentCode;

   @NotBlank(message = "Department Name is required, please provide department name.")
   @Pattern(regexp = "^[A-Za-z ]{2,50}$",message = "Please provide a valid department name.")
    private String departmentName;

   @NotBlank(message = "Hod name is must required.")
   @Pattern(regexp = "^[A-Za-z ]{2,50}$",message = "Enter a valid name for HOD.")
    private String hodName;

    @NotBlank(message = "Mail id of HOD is required.")
    @Email(message = "Invalid mail provided!!")
    private String hodEmail;

    @NotBlank(message = "Contact information of HOD is required.")
    @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10,15}$", message = "Please provide a valid contact number!!")
    private String hodContact;


}
