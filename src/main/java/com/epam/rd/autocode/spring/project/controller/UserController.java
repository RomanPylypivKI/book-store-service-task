package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import com.epam.rd.autocode.spring.project.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PreAuthorize("hasAuthority('user:read')")
    @GetMapping
    public String getAllUsers(Model model,
                              @PageableDefault(size = 10) Pageable pageable) {
        log.info("Get all users");
        Page<UserDTO> userPage = userService.getAllUsers(pageable);
        model.addAttribute("userPage", userPage);
        return "users/users";
    }

    @GetMapping("/me")
    public String getCurrentUser(Authentication authentication, Model model) {
        log.info("Profile");
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/auth/login";
        }
        String email = authentication.getName();
        UserDTO userDTO = userService.getByEmail(email);

        model.addAttribute("user", userDTO);
        return "users/profile";
    }

    @PreAuthorize("hasAuthority('user:delete')")
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable UUID id) {
        log.info("Start delete user");
        userService.deleteById(id);
        log.info("Completed delete");
        return "redirect:/users";
    }

    @PreAuthorize("hasAuthority('user:update') or #id == authentication.principal.id")
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable UUID id, Model model) {
        UserDTO userDTO = userService.getById(id);
        model.addAttribute("user", userDTO);
        return "users/edit";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('user:update') or #id == authentication.principal.id")
    public String updateUser(@PathVariable UUID id, @ModelAttribute("user") UserDTO userDTO) {
        log.info("Start update user");
        userService.updateById(id, userDTO);
        log.info("Complete update");
        return "redirect:/users/me";
    }

    @PreAuthorize("hasAuthority('user:write')")
    @GetMapping("/add")
    public String showAddForm(Model model){
        model.addAttribute("user", new UserDTO());
        return "users/add";
    }

    @PreAuthorize("hasAuthority('user:write')")
    @PostMapping("/add")
    public String addUser(@Valid @ModelAttribute("user") UserDTO userDTO,
                          BindingResult bindingResult,
                          Model model){
        log.info("Add new user");
        if (bindingResult.hasErrors()){
            log.warn("Error");
            return "users/add";
        }
        try{
            userService.addUser(userDTO);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "users/add";
        }
        log.info("Added new user");
        return "redirect:/users";
    }

}
