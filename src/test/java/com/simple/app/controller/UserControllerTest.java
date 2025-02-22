package com.simple.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.simple.app.dto.UserRequest;
import com.simple.app.dto.UserResponse;
import com.simple.app.exception.ApplicationException;
import com.simple.app.exception.ExceptionEnum;
import com.simple.app.service.UserService;
import com.simple.app.util.UserGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {

    @InjectMocks
    private UserController userController;

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    @Test
    void createUser_ShouldReturnCreatedUser() throws Exception {
        UserRequest userRequest = UserGenerator.testUserRequest();
        var expectedId = 1L;

        when(userService.createUser(userRequest)).thenReturn(UserGenerator.testUserResponse());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().json(objectMapper.writeValueAsString(UserGenerator.testUserResponse())));
    }

    @Test
    void createUser_ShouldReturnError_WhenApplicationExceptionThrown() throws Exception {
        var userRequest = UserGenerator.testUserRequest();
        when(userService.createUser(any(UserRequest.class))).thenThrow(new ApplicationException(ExceptionEnum.BAD_REQUEST));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllUsers_ShouldReturnUserList() throws Exception {
        List<UserResponse> userList = new ArrayList<>();
        when(userService.getAllUsers()).thenReturn(userList);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(userList)));
    }

    @Test
    void getUser_ShouldReturnUser_WhenFound() throws Exception {
        var userId = 1L;
        var userResponse = UserGenerator.testUserResponse();
        when(userService.getUser(userId)).thenReturn(userResponse);

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(userResponse)));
    }

    @Test
    void getUser_ShouldReturnNotFound_WhenUserNotFound() throws Exception {
        var userId = 1L;
        when(userService.getUser(userId)).thenThrow(new ApplicationException(ExceptionEnum.NOT_FOUND));

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() throws Exception {
        var userId = 1L;
        var userRequest = UserGenerator.testUserRequest();
        var userResponse = UserGenerator.testUserResponse();
        when(userService.updateUser(eq(userId), any(UserRequest.class))).thenReturn(userResponse);

        mockMvc.perform(put("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(userResponse)));
    }

    @Test
    void updateUser_ShouldReturnNotFound_WhenUserNotFound() throws Exception {
        Long userId = 1L;
        var userResponse = UserGenerator.testUserResponse();
        when(userService.updateUser(eq(userId), any(UserRequest.class))).thenThrow(new ApplicationException(ExceptionEnum.NOT_FOUND));

        mockMvc.perform(put("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userResponse)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_ShouldReturnDeletedId() throws Exception {
        Long userId = 1L;
        when(userService.deleteUser(userId)).thenReturn(userId);

        mockMvc.perform(delete("/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string(userId.toString()));
    }

    @Test
    void deleteUser_ShouldReturnNotFound_WhenUserNotFound() throws Exception {
        Long userId = 1L;
        when(userService.deleteUser(userId)).thenThrow(new ApplicationException(ExceptionEnum.NOT_FOUND));

        mockMvc.perform(delete("/users/{id}", userId))
                .andExpect(status().isNotFound());
    }
}