package com.practice.shopdesk.service;

import com.practice.shopdesk.dto.LoginRequestDto;
import com.practice.shopdesk.dto.LoginResponseDto;
import com.practice.shopdesk.dto.UserRequestDto;
import com.practice.shopdesk.dto.UserResponseDto;
import com.practice.shopdesk.entity.User;
import com.practice.shopdesk.enums.Role;
import com.practice.shopdesk.exception.EmailAlreadyExistsException;
import com.practice.shopdesk.exception.InvalidCredentialsException;
import com.practice.shopdesk.repository.UserRepository;
import com.practice.shopdesk.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UserResponseDto createUser(UserRequestDto request){

        if(userRepository.existsByEmail(request.email().trim().toLowerCase())){
            throw new EmailAlreadyExistsException("Email Already Exists");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email().trim().toLowerCase());
        user.setRole(Role.User);
        user.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        return new UserResponseDto(savedUser.getId(), savedUser.getName(), savedUser.getEmail(), savedUser.getRole());
    }

    public LoginResponseDto login(LoginRequestDto request){

        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid Email or Password"));

        if(!passwordEncoder.matches(request.password(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid Email or Password");
        }

        return new LoginResponseDto(jwtService.generateToken(user.getEmail()));

    }

    public UserResponseDto getCurrentUser(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        return new UserResponseDto(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
