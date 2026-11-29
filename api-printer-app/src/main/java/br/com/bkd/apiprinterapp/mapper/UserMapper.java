package br.com.bkd.apiprinterapp.mapper;

import br.com.bkd.apiprinterapp.dto.user.response.CreatedUserResponse;
import br.com.bkd.apiprinterapp.dto.user.response.UserResponse;
import br.com.bkd.apiprinterapp.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public CreatedUserResponse toCreateResponseDto(User user) {
        return new CreatedUserResponse(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getCpf(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().getName(),
                user.getCreatedAt()
        );
    }

    public UserResponse toResponseDto(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getCpf(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().getName(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getDeletedAt()
        );
    }
}
