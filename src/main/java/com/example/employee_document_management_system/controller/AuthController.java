package com.example.employee_document_management_system.controller;

import com.example.employee_document_management_system.dto.BaseResponseDto;
import com.example.employee_document_management_system.dto.CreateEmployeeDto;
import com.example.employee_document_management_system.dto.LoginDto;
import com.example.employee_document_management_system.dto.LoginResponseDto;
import com.example.employee_document_management_system.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public BaseResponseDto<Void> registerEmployee (@Valid @RequestBody CreateEmployeeDto createEmployeeDto) {
        return userService.registerEmployee(createEmployeeDto);
    }

    @PostMapping("/login")
    public BaseResponseDto<LoginResponseDto> login (@Valid @RequestBody LoginDto loginDto) {
        return userService.loginUser(loginDto);
    }

}
