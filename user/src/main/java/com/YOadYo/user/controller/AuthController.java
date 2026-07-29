package com.YOadYo.user.controller;

import com.YOadYo.user.dto.request.AuthRequest;
import com.YOadYo.user.dto.request.RegisterRequest;
import com.YOadYo.user.dto.response.APIResponse;
import com.YOadYo.user.dto.response.AuthData;
import com.YOadYo.user.dto.response.RegisterData;
import com.YOadYo.user.service.AuthService;
import com.YOadYo.user.service.UserService;
import com.YOadYo.user.util.helper.APIResponseUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
@Tag(name="Athentication", description = "Authentication management APIs")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<APIResponse<RegisterData>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return APIResponseUtil.success(authService.register(registerRequest),"Register Response");
    }

    @PostMapping("/login")
    public ResponseEntity<APIResponse<AuthData>> login(@Valid @RequestBody AuthRequest authRequest) {
        return APIResponseUtil.success( authService.login(authRequest),"Login Response");
    }

    @PostMapping("/refresh")
    public ResponseEntity<APIResponse<AuthData>> refreshToken(@Valid @RequestHeader("Authorization") String authHeader){
        return APIResponseUtil.success(authService.refreshToken(authHeader),"Refresh Response");
    }

    @PostMapping("/logout")
    public ResponseEntity<APIResponse<String>> logout(@Valid @RequestHeader("Authorization") String authHeader){
        return APIResponseUtil.success(userService.logout(authHeader),"Logout Response");
    }
}
