package com.simple.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.simple.app.dto.UserDto;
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

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    @Test
    void createUser_ShouldReturnCreatedId() throws Exception {
        UserDto userDto = UserGenerator.testUserDto();
        Long expectedId = 1L;

        when(userService.createUser(any(UserDto.class))).thenReturn(expectedId);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andExpect(content().string(expectedId.toString()));
    }

    @Test
    void createUser_ShouldReturnError_WhenApplicationExceptionThrown() throws Exception {
        UserDto userDto = UserGenerator.testUserDto();
        when(userService.createUser(any(UserDto.class))).thenThrow(new ApplicationException(ExceptionEnum.BAD_REQUEST));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(userDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllUsers_ShouldReturnUserList() throws Exception {
        List<UserDto> userList = new ArrayList<>();
        when(userService.getAllUsers()).thenReturn(userList);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(content().json(new ObjectMapper().writeValueAsString(userList)));
    }

    @Test
    void getUser_ShouldReturnUser_WhenFound() throws Exception {
        Long userId = 1L;
        UserDto userDto = UserGenerator.testUserDto();
        when(userService.getUser(userId)).thenReturn(userDto);

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(content().json(new ObjectMapper().writeValueAsString(userDto)));
    }

    @Test
    void getUser_ShouldReturnNotFound_WhenUserNotFound() throws Exception {
        Long userId = 1L;
        when(userService.getUser(userId)).thenThrow(new ApplicationException(ExceptionEnum.NOT_FOUND));

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() throws Exception {
        Long userId = 1L;
        UserDto userDto = UserGenerator.testUserDto();
        when(userService.updateUser(eq(userId), any(UserDto.class))).thenReturn(userDto);

        mockMvc.perform(put("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(userDto)))
                .andExpect(status().isOk())
                .andExpect(content().json(new ObjectMapper().writeValueAsString(userDto)));
    }

    @Test
    void updateUser_ShouldReturnNotFound_WhenUserNotFound() throws Exception {
        Long userId = 1L;
        UserDto userDto = UserGenerator.testUserDto();
        when(userService.updateUser(eq(userId), any(UserDto.class))).thenThrow(new ApplicationException(ExceptionEnum.NOT_FOUND));

        mockMvc.perform(put("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(userDto)))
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