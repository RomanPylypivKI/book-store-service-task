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
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> login(@Valid @RequestBody LoginDTO request){
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        User user = (User) userDetailsService.loadUserByUsername(request.getEmail());
        String jwtToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
        return ResponseEntity.ok(new JwtResponseDTO(jwtToken, refreshToken.getToken()));
    }

    @PostMapping("/signup")
    public ResponseEntity<JwtResponseDTO> register(@Valid @RequestBody SignUpDTO request){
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
        String jwtToken = jwtService.generateToken(newUser);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(newUser.getId());
        return ResponseEntity.ok(new JwtResponseDTO(jwtToken, refreshToken.getToken()));
    }

    @PostMapping
    public ResponseEntity<JwtResponseDTO> refreshToken(@Valid @RequestBody RefreshTokenRequestDTO request){
        return refreshTokenService.findByToken(request.getRefreshToken())
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String newJwtToken = jwtService.generateToken(user);
                    return ResponseEntity.ok(new JwtResponseDTO(newJwtToken, request.getRefreshToken()));
                }).orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }

}
