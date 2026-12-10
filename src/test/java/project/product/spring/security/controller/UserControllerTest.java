package project.product.spring.security.controller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import project.product.spring.security.dto.request.UserRequest;
import project.product.spring.security.dto.response.UserResponse;
import project.product.spring.security.entity.User;
import project.product.spring.security.entity.UserRole;
import project.product.spring.security.services.UserService;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @MockitoBean
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private UserRequest userRequest;

    private UserResponse userResponse;

    @BeforeEach
    void setUp() {

       userRequest =  new UserRequest("chambule@gmail.com","12345", UserRole.ADMIN);

        userResponse = new UserResponse(1L,"chambule@gmail.com", UserRole.ADMIN);
    }

    @Test
    @DisplayName("Should create user with successfully")
    void shouldCreateUser() throws Exception {

        when(userService.createUser(userRequest)).thenReturn(userResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/users/createUser")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id",is(1)));

        verify(userService, times(1)).createUser(userRequest);
    }

    @Test
    @DisplayName("Should find by id with id exist")
    void shouldFindById() throws Exception {

        when(userService.findById(1L)).thenReturn(userResponse);

        mockMvc.perform(MockMvcRequestBuilders.get("/users/{id}",1L))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.login",is("chambule@gmail.com")));

        verify(userService, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should delete user by id with id exist")
    void shouldDeleteById() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.delete("/users/{id}",1))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    @DisplayName("Should update user with id")
    void shouldUpdateUser() throws Exception {

        UserRequest userRequest = new UserRequest("chambule@gmail.com","1234567",UserRole.USER);

        UserResponse userResponse = new UserResponse(1L,"chambule@gmail.com",UserRole.USER);

        when(userService.update(1L,userRequest)).thenReturn(userResponse);

        mockMvc.perform(MockMvcRequestBuilders.put("/users/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login",is("chambule@gmail.com")));

        verify(userService, times(1)).update(1L,userRequest);

    }

    @Test
    @DisplayName("Should find all users with page ")
    void shouldFindAllUsers() throws Exception {

        Pageable pageable = PageRequest.of(0,20);

        UserResponse user = new UserResponse(1L, "chambule@gmail.com", UserRole.USER);

        List<UserResponse> userList = List.of(user);

        Page<UserResponse> userResponsePage = new PageImpl<>(userList, pageable, userList.size());

        when(userService.findAll(pageable)).thenReturn(userResponsePage);

        mockMvc.perform(MockMvcRequestBuilders.get("/users/findAll"))
                .andExpect(status().isOk());

            verify(userService, times(1)).findAll(pageable);
    }
}