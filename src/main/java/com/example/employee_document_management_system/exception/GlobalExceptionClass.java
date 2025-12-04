package com.example.employee_document_management_system.exception;


import com.example.employee_document_management_system.dto.BaseResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionClass {


    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<BaseResponseDto> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
        BaseResponseDto error = new BaseResponseDto(
                false,
                "USER EXISTS",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }



    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<BaseResponseDto> handleUserNotFoundException(UserNotFoundException ex) {
        BaseResponseDto error = new BaseResponseDto(
                false,
                "USER NOT FOUND",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }



    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<BaseResponseDto> handleInvalidCredentialsException(InvalidCredentialsException ex) {
        BaseResponseDto error = new BaseResponseDto(
                false,
                "INVALID CREDENTIALS",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }


    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<BaseResponseDto> handleIllegalArgumentException(IllegalArgumentException ex) {
        BaseResponseDto error = new BaseResponseDto(
                false,
                "INVALID DATA",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<BaseResponseDto> handleFileNotFoundException(FileNotFoundException ex) {
        BaseResponseDto error = new BaseResponseDto(
                false,
                "FILE NOT FOUND",
                ex.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }



    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponseDto> handleValidationException(MethodArgumentNotValidException ex) {

        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid input");

        BaseResponseDto error = new BaseResponseDto(
                false,
                "VALIDATION_ERROR",
                errorMessage
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

}
