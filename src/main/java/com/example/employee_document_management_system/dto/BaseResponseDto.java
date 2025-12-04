package com.example.employee_document_management_system.dto;


import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter
public class BaseResponseDto <T> {

    private boolean success;
    private String message;
    private T data;
}
