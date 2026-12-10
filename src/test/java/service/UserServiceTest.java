package service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import project.product.spring.security.dto.request.UserRequest;
import project.product.spring.security.dto.response.UserResponse;
import project.product.spring.security.entity.Category;
import project.product.spring.security.entity.User;
import project.product.spring.security.entity.UserRole;
import project.product.spring.security.exception.ResourceNotFound;
import project.product.spring.security.mapper.UserMapper;
import project.product.spring.security.repository.UserRepository;
import project.product.spring.security.services.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)  // inicializa automaticamente objetos que estão anotados com @ Mock e InjectMocks
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRequest userRequest;

    @Mock
    private User entity;

    @Mock
    private User saved;

    @Mock
    private UserResponse userResponse;

    @BeforeEach
// Corre antes de cada teste e  prepara o cenário ou os dados
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userRequest = new UserRequest("chambule@gmail.com", "123456789", UserRole.USER);

        entity = new User();

        saved = new User();
        saved.setId(1L);
        saved.setLogin("chambule@gmail.com");
        saved.setPassword("$2a$10$vBUCs.9YHNJCUYCTC9dmluYmjF9WmvyHB/r2yAXAXpJP1Ms/LAXea");
        saved.setRole(UserRole.USER);

        userResponse = new UserResponse(1L, "chambule@gmail.com", UserRole.USER);
    }

    @Test
    void create_should_createUser_when_DataValid() {

        when(userMapper.toEntity(userRequest)).thenReturn(entity);
        // when(passwordEncoder.encode(userRequest.getPassword())).thenReturn("$2a$10$vBUCs.9YHNJCUYCTC9dmluYmjF9WmvyHB/r2yAXAXpJP1Ms/LAXea");
        when(userRepository.save(entity)).thenReturn(saved);
        when(userMapper.toResponse(saved)).thenReturn(userResponse);

        UserResponse result = userService.createUser(userRequest);

        assertEquals(1L, result.getId());
        assertEquals("chambule@gmail.com", result.getLogin());
        assertEquals(UserRole.USER, result.getRole());

        verify(userRepository, times(1)).save(entity);
    }

    @Test
    void should_FindById_when_UserIdExists() {

        UserResponse response = new UserResponse(1L, "chambule@gmail.com", UserRole.USER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(saved));
        when(userMapper.toResponse(userRepository.findById(1L))).thenReturn(response);

        UserResponse resultado = userService.findById(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("chambule@gmail.com", resultado.getLogin());
        assertEquals(UserRole.USER, resultado.getRole());

        verify(userRepository, times(3)).findById(1L);
    }

    @Test
    void should_findById_when_UserIdNotExists() {

        long userIdNotExists = 2L;

        when(userRepository.findById(userIdNotExists)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFound.class, (() -> userService.findById(userIdNotExists)));

        verify(userRepository, times(1)).findById(userIdNotExists);
    }

    @Test
    void should_deleteUser_when_userIdExists() {

        when(userRepository.findById(1L)).thenReturn(Optional.of(saved));
        assertDoesNotThrow(() -> userService.deleteUser(1L));

        assertEquals(1L, saved.getId());

        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void should_notDeleteUser_when_userIdNotExists() {

        long userIdNotExists = 2L;

        when(userRepository.findById(userIdNotExists)).thenReturn(Optional.of(saved));
        doThrow(new ResourceNotFound(userIdNotExists)).when(userRepository).deleteById(any());

        assertThrows(ResourceNotFound.class, (() -> userService.deleteUser(userIdNotExists)));
        assertNotEquals(2L, saved.getId());

        verify(userRepository, times(1)).deleteById(userIdNotExists);
    }

    @Test
    void should_updateUser_when_userIdExists() {

        User userExisting = new User();
        userExisting.setId(1L);
        userExisting.setLogin("belga@gmail.com");
        userExisting.setPassword("12345678");
        userExisting.setRole(UserRole.USER);

        UserRequest request = new UserRequest("malo@gmail.com", "012345678", UserRole.ADMIN);


        when(userRepository.findById(1L)).thenReturn(Optional.of(userExisting));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse resultado = userService.update(1L, request);

        assertEquals(1L, resultado.getId());
        assertEquals("malo@gmail.com", resultado.getLogin());
        assertEquals(UserRole.USER, resultado.getRole());

        verify(userRepository, times(1)).save(userExisting);
    }

    @Test
    void should_notUpdateUser_when_userIdNotExists() {

        long userIdNotExisting = 4L;

        when(userRepository.findById(userIdNotExisting)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFound.class, (() -> userService.update(userIdNotExisting, userRequest)));

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should find all product return page response")
    void shouldFindAllProduct() {

        Pageable pageable = PageRequest.of(0, 10);

        User user = new User(1L, "chambule@gmail.com", "12345", UserRole.USER);

        UserResponse response = new UserResponse(1L, "chambule@gmail.com", UserRole.USER);

        List<User> userList = List.of(user);

        Page<User> userPage = new PageImpl<>(userList, pageable, userList.size());

        when(userRepository.findAll(pageable)).thenReturn(userPage);
        when(userMapper.toResponse(user)).thenReturn(response);

        Page<UserResponse> result = userService.findAll(pageable);

        assertEquals(1, result.getTotalElements()); // Verifica se somando o numero total de paginas, quantos elementos tem na lista
        assertEquals(1,result.getContent().size());  // verifica quantos elementos vieram dessa  pagina;
        assertEquals(1, result.getContent().get(0).getId()); // verifica se na pagina especifica contem o  Id;

        verify(userRepository, times(1)).findAll(pageable);

    }

}
