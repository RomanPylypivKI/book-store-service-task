package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.auth.LoginDTO;
import com.epam.rd.autocode.spring.project.dto.auth.SignUpDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @GetMapping("/login")
    public String showLoginForm(Model model){
        model.addAttribute("loginDTO", new LoginDTO());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute("loginDTO") LoginDTO request,
            BindingResult bindingResult,
            HttpServletResponse response,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }
        try {
            log.info("User attempted to login.");
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new NotFoundException("error.user.notfound"));
            setAuthCookies(response, user);
            log.info("User logged in");
            return "redirect:/";
        } catch (Exception e) {
            log.info("User could not log in.");
            model.addAttribute("error", "error.bad.credentials");
            return "auth/login";
        }
    }

    @GetMapping("/signup")
    public String showSignUpForm(Model model){
        model.addAttribute("signUpDTO", new SignUpDTO());
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String register(
            @Valid @ModelAttribute("signUpDTO") SignUpDTO request,
            BindingResult bindingResult,
            HttpServletResponse response,
            Model model){
        log.info("User attempted to sign up.");
        if (bindingResult.hasErrors()){
            log.info("User could not register.");
            return "auth/signup";
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()){
            model.addAttribute("error", "error.email.taken");
            log.info("The user attempted to register with an existing email address.");
            return "auth/signup";
        }
        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setName(request.getName());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setPhone(request.getPhone());
        newUser.setBirthDate(request.getBirthDate());
        newUser.setRole(Role.CLIENT);
        newUser.setBalance(BigDecimal.ZERO);
        userRepository.save(newUser);
        setAuthCookies(response, newUser);
        log.info("User registered.");
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response, @CookieValue(value = "refresh_jwt", required = false) String refreshToken) {
        if(refreshToken != null) {
            refreshTokenService.deleteByToken(refreshToken);
            log.info("User successfully logged out. Refresh token invalidated.");
        }

        Cookie jwtCookie = new Cookie("jwt_token", null);
        jwtCookie.setMaxAge(0);
        jwtCookie.setPath("/");
        response.addCookie(jwtCookie);

        Cookie refreshCookie = new Cookie("refresh_jwt", null);
        refreshCookie.setMaxAge(0);
        refreshCookie.setPath("/");
        response.addCookie(refreshCookie);
        return "redirect:/auth/login?logout";
    }

    private void setAuthCookies(HttpServletResponse response, User user){
        String jwtToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        Cookie jwtCookie = new Cookie("jwt_token", jwtToken);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge((int) jwtService.getJwtExpiration() / 1000);
        response.addCookie(jwtCookie);

        Cookie refreshCookie = new Cookie("refresh_jwt", refreshToken.getToken());
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge((int) refreshTokenService.getRefreshTokenExpiration());
        response.addCookie(refreshCookie);
    }
}
