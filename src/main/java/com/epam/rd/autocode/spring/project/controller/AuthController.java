package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.auth.JwtResponseDTO;
import com.epam.rd.autocode.spring.project.dto.auth.LoginDTO;
import com.epam.rd.autocode.spring.project.dto.auth.RefreshTokenRequestDTO;
import com.epam.rd.autocode.spring.project.dto.auth.SignUpDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.RefreshToken;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.security.JwtService;
import com.epam.rd.autocode.spring.project.service.security.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> login(@Valid @RequestBody LoginDTO request, HttpServletResponse response){
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        User user = (User) userDetailsService.loadUserByUsername(request.getEmail());
        return getJwtResponseDTOResponseEntity(response, user);
    }

    private ResponseEntity<JwtResponseDTO> getJwtResponseDTOResponseEntity(HttpServletResponse response, User user) {
        String jwtToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
        response.addHeader("Authorization", "Bearer " + jwtToken);
        response.addCookie(new Cookie("refresh_jwt", refreshToken.getToken()));
        return ResponseEntity.ok(new JwtResponseDTO(jwtToken, refreshToken.getToken()));
    }

    @PostMapping("/signup")
    public ResponseEntity<JwtResponseDTO> register(@Valid @RequestBody SignUpDTO request, HttpServletResponse response){
        if(userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new AlreadyExistException("The email address is already taken.");
        }
        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setName(request.getName());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setPhone(request.getPhone());
        newUser.setBirthDate(request.getBirthDate());
        newUser.setRole(Role.CLIENT);
        userRepository.save(newUser);
        return getJwtResponseDTOResponseEntity(response, newUser);
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponseDTO> refreshToken(
            @CookieValue(name = "refresh_jwt", required = false) String refreshToken,
            HttpServletResponse response){
        if (refreshToken == null){
            throw new RuntimeException("Refresh token is missing in cookies!");
        }
        return refreshTokenService.findByToken(refreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(tokenEntity -> {
                    User user = tokenEntity.getUser();
                    refreshTokenService.deleteByToken(refreshToken);
                    return getJwtResponseDTOResponseEntity(response, user);
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }

    @DeleteMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response, @CookieValue("refresh_jwt") String refreshToken) {
        refreshTokenService.deleteByToken(refreshToken);
        log.info("User successfully logged out. Refresh token invalidated.");
        response.setHeader("Authorization", "");
        Cookie cookie = new Cookie("refresh_jwt", null);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
        return ResponseEntity.ok().build();
    }
}
