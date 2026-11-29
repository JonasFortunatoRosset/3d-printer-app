package br.com.bkd.apiprinterapp.dto.user.request;

import br.com.bkd.apiprinterapp.annotation.UniqueEmail;
import br.com.bkd.apiprinterapp.enums.UserRole;
import br.com.bkd.apiprinterapp.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public record UserRequest(
    String name,
    String surname,
    @CPF(message = "O cpf é inválido")
    String cpf,
    @Email(message = "Formato de e-mail inválido")
    @UniqueEmail
    String email,
    @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
    String password,
    @Pattern(regexp = "^\\d{10,11}$", message = "O celular deve conter DDD + número (10 ou 11 dígitos)")
    String phone,
    UserRole role
) {
    public User toUser() {
        return new User(
                name,
                surname,
                cpf,
                email,
                phone
        );
    }
}