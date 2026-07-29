package com.YOadYo.user.controller;

import com.YOadYo.user.dto.response.APIResponse;
import com.YOadYo.user.dto.response.ProfileData;
import com.YOadYo.user.entity.User;
import com.YOadYo.user.service.UserService;
import com.YOadYo.user.util.helper.APIResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
        public ResponseEntity<APIResponse<ProfileData>> getCurrentUser(){
        return APIResponseUtil.success(userService.getMe(),"me the user");
    }

    @GetMapping("/public/{userId}")
    public ResponseEntity<APIResponse<ProfileData>> getUserById(@PathVariable Long userId){
        return APIResponseUtil.success(userService.getUserById(userId),"User of Id "+userId);
    }
}
