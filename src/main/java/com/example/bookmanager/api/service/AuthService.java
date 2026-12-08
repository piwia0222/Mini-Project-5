package com.example.bookmanager.api.service;

import com.example.bookmanager.api.domain.User;
import com.example.bookmanager.api.dto.AuthDtos.*;
import com.example.bookmanager.api.exception.EmailAlreadyRegisteredException;
import com.example.bookmanager.api.exception.EmailOrPasswordInvalidException;
import com.example.bookmanager.api.exception.LoginRequiredException;
import com.example.bookmanager.api.repository.UserRepository;
import com.example.bookmanager.api.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Transactional
    public UserResponse save(String email, String password, String nickname) {
        if (userRepository.findByEmail(email).isPresent())
            throw new EmailAlreadyRegisteredException();

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);

        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .orElseThrow(EmailOrPasswordInvalidException::new);

        return new TokenResponse(
                jwtProvider.create(user.getEmail(), user.getRole()),
                "Bearer",
                user.getNickname()
        );
    }

    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(this::toResponse)
                .orElseThrow(LoginRequiredException::new);
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getNickname(), u.getRole());
    }
}
