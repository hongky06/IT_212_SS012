package com.example.account.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * Class cấu hình xử lý ngoại lệ tập trung (Global Exception Handler) 
 * cho toàn bộ ứng dụng bằng @ControllerAdvice.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Bắt ngoại lệ MethodArgumentNotValidException ném ra khi Validate DTO thất bại.
     *
     * @param ex Ngoại lệ chứa danh sách các lỗi validation.
     * @return Cấu trúc JSON chứa field lỗi và message tương ứng, HTTP 400.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        
        // Duyệt qua tất cả các lỗi binding field và lưu vào map
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    /**
     * Bắt ngoại lệ nghiệp vụ IllegalArgumentException (ví dụ: Trùng email, trùng CCCD).
     *
     * @param ex Ngoại lệ nghiệp vụ do Service ném ra.
     * @return JSON chứa message lỗi, HTTP 400.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}
