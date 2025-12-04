package com.example.employee_document_management_system.service;

import com.example.employee_document_management_system.constants.Role;
import com.example.employee_document_management_system.dto.*;
import com.example.employee_document_management_system.entity.User;
import com.example.employee_document_management_system.exception.InvalidCredentialsException;
import com.example.employee_document_management_system.exception.UserAlreadyExistsException;
import com.example.employee_document_management_system.exception.UserNotFoundException;
import com.example.employee_document_management_system.repository.UserRepository;
import com.example.employee_document_management_system.security.JwtAuth;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuth jwtAuth;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtAuth jwtAuth) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtAuth = jwtAuth;
    }


    @Transactional
    public BaseResponseDto<Void> registerEmployee(@Valid CreateEmployeeDto createEmployeeDto) {

        if(userRepository.findByEmail(createEmployeeDto.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("User already exists with given email");
        }

        User employee = new User();
        employee.setName(createEmployeeDto.getName());
        employee.setEmail(createEmployeeDto.getEmail());
        employee.setPassword(passwordEncoder.encode(createEmployeeDto.getPassword()));
        employee.setRole(Role.USER);
        employee.setRegisteredAt(LocalDateTime.now());
        userRepository.save(employee);
        return new BaseResponseDto<>(true, "Employee created successfully", null);
    }


    public BaseResponseDto<LoginResponseDto> loginUser(LoginDto loginDto) {

        User user = userRepository.findByEmail(loginDto.getEmail()).orElseThrow(() -> new UserNotFoundException("User with given mail does not exists"));
        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid password");
        }

        String jwtToken = jwtAuth.generateToken(user);

        LoginResponseDto responseDto = new LoginResponseDto();
        responseDto.setUserId(user.getId());
        responseDto.setJwtToken(jwtToken);

        //        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
//        responseDto.setRefreshToken(refreshToken.getToken());
        return new BaseResponseDto<>(true, "Login success", responseDto);
    }


    public BaseResponseDto<EmployeeResponseDto> getProfile () {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> user = userRepository.findByEmail(email);
        if(user.isEmpty()) {
            throw new UserNotFoundException("No authenticated user found");
        }
        EmployeeResponseDto responseDto = new EmployeeResponseDto();
        responseDto.setEmail(user.get().getEmail());
        responseDto.setUserId(user.get().getId());
        responseDto.setRole(user.get().getRole());
        responseDto.setName(user.get().getName());
        responseDto.setRegisteredAt(user.get().getRegisteredAt());
        return new BaseResponseDto<>(true, "Profile fetched successfully", responseDto);
    }

    public BaseResponseDto<EmployeeResponseDto> getProfileById (Long userId) {

        if(userId < 1){
            throw new IllegalArgumentException("Id should be greater than 0");
        }

        Optional<User> user = userRepository.findById(userId);
        if(user.isEmpty()) {
            throw new UserNotFoundException("No user found");
        }
        EmployeeResponseDto responseDto = new EmployeeResponseDto();
        responseDto.setEmail(user.get().getEmail());
        responseDto.setUserId(user.get().getId());
        responseDto.setRole(user.get().getRole());
        responseDto.setName(user.get().getName());
        responseDto.setRegisteredAt(user.get().getRegisteredAt());

        return new BaseResponseDto<>(true, "Profile by id fetched successfully", responseDto);
    }



    public BaseResponseDto<Page<EmployeeResponseDto>> getAllProfiles(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);

        if(users.isEmpty()) {
            return new BaseResponseDto<>(true, "No users found", null);
        }

        Page<EmployeeResponseDto> dtoPage = users.map(user -> {
            EmployeeResponseDto dto = new EmployeeResponseDto();
            dto.setUserId(user.getId());
            dto.setName(user.getName());
            dto.setEmail(user.getEmail());
            dto.setRole(user.getRole());
            return dto;
        });

        return new BaseResponseDto (true, "Users fetched successfully", dtoPage);

    }


    @Transactional
    public BaseResponseDto<Void> deleteEmployee () {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        if(email == null) {
            throw new UserNotFoundException("No authenticated user found");
        }

        Optional<User> user = userRepository.findByEmail(email);
        if(user.isEmpty()) {
            throw new UserNotFoundException("No authenticated user found");
        }
        userRepository.delete(user.get());
        return new BaseResponseDto<>(true, "Employee deleted successfully", null);
    }


    @Transactional
    public BaseResponseDto<Void> deleteEmployeeById(Long userId) {

        if(userId < 1){
            throw new IllegalArgumentException("Id should be greater than 0");
        }
        Optional<User> user = userRepository.findById(userId);
        if(user.isEmpty()) {
            throw new UserNotFoundException("No user found");
        }

        userRepository.deleteById(userId);
        return new BaseResponseDto<>(true, "Profile deleted by id successfully", null);
    }


    public BaseResponseDto<Void> updateProfile(UpdateProfileDto dto) {

        if ((dto.getName() == null || dto.getName().isBlank()) && (dto.getEmail() == null || dto.getEmail().isBlank()) && (dto.getPassword() == null || dto.getPassword().isBlank())) {
            throw new InvalidCredentialsException("At least one field is required to update profile");
        }

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("No authenticated user found"));

        if (dto.getName() != null && !dto.getName().isBlank()) {
            user.setName(dto.getName());
        }
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            if (!dto.getEmail().equals(user.getEmail()) && userRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new UserAlreadyExistsException("Email already in use by another user");
            }
            user.setEmail(dto.getEmail());
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        userRepository.save(user);
        return new BaseResponseDto<>(true, "Profile updated successfully", null);
    }

}
