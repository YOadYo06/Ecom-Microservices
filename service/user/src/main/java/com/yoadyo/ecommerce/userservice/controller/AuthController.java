package com.yoadyo.ecommerce.userservice.controller;

import com.yoadyo.ecommerce.userservice.dto.request.AuthRequest;
import com.yoadyo.ecommerce.userservice.dto.request.RegisterRequest;
import com.yoadyo.ecommerce.userservice.dto.response.ApiResponse;
import com.yoadyo.ecommerce.userservice.dto.response.AuthResponse;
import com.yoadyo.ecommerce.userservice.dto.response.LogoutResponse;
import com.yoadyo.ecommerce.userservice.dto.response.RegisterResponse;
import com.yoadyo.ecommerce.userservice.service.AuthService;
import com.yoadyo.ecommerce.userservice.service.UserService;
import com.yoadyo.ecommerce.userservice.util.helper.ApiResponseUtil;
import com.yoadyo.ecommerce.userservice.util.constant.ApiResponseConstant;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication management APIs")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponseUtil.success(authService.register(request), ApiResponseConstant.USER_REGISTERED_SUCCESSFULLY, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        return ApiResponseUtil.success(authService.login(request), ApiResponseConstant.LOGIN_SUCCESSFUL);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestHeader("Authorization") String authHeader) {
        return ApiResponseUtil.success(authService.refreshToken(authHeader), ApiResponseConstant.TOKEN_REFRESHED_SUCCESSFULLY);
    }

    @PostMapping("/logout")
    //@PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<LogoutResponse>> logout(@RequestHeader(value = "Authorization", required = false)String authHeader) {
        return ApiResponseUtil.success(null, userService.logout(authHeader));
    }
}