package com.example.employee_document_management_system.dto;


import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DocumentResponseDto {

    Long documentId;
    String publicId;
    String title;
    LocalDateTime uploadedAt;

//    User employee
}
