package br.com.bkd.apiprinterapp.model;

import br.com.bkd.apiprinterapp.enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "roles")
public class Role {
    @Id
    @Column(insertable = false, updatable = false)
    private UUID id;
    @Enumerated(EnumType.STRING) // Save the enum name into text
    private UserRole name;
}
