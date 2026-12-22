package com.minibank.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Bộ xử lý ngoại lệ toàn cục cho các REST controller trong ứng dụng.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Xử lý ngoại lệ {@link IllegalArgumentException} và trả về phản hồi HTTP 400 (Bad Request).
     *
     * @param ex ngoại lệ tham số không hợp lệ
     * @return phản hồi chứa thời điểm xảy ra lỗi và thông báo lỗi
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "error", ex.getMessage()
        ));
    }

    /**
     * Xử lý ngoại lệ {@link IllegalStateException} và trả về phản hồi HTTP 409 (Conflict).
     *
     * @param ex ngoại lệ trạng thái xung đột
     * @return phản hồi chứa thời điểm xảy ra lỗi và thông báo lỗi
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "error", ex.getMessage()
        ));
    }

    /**
     * Xử lý ngoại lệ {@link SecurityException} và trả về phản hồi HTTP 403 (Forbidden).
     *
     * @param ex ngoại lệ vi phạm quyền truy cập
     * @return phản hồi chứa thời điểm xảy ra lỗi và thông báo lỗi
     */
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, Object>> handleForbidden(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "error", ex.getMessage()
        ));
    }
}
