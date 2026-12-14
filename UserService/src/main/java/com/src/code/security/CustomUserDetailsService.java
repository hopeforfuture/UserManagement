package com.src.code.security;

import java.util.List;
import java.util.Locale;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.src.code.dao.UserRepository;
import com.src.code.model.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        ).orElseThrow(() ->
                new UsernameNotFoundException("Invalid email or password")
        );

        String authority;

        if (Integer.valueOf(1).equals(user.getRole())) {
            authority = "ROLE_ADMIN";
        } else if (Integer.valueOf(2).equals(user.getRole())) {
            authority = "ROLE_USER";
        } else {
            throw new UsernameNotFoundException("Invalid account role");
        }

        return new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(authority)),
                Integer.valueOf(1).equals(user.getIsActive())
        );
    }
}