package com.example.employee_document_management_system.controller;


import com.example.employee_document_management_system.dto.*;
import com.example.employee_document_management_system.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping("/myProfile")
    public BaseResponseDto<EmployeeResponseDto> getProfile () {
        return userService.getProfile();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/profile/{userId}")
    public BaseResponseDto<EmployeeResponseDto> getProfileById (@NotNull @PathVariable Long userId) {
        return userService.getProfileById(userId);
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getUsers")
    public BaseResponseDto<Page<EmployeeResponseDto>> getAllProfiles (
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        return userService.getAllProfiles(pageable);
    }

    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("/deleteMyProfile")
    public BaseResponseDto<Void> deleteUser () {
        return userService.deleteEmployee();
    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{userId}")
    public BaseResponseDto<Void> deleteUserById (@NotNull @PathVariable Long userId) {
        return userService.deleteEmployeeById(userId);
    }


    @PutMapping("/updateProfile")
    public BaseResponseDto<Void> updateProfile (@Valid @RequestBody UpdateProfileDto updateProfileDto) {
        return userService.updateProfile(updateProfileDto);
    }

}
