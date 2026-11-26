package com.example.md3.exceptions;

import com.example.md3.models.constants.FieldLabels;
import com.example.md3.models.dto.res.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(BindException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            String msg = fe.isBindingFailure()
                    ? formatError(fe.getField(), ex.getBindingResult().getFieldType(fe.getField()))
                    : fe.getDefaultMessage();
            errors.putIfAbsent(fe.getField(), msg);
        }
        return build(errors, "Dữ liệu không hợp lệ", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<ApiResponse<Object>> handleDuplicate(DuplicateException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        errors.put(ex.getField(), ex.getMessage());
        return build(errors, ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequest(BadRequestException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        errors.put(ex.getField(), ex.getMessage());
        return build(errors, ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFound(NotFoundException ex) {
        return build(Map.of("error", ex.getMessage()), ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return build(Map.of("error", ex.getMessage()), ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String msg = formatError(ex.getName(), ex.getRequiredType());
        return build(Map.of(ex.getName(), msg), msg, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingParam(MissingServletRequestParameterException ex) {
        String msg = FieldLabels.of(ex.getParameterName()) + " không được để trống";
        return build(Map.of(ex.getParameterName(), msg), msg, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotReadable(HttpMessageNotReadableException ex) {
        String msg = "Dữ liệu gửi lên không đúng định dạng";
        return build(Map.of("body", msg), msg, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        String msg = "Content-Type không được hỗ trợ: " + ex.getContentType();
        return build(Map.of("contentType", msg), msg, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethod(HttpRequestMethodNotSupportedException ex) {
        String msg = "Phương thức " + ex.getMethod() + " không được hỗ trợ";
        return build(Map.of("method", msg), msg, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Object>> handleMaxUpload(MaxUploadSizeExceededException ex) {
        String msg = FieldLabels.of("design") + " vượt quá kích thước cho phép";
        return build(Map.of("design", msg), msg, HttpStatus.CONTENT_TOO_LARGE);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoResource(NoResourceFoundException ex) {
        String msg = "Không tìm thấy đường dẫn: /" + ex.getResourcePath();
        return build(Map.of("path", msg), msg, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception ex) {
        return build(Map.of("error", String.valueOf(ex.getMessage())), "Lỗi hệ thống", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private String formatError(String field, Class<?> type) {
        String label = FieldLabels.of(field);
        if (type == null) {
            return label + " không đúng định dạng";
        }
        if (Integer.class.equals(type) || int.class.equals(type)
                || Long.class.equals(type) || long.class.equals(type)
                || Short.class.equals(type) || short.class.equals(type)
                || BigInteger.class.equals(type)) {
            return label + " bắt buộc phải có dạng số nguyên";
        }
        if (Double.class.equals(type) || double.class.equals(type)
                || Float.class.equals(type) || float.class.equals(type)
                || BigDecimal.class.equals(type)) {
            return label + " bắt buộc phải có dạng số";
        }
        if (LocalDate.class.equals(type)) {
            return label + " bắt buộc phải có định dạng yyyy-MM-dd";
        }
        if (Boolean.class.equals(type) || boolean.class.equals(type)) {
            return label + " bắt buộc phải là true hoặc false";
        }
        if (MultipartFile.class.isAssignableFrom(type)) {
            return label + " bắt buộc phải là file ảnh được tải lên";
        }
        return label + " không đúng định dạng";
    }

    private ResponseEntity<ApiResponse<Object>> build(Object errors, String message, HttpStatus status) {
        return ResponseEntity.status(status).body(ApiResponse.error(errors, message, status));
    }
}
