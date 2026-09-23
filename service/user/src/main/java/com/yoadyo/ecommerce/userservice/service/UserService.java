package com.yoadyo.ecommerce.userservice.service;



import com.yoadyo.ecommerce.userservice.dto.response.UserResponse;
import com.yoadyo.ecommerce.userservice.dto.response.UserPublicResponse;
import com.yoadyo.ecommerce.userservice.entity.RefreshToken;
import com.yoadyo.ecommerce.userservice.entity.User;
import com.yoadyo.ecommerce.userservice.exception.AuthenticationException;
import com.yoadyo.ecommerce.userservice.exception.ResourceNotFoundException;
import com.yoadyo.ecommerce.userservice.util.annotation.Auditable;
import com.yoadyo.ecommerce.userservice.mapper.UserMapper;
import com.yoadyo.ecommerce.userservice.repository.RefreshTokenRepository;
import com.yoadyo.ecommerce.userservice.repository.UserRepository;
import com.yoadyo.ecommerce.userservice.util.constant.ExceptionMessageConstant;
import com.yoadyo.ecommerce.userservice.util.constant.AppConstant;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import static com.yoadyo.ecommerce.userservice.util.constant.AppConstant.USER;
import static com.yoadyo.ecommerce.userservice.util.constant.ExceptionMessageConstant.*;



@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                    String.format(ExceptionMessageConstant.ENTITY_NOT_FOUND_BY_FIELD,
                        AppConstant.USER, "email", username)));
    }

    public UserResponse getMe() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userMapper.toUserResponse(user);
    }

    @Transactional
    @Auditable(eventType = "ACCESS", entityName = USER, action = "LOGOUT_USER")
    public String logout(String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AuthenticationException(INVALID_REFRESH_TOKEN);
        }

        String refreshToken = authHeader.substring(7);
        RefreshToken tokenEntity = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new AuthenticationException(INVALID_REFRESH_TOKEN));

        if (tokenEntity.isRevoked()) {
            throw new AuthenticationException(REFRESH_TOKEN_ALREADY_REVOKED);
        }

        if (tokenEntity.isExpired()) {
            throw new AuthenticationException(REFRESH_TOKEN_EXPIRED);
        }


//        if (!tokenEntity.getUser().getUsername().equals(SecurityContextHolder.getContext().getAuthentication().getName())) {
//            throw new RuntimeException(REFRESH_TOKEN_OWNERSHIP_MISMATCH);
//        }

        tokenEntity.setRevoked(true);
        refreshTokenRepository.save(tokenEntity);

        return "Logout successful";
    }

    public UserPublicResponse getUserPublicById(Long userId) {

        return userRepository.findById(userId)
                .map(userMapper::toUserPublicResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ExceptionMessageConstant.ENTITY_NOT_FOUND_BY_ID, AppConstant.USER, userId)
                ));

    }

}