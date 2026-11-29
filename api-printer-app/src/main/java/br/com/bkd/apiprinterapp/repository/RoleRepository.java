package br.com.bkd.apiprinterapp.repository;

import br.com.bkd.apiprinterapp.enums.UserRole;
import br.com.bkd.apiprinterapp.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByName(UserRole name);
}