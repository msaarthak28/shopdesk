package com.practice.shopdesk.dto;

import com.practice.shopdesk.enums.Role;

public record UserResponseDto(Long id, String name, String email, Role role) {
}
