package br.com.bkd.apiprinterapp.model;

import br.com.bkd.apiprinterapp.enums.UserRole;
import br.com.bkd.apiprinterapp.enums.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.AccessLevel;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(updatable = false)
    @Setter(AccessLevel.NONE) // Can't be modified.
    private UUID id;
    private String name;
    private String surname;
    private String cpf;
    private String email;
    @Column(name = "password_hash")
    private String passwordHash;
    private String phone;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role", nullable = false)
    private Role role;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public User(){

    }

    public User(String name, String surname, String cpf, String email, String phone) {
        this.name = name;
        this.surname = surname;
        this.cpf = cpf;
        this.email = email;
        this.phone = phone;
    }
}