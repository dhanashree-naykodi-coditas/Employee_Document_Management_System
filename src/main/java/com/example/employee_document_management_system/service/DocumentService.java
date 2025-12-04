package com.example.employee_document_management_system.service;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.employee_document_management_system.dto.BaseResponseDto;
import com.example.employee_document_management_system.dto.DocumentResponseDto;
import com.example.employee_document_management_system.entity.Document;
import com.example.employee_document_management_system.entity.User;
import com.example.employee_document_management_system.exception.FileNotFoundException;
import com.example.employee_document_management_system.exception.UserNotFoundException;
import com.example.employee_document_management_system.repository.DocumentRepository;
import com.example.employee_document_management_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class DocumentService {

    private final Cloudinary cloudinary;
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    @Autowired
    public DocumentService(Cloudinary cloudinary, DocumentRepository documentRepository, UserRepository userRepository) {
        this.cloudinary = cloudinary;
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }


    public BaseResponseDto<Void> uploadDocument(MultipartFile file) {

            if (file.isEmpty()) {
                throw new FileNotFoundException("File is empty");
            }

        String originalName = file.getOriginalFilename();

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User employee = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("Employee not found"));

        Map<String, Object> uploadParams = new HashMap<>();
        uploadParams.put("resource_type", "raw");
        Map uploadResult;

        try {
            uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadParams);
        } catch (IOException e) {
            throw new RuntimeException("File upload failed " + e.getMessage());
        }

        String url = uploadResult.get("secure_url").toString();
        String publicId = uploadResult.get("public_id").toString();

        Document doc = new Document();
        doc.setTitle(originalName);
        doc.setFilePath(url);
        doc.setPublicId(publicId);
        doc.setEmployee(employee);
        doc.setUploadedAt(LocalDateTime.now());
        documentRepository.save(doc);

        return new BaseResponseDto<>(true, "Document uploaded successfully", null);
    }



    public BaseResponseDto<Page<DocumentResponseDto>> getAllDocuments(Pageable pageable) {

        Page<Document> documents = documentRepository.findAll(pageable);
        if(documents.isEmpty()) {
            return new BaseResponseDto<>(true, "No documents found", null);
        }

        Page<DocumentResponseDto> documentDto = documents.map(document -> {
            DocumentResponseDto responseDto = new DocumentResponseDto();
            responseDto.setDocumentId(document.getId());
            responseDto.setTitle(document.getTitle());
            responseDto.setPublicId(document.getPublicId());
            responseDto.setUploadedAt(document.getUploadedAt());
            return responseDto;
        });
        return new BaseResponseDto (true, "Documents fetched successfully", documentDto);

    }

    public BaseResponseDto<Page<DocumentResponseDto>> getMyDocuments(Pageable pageable) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User with given mail does not exists"));

        Page<Document> documents = documentRepository.findByEmployee_Id(user.getId(), pageable);

        if (documents.isEmpty()) {
            return new BaseResponseDto<>(true, "No documents found for this employee", null);
        }

        Page<DocumentResponseDto> documentDto = documents.map(document -> {
            DocumentResponseDto dto = new DocumentResponseDto();
            dto.setDocumentId(document.getId());
            dto.setTitle(document.getTitle());
            dto.setPublicId(document.getPublicId());
            dto.setUploadedAt(document.getUploadedAt());
            return dto;
        });

        return new BaseResponseDto<>(true, "Employee documents fetched successfully", documentDto);
    }



    public BaseResponseDto<Void> deleteDocument(Long docId) {

        if(docId < 1){
            throw new IllegalArgumentException("Id should be greater than 0");
        }

        Document doc = documentRepository.findById(docId).orElseThrow(() -> new RuntimeException("Document not found"));

        try {
            cloudinary.uploader().destroy(doc.getPublicId(), ObjectUtils.emptyMap());
            documentRepository.delete(doc);
            return new BaseResponseDto<>(true, "Document deleted", null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete document: " + e.getMessage());
        }
    }

}
