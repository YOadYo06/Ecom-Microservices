package com.YOadYo.user.dto.response;


import com.YOadYo.user.enums.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterData {
    private String email;
    private Role role;
    private String firstName;
    private String lastName;
}
