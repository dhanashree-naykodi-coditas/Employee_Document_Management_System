package com.example.employee_document_management_system.dto;


import com.example.employee_document_management_system.constants.Role;
import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmployeeResponseDto {

    Long userId;
    String name;
    String email;
    Role role;
    LocalDateTime registeredAt;
}
