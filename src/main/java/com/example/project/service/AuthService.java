package com.example.project.service;

import com.example.project.model.dto.request.ChangePasswordRequest;
import com.example.project.model.dto.request.LogoutRequest;
import com.example.project.model.dto.request.UserLogin;
import com.example.project.model.dto.request.UserRegister;
import com.example.project.model.dto.response.JwtResponse;
import com.example.project.model.entity.BlackListToken;
import com.example.project.model.entity.RefreshToken;
import com.example.project.model.entity.Role;
import com.example.project.model.entity.User;
import com.example.project.repository.BlackListTokenRepository;
import com.example.project.repository.RefreshTokenRepository;
import com.example.project.repository.UserRepository;
import com.example.project.security.jwt.JwtService;
import com.example.project.security.principal.CustomerUserDetails;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final HttpServletRequest httpServletRequest;
    private final BlackListTokenRepository blackListTokenRepository;

    // Đăng kí (user tự đăng ký)
    public User register(UserRegister userRegister) {
        if (userRepository.existsByEmailAndIdNot(userRegister.getEmail(), null)) {
            throw new RuntimeException("Email đã tồn tại");
        }
        if (userRepository.existsByPhoneAndIdNot(userRegister.getPhone(), null)) {
            throw new RuntimeException("Số điện thoại đã tồn tại");
        }
        User user = User.builder()
                .fullName(userRegister.getFullName())
                .email(userRegister.getEmail())
                .password(passwordEncoder.encode(userRegister.getPassword()))
                .phone(userRegister.getPhone())
                .roles(Set.of(Role.builder().id(1L).build()))
                .enabled(true)
                .build();
        return userRepository.save(user);
    }

    // Đăng nhập
    public JwtResponse login(UserLogin userLogin) {
        // Xác thực thông tin đăng nhập
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                userLogin.getEmail(),
                userLogin.getPassword()
        );
        Authentication authentication = authenticationManager.authenticate(authenticationToken);
        CustomerUserDetails customerUserDetails = (CustomerUserDetails) authentication.getPrincipal();

        // Tạo access token và refresh token khi đăng nhập thành công
        String accessToken = jwtService.generateToken(customerUserDetails.getUsername());
        RefreshToken refreshToken = refreshTokenService.generateToken(customerUserDetails.getUser());

        // Trả về
        return JwtResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Transactional
    public void logout(LogoutRequest request) {
        RefreshToken refreshToken = refreshTokenService.findByToken(request.getToken());
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        String accessToken = httpServletRequest.getHeader("Authorization").substring(7);
        blackListTokenRepository.save(BlackListToken.builder().token(accessToken).build());
    }

    public User changePassword(ChangePasswordRequest request) {
        CustomerUserDetails customerUserDetails = (CustomerUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = customerUserDetails.getUser();
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Mật khẩu cũ không chính xác");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Xác nhận mật khẩu không khớp");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        return userRepository.save(user);
    }
}
