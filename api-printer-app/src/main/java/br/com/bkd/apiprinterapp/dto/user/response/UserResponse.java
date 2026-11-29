package br.com.bkd.apiprinterapp.dto.user.response;

import br.com.bkd.apiprinterapp.enums.UserRole;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String name,
    String surname,
    String cpf,
    String email,
    String phone,
    UserRole role,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    LocalDateTime deletedAt
) { }