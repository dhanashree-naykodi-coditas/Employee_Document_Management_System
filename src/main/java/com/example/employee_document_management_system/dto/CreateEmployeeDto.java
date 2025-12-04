package com.example.employee_document_management_system.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter
public class CreateEmployeeDto {


    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name can only contain letters and spaces")
    private String name;


    @Email(message = "Enter valid email")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;


    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 30, message = "Password must be in between 8 to 30 length")
    private String password;



}
