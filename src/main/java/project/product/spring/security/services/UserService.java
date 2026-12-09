package project.product.spring.security.services;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import project.product.spring.security.dto.request.UserRequest;
import project.product.spring.security.dto.response.UserResponse;
import project.product.spring.security.entity.User;
import project.product.spring.security.entity.UserRole;
import project.product.spring.security.mapper.UserMapper;
import project.product.spring.security.repository.UserRepository;
import project.product.spring.security.exception.ResourceNotFound;
import project.product.spring.security.exception.LoginAlreadyExistsException;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details for login '{}'", username);
        return userRepository.findByLogin(username).orElseThrow(() -> {
            log.warn("No user found for login '{}'", username);
            return new ResourceNotFound(username);
        });
    }

    @Transactional
    public UserResponse createUser(UserRequest userRequestDTO) {
        User user = mapper.toEntity(userRequestDTO);
        verifyLogin(user.getLogin());
        log.info("Creating new user with login '{}'", user.getLogin());
        user.setPassword(passwordEncoder.encode(userRequestDTO.password()));
        user.setRole(UserRole.USER);
        User saved = userRepository.save(user);
        log.info("User '{}' created successfully", saved.getLogin());
        return mapper.toResponse(saved);
    }

    public Page<UserResponse> findAll(Pageable pageable) {
        log.debug("Fetching users - page {} size {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<User> page = userRepository.findAll(pageable);
        Page<UserResponse> responses = page.map(mapper::toResponse);
        log.debug("Found {} users in total", page.getTotalElements());
        return responses;
    }

    @Transactional
    public UserResponse findById(Long id) {
        log.debug("Fetching user with id {}", id);
        userRepository.findById(id).orElseThrow(() -> new ResourceNotFound(id));
        log.warn("User with id {} not found", id);
        return mapper.toResponse(userRepository.findById(id));
}

public void deleteUser(Long id) {
    userRepository.findById(id).orElseThrow(() -> {
        log.warn("Attempted to delete non-existent user with id {}", id);
        return new ResourceNotFound(id);
    });

    userRepository.deleteById(id);
    log.info("User with id {} deleted successfully", id);
}

public UserResponse update(Long userId, UserRequest userRequestDTO) {
    try {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFound(userId));
        updateUser(user, userRequestDTO);
        User saved = userRepository.save(user);
        log.info("User with id {} updated successfully", userId);
        return new UserResponse(saved);
    } catch (EntityNotFoundException exception) {
        log.warn("Attempted to update non-existent user with id {}", userId);
        throw new ResourceNotFound(userId);
    }

}

private void updateUser(User user, UserRequest userRequestDTO) {
    user.setLogin(userRequestDTO.login());
    user.setPassword(passwordEncoder.encode(userRequestDTO.password()));
}

private String verifyLogin(String login) {
    if (userRepository.existsByLogin(login)) {
        log.warn("Attempt to register with an already existing login '{}'", login);
        throw new LoginAlreadyExistsException("Try other email, this email already exists");
    }
    return login;
}
}