package com.simple.app.service;

import com.simple.app.dto.UserRequest;
import com.simple.app.dto.UserResponse;
import com.simple.app.entity.User;
import com.simple.app.exception.ApplicationException;
import com.simple.app.exception.ExceptionEnum;
import com.simple.app.mapper.UserToUserDtoMapper;
import com.simple.app.repository.UserRepository;
import com.simple.app.util.UserGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Test
    public void testCreateUser() {
        // Given
        UserRequest userRequest = UserGenerator.testUserRequest();
        User user = new User();
        user.setId(1L);
        user.setPassword("123");

        when(passwordEncoder.encode(any())).thenReturn("123");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        UserResponse result = userService.createUser(userRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(userRepository).save(any(User.class));
    }

    @Test
    public void testCreateUser_Null() {
        // When/Then
        assertThrows(ApplicationException.class, () -> userService.createUser(null));
    }

    @Test
    public void testGetAllUsers() {
        // Given
        UserRequest userRequest = UserGenerator.testUserRequest();
        when(userRepository.findAll()).thenReturn(Collections.singletonList(UserToUserDtoMapper.MAPPER.toUser(userRequest)));

        // When
        List<UserResponse> userResponseList = userService.getAllUsers();

        // Then
        assertNotNull(userResponseList);
        assertEquals(1, userResponseList.size());
        assertEquals(userRequest.name(), userResponseList.getFirst().name());
        verify(userRepository).findAll();
    }

    @Test
    public void testGetAllUsers_Null() {
        when(userRepository.findAll()).thenReturn(Collections.singletonList(UserToUserDtoMapper.MAPPER.toUser(null)));

        // When
        List<UserResponse> userResponseList = userService.getAllUsers();

        // Then
        assertEquals(Collections.singletonList(null), userResponseList);
    }

    @Test
    public void testGetUser() {
        // Given
        UserRequest userRequest = UserGenerator.testUserRequest();
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(UserToUserDtoMapper.MAPPER.toUser(userRequest)));

        // When
        UserResponse result = userService.getUser(1L);

        // Then
        assertNotNull(result);
        assertEquals(userRequest.name(), result.name());
        verify(userRepository).findById(anyLong());
    }

    @Test
    public void testGetUserNotFound() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When/Then
        ApplicationException thrown = assertThrows(ApplicationException.class, () -> userService.getUser(1L));
        assertEquals(ExceptionEnum.NOT_FOUND.getMessage(), thrown.getMessage());
    }

    @Test
    public void testUpdateUser() {
        // Given
        UserRequest userRequest = UserGenerator.testUserRequest();
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(UserToUserDtoMapper.MAPPER.toUser(userRequest));

        // When
        UserResponse userResponse = userService.updateUser(1L, userRequest);

        // Then
        assertNotNull(userResponse);
        assertEquals(userRequest.name(), userResponse.name());
        verify(userRepository).findById(anyLong());
        verify(userRepository).save(any(User.class));
    }

    @Test
    public void testUpdateUser_Empty() {
        // Given
        UserRequest userRequest = new UserRequest(
                null,
                null,
                null,
                null,
                null,
                null
        );
        User user = UserGenerator.testUser();
        user.setId(1L);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));

        // When
        UserResponse userResponse = userService.updateUser(1L, userRequest);

        // Then
        assertNotNull(userResponse);
        assertNotNull(userResponse.name());
        assertNotNull(userResponse.username());
        assertNotNull(userResponse.email());
        assertNotNull(userResponse.gender());
        assertNotNull(userResponse.createdAt());
        assertNotNull(userResponse.updatedAt());
        assertNotNull(userResponse.role());
        verify(userRepository).findById(anyLong());
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    public void testUpdateUser_NoChanges() {
        // Given
        var user = UserGenerator.testUser();
        var userRequest = UserGenerator.testUserRequest();
        user.setId(1L);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));

        // When
        UserResponse userResponse = userService.updateUser(1L, userRequest);

        // Then
        assertNotNull(userResponse);
        assertNotNull(userResponse.name());
        assertNotNull(userResponse.username());
        assertNotNull(userResponse.email());
        assertNotNull(userResponse.gender());
        assertNotNull(userResponse.createdAt());
        assertNotNull(userResponse.updatedAt());
        assertNotNull(userResponse.role());
        verify(userRepository).findById(anyLong());
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    public void testUpdateUserNotFound() {
        // Given
        UserRequest userRequest = UserGenerator.testUserRequest();
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When/Then
        ApplicationException thrown = assertThrows(ApplicationException.class, () -> userService.updateUser(1L, userRequest));
        assertEquals(ExceptionEnum.NOT_FOUND.getMessage(), thrown.getMessage());
    }

    @Test
    public void testDeleteUser() {
        // Given
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));

        // When
        Long deletedUserId = userService.deleteUser(1L);

        // Then
        assertEquals(1L, deletedUserId);
        verify(userRepository).findById(anyLong());
        verify(userRepository).delete(any(User.class));
    }

    @Test
    public void testDeleteUserNotFound() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When/Then
        ApplicationException thrown = assertThrows(ApplicationException.class, () -> userService.deleteUser(1L));
        assertEquals(ExceptionEnum.NOT_FOUND.getMessage(), thrown.getMessage());
    }
}