package com.YOadYo.user.service;

import com.YOadYo.user.dto.request.AuthRequest;
import com.YOadYo.user.dto.request.RegisterRequest;
import com.YOadYo.user.dto.response.AuthData;
import com.YOadYo.user.dto.response.RegisterData;
import com.YOadYo.user.entity.RefreshToken;
import com.YOadYo.user.entity.User;
import com.YOadYo.user.exception.AuthenticationException;
import com.YOadYo.user.repository.RefreshTokenRepository;
import com.YOadYo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private final AuthenticationManager authenticationManager;

    @Autowired
    private final JwtService jwtService;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiraion;
    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @Transactional
    public RegisterData register(RegisterRequest request) {
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new AuthenticationException("User Already Exists");
        }
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .build();
        User savedUser = userRepository.save(user);
        return RegisterData.builder()
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .build();
    }

    @Transactional
    public AuthData login(AuthRequest request){
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
        Authentication authentication = authenticationManager.authenticate(token);
        User user = (User) authentication.getPrincipal();

        return authData(user);
    }
    public AuthData refreshToken(String authHeader){
        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            throw new AuthenticationException("Invalid authorization header format. Bearer token required");
        }

        String token = authHeader.substring(7);

        if(token.trim().isEmpty()){
            throw new AuthenticationException("Resfresh token cannot be empty");
        }

        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(() -> new AuthenticationException("Not Found"));

        if(refreshToken.isRevoked()){
            throw new AuthenticationException("Token has been revoked");
        }
        if (refreshToken.isExpired()){
            throw new AuthenticationException("Token has expired");
        }
        User user = refreshToken.getUser();
        refreshTokenRepository.delete(refreshToken);
        return authData(user);
    }
    private AuthData authData(User user){
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpiration/1000))
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        return AuthData.builder()
                .refreshToken(refreshToken)
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(accessTokenExpiraion)
                .build();
    }
}
