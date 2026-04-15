package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import com.epam.rd.autocode.spring.project.dto.filter.UserFilter;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.service.impl.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;
    private final FileStorageService fileStorageService;

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @PreAuthorize("hasAuthority('user:read')")
    @GetMapping
    public String getAllUsers(Model model,
                              @ModelAttribute UserFilter filter,
                              @PageableDefault(size = 10) Pageable pageable) {
        log.info("Get all users with filter");
        Page<UserDTO> userPage = userService.getFilteredUsers(filter, pageable);
        model.addAttribute("userPage", userPage);
        model.addAttribute("filter", filter);
        model.addAttribute("roles", Role.values());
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

    @PreAuthorize("hasAuthority('user:delete') or hasAuthority('user:update')")
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable UUID id, Authentication authentication) {
        log.info("Start delete user");
        boolean canDeleteAll = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("user:delete"));

        if (!canDeleteAll) {
            // EMPLOYEE can only deactivate CLIENT users
            UserDTO targetUser = userService.getById(id);
            if (targetUser.getRole() != Role.CLIENT) {
                log.warn("EMPLOYEE attempted to delete non-CLIENT user");
                return "redirect:/users?deleteError=true";
            }
        }
        userService.deleteById(id);
        log.info("Completed delete");
        return "redirect:/users";
    }

    @PreAuthorize("hasAuthority('user:update') or #id == authentication.principal.id")
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable UUID id, Model model, Authentication authentication) {
        UserDTO userDTO = userService.getById(id);

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("user:write"));

        if (!isAdmin) {
            boolean isSelf = (authentication.getPrincipal() instanceof User u) && u.getId().equals(id);
            if (!isSelf && userDTO.getRole() != Role.CLIENT) {
                log.warn("EMPLOYEE attempted to edit non-CLIENT user {}", id);
                return "redirect:/users?error=forbidden";
            }
        }

        model.addAttribute("user", userDTO);
        model.addAttribute("isAdmin", isAdmin);
        return "users/edit";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('user:update') or #id == authentication.principal.id")
    public String updateUser(@PathVariable UUID id,
                             @Valid @ModelAttribute("user") UserDTO userDTO,
                             BindingResult bindingResult,
                             @RequestParam(value = "photo", required = false) MultipartFile photo,
                             Authentication authentication,
                             Model model) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("user:write"));

        if (bindingResult.hasErrors()) {
            model.addAttribute("isAdmin", isAdmin);
            return "users/edit";
        }

        if (!isAdmin) {
            boolean isSelf = (authentication.getPrincipal() instanceof User u) && u.getId().equals(id);
            if (!isSelf && userDTO.getRole() != Role.CLIENT) {
                log.warn("EMPLOYEE attempted to update non-CLIENT user {}", id);
                return "redirect:/users?error=forbidden";
            }
        }

        if (photo != null && !photo.isEmpty()) {
            try {
                String photoUrl = fileStorageService.storeFile(photo, "user");
                userDTO.setPhotoUrl(photoUrl);
            } catch (IOException e) {
                log.error("Failed to store user photo", e);
            }
        }

        log.info("Start update user");
        userService.updateById(id, userDTO);
        log.info("Complete update");

        boolean isSelf = (authentication.getPrincipal() instanceof User u) && u.getId().equals(id);
        return isSelf ? "redirect:/users/me" : "redirect:/users";
    }

    @PreAuthorize("hasAuthority('user:write') or hasAuthority('user:update')")
    @GetMapping("/add")
    public String showAddForm(Model model, Authentication authentication) {
        model.addAttribute("user", new UserDTO());
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("user:write"));
        model.addAttribute("isAdmin", isAdmin);
        return "users/add";
    }

    @PreAuthorize("hasAuthority('user:write') or hasAuthority('user:update')")
    @PostMapping("/add")
    public String addUser(@Valid @ModelAttribute("user") UserDTO userDTO,
                          BindingResult bindingResult,
                          Authentication authentication,
                          Model model) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("user:write"));
        model.addAttribute("isAdmin", isAdmin);

        // EMPLOYEE can only create CLIENT users
        if (!isAdmin) {
            userDTO.setRole(Role.CLIENT);
        }

        log.info("Add new user");
        if (bindingResult.hasErrors()) {
            log.warn("Validation errors on add user");
            return "users/add";
        }
        try {
            userService.addUser(userDTO);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "users/add";
        }
        log.info("Added new user");
        return "redirect:/users";
    }

}
