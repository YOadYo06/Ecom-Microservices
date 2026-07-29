package com.YOadYo.user.service;

import com.YOadYo.user.dto.response.AuthData;
import com.YOadYo.user.dto.response.ProfileData;
import com.YOadYo.user.entity.RefreshToken;
import com.YOadYo.user.entity.User;
import com.YOadYo.user.exception.AuthenticationException;
import com.YOadYo.user.repository.RefreshTokenRepository;
import com.YOadYo.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private final JwtService jwtService;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiraion;
    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @Override
    public User loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with this eamil : "+email));
    }
    public ProfileData getMe(){
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ProfileData.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }

    @Transactional
    public String logout(String authHeader){
        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            throw new AuthenticationException("Invalid refresh Token");
        }
        String token = authHeader.substring(7);
        if (token.isBlank()){
            throw new AuthenticationException("Token must not be blank");
        }
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(
                ()-> new AuthenticationException("Refresh Token no Found"));

        if(refreshToken.isRevoked()){
            throw new AuthenticationException("Token is already revoked");
        }
        if(refreshToken.isExpired()){
            throw new AuthenticationException("Token is already expired");
        }
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        return "LogOut successful";
    }
    public ProfileData getUserById(Long UserId){
        User user = userRepository.findById(UserId).orElseThrow(() -> new UsernameNotFoundException("User not found with this Id : " + UserId));
        return ProfileData.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }

}
