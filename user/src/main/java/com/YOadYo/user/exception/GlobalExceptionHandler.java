package com.YOadYo.user.exception;

import com.YOadYo.user.dto.response.APIResponse;
import com.YOadYo.user.dto.response.RegisterData;
import com.YOadYo.user.util.helper.APIResponseUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;



@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<APIResponse<Object>> handleAuthenticationException(AuthenticationException e){
        log.debug("Authentication error: {}", e.getMessage() );
        return APIResponseUtil.failure(e.getMessage());
    }

}
