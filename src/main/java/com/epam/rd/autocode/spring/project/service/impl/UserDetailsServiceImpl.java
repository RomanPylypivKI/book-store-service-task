package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {

        Optional<com.epam.rd.autocode.spring.project.model.User> userOptional = userRepository.findByEmail(email);
        if(userOptional.isPresent()){
            com.epam.rd.autocode.spring.project.model.User  user = userOptional.get();
            return User.withUsername(user.getEmail())
                    .password(user.getPassword())
                    .authorities(user.getRole().getAuthorities())
                    .build();
        }

        throw new UsernameNotFoundException("User " + email + " not found");
    }
}
