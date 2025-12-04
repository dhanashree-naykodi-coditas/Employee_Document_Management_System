package com.example.employee_document_management_system.controller;


import com.example.employee_document_management_system.dto.BaseResponseDto;
import com.example.employee_document_management_system.dto.DocumentResponseDto;
import com.example.employee_document_management_system.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private DocumentService documentService;

    @Autowired
    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/upload")
    public BaseResponseDto<Void> uploadDocument(@RequestParam("file") MultipartFile file)
    {
        return documentService.uploadDocument(file);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAll")
    public BaseResponseDto<Page<DocumentResponseDto>> getAllDocuments (
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "uploadedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction)
    {
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        return documentService.getAllDocuments(pageable);

    }


    @PreAuthorize("hasRole('USER')")
    @GetMapping("/myDocuments")
    public BaseResponseDto<Page<DocumentResponseDto>> getMyDocuments (
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "uploadedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction)
    {
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        return documentService.getMyDocuments(pageable);

    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete")
    public BaseResponseDto<Void> deleteDocument (Long doc_id) {
        return documentService.deleteDocument(doc_id);
    }




}
