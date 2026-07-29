package com.YOadYo.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class APIResponse<T>{
    private int statusCode;
    private boolean success;
    private String message;
    private T data;
    private Instant timestamp;
}
