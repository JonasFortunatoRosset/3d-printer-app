package br.com.bkd.apiprinterapp.service;

import br.com.bkd.apiprinterapp.dto.user.request.CreateUserRequest;
import br.com.bkd.apiprinterapp.dto.user.request.UserRequest;
import br.com.bkd.apiprinterapp.dto.user.response.CreatedUserResponse;
import br.com.bkd.apiprinterapp.dto.user.response.UserResponse;
import br.com.bkd.apiprinterapp.enums.UserRole;
import br.com.bkd.apiprinterapp.enums.UserStatus;
import br.com.bkd.apiprinterapp.exception.ResourceNotFoundException;
import br.com.bkd.apiprinterapp.exception.RoleNotFoundException;
import br.com.bkd.apiprinterapp.mapper.UserMapper;
import br.com.bkd.apiprinterapp.model.Role;
import br.com.bkd.apiprinterapp.model.User;
import br.com.bkd.apiprinterapp.repository.RoleRepository;
import br.com.bkd.apiprinterapp.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.Consumer;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CreatedUserResponse createUser(CreateUserRequest dto) {
        User user = dto.toUser();
        UserRole requestedRole = (dto.role() != null) ? dto.role() : UserRole.CLIENT;
        Role role = roleRepository.findByName(requestedRole)
                .orElseThrow(() -> new RoleNotFoundException("Papel não encontrado."));
        if (role.getName() == UserRole.CLIENT) {
            user.setStatus(UserStatus.APPROVED);
        } else {
            // If Employee or administrator -> Needs a validation from an administrator
            user.setStatus(UserStatus.PENDING);
        }
        user.setRole(role);
        user.setPasswordHash(passwordEncoder.encode(dto.password()));
        user.setCreatedAt(LocalDateTime.now());
        User persistedUser = userRepository.save(user);

        return userMapper.toCreateResponseDto(persistedUser);

    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponseDto);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id, String authenticatedEmail, boolean admin) {
        User user = findById(id);
        checkAccess(user, authenticatedEmail, admin);
        return userMapper.toResponseDto(user);
    }

    @Transactional
    public UserResponse updateUser(UUID id, UserRequest dto, String authenticatedEmail, boolean admin) {
        User user = findById(id);
        checkAccess(user, authenticatedEmail, admin);
        updateIfPresent(dto.name(), user::setName);
        updateIfPresent(dto.surname(), user::setSurname);
        updateIfPresent(dto.cpf(), user::setCpf);
        updateIfPresent(dto.email(), user::setEmail);
        updateIfPresent(dto.phone(), user::setPhone);
        if(dto.password() != null && !dto.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(dto.password()));
        }

        return userMapper.toResponseDto(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(UUID id, String authenticatedEmail, boolean admin) {
        User user = findById(id);
        checkAccess(user, authenticatedEmail, admin);
        user.setStatus(UserStatus.DISABLED);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("usuário", id));
    }

    private void checkAccess(User user, String authenticatedEmail, boolean admin) {
        if (!admin && !user.getEmail().equals(authenticatedEmail)) {
            throw new AccessDeniedException("O usuário só pode acessar os próprios dados");
        }
    }

    private void updateIfPresent(String newValue, Consumer<String> setter) {
        if (newValue != null && !newValue.isBlank()) {
            setter.accept(newValue);
        }
    }
}