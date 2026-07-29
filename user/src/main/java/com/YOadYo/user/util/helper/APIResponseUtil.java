package com.YOadYo.user.util.helper;

import com.YOadYo.user.dto.response.APIResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;

public class APIResponseUtil {
    public static <T> ResponseEntity<APIResponse<T>> success(T data, String message){
        return ResponseEntity.status(HttpStatus.OK).body(
                        APIResponse.<T>builder()
                        .statusCode(HttpStatus.OK.value())
                        .success(true)
                        .message(message)
                        .data(data)
                        .timestamp(Instant.now())
                        .build()
        );
    }
    public static <T> ResponseEntity<APIResponse<T>> success(T data, String message, HttpStatus status){
        return ResponseEntity.status(HttpStatus.OK).body(
                APIResponse.<T>builder()
                        .statusCode(status.value())
                        .success(true)
                        .message(message)
                        .data(data)
                        .timestamp(Instant.now())
                        .build()
        );
    }
    public static <T> ResponseEntity<APIResponse<T>> failure(String message){
        return ResponseEntity.status(HttpStatus.OK).body(
                APIResponse.<T>builder()
                        .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .success(false)
                        .message(message)
                        .data(null)
                        .timestamp(Instant.now())
                        .build()
        );
    }
    public static <T> ResponseEntity<APIResponse<T>> failure(String message, HttpStatus status){
        return ResponseEntity.status(HttpStatus.OK).body(
                APIResponse.<T>builder()
                        .statusCode(status.value())
                        .success(false)
                        .message(message)
                        .data(null)
                        .timestamp(Instant.now())
                        .build()
        );
    }
    public static <T> ResponseEntity<APIResponse<T>> failure(String message, HttpStatus status, T data){
        return ResponseEntity.status(HttpStatus.OK).body(
                APIResponse.<T>builder()
                        .statusCode(status.value())
                        .success(false)
                        .message(message)
                        .data(null)
                        .timestamp(Instant.now())
                        .build()
        );
    }
}
