package com.example.taskflow_backend.security;

import java.util.Collections;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.taskflow_backend.entity.User;
import com.example.taskflow_backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service // spring creates a Bean so the SecurityConfig and Filter can inject
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    public final UserRepository userRepository;

    @Override // spring-security uses below method while login and token validation
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // finding user from db via his Email
        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new UsernameNotFoundException("User not found with the email: " + email));

        // converting this custom user entity into built-in UserDetails object of
        // Spring-Security
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole())) // assigning the role

        );
    }
}
