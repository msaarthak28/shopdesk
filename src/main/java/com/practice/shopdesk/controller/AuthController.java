package com.practice.shopdesk.controller;

import com.practice.shopdesk.dto.LoginRequestDto;
import com.practice.shopdesk.dto.LoginResponseDto;
import com.practice.shopdesk.dto.UserRequestDto;
import com.practice.shopdesk.dto.UserResponseDto;
import com.practice.shopdesk.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRequestDto request){

        UserResponseDto response = authService.createUser(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request){
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getUser(Authentication authentication){
        return ResponseEntity.ok(authService.getCurrentUser(authentication.getName()));
    }


}
