package com.fstevanovic.userservice.service;

import com.fstevanovic.userservice.dto.UserRequest;
import com.fstevanovic.userservice.dto.UserResponse;
import com.fstevanovic.userservice.entity.User;
import com.fstevanovic.userservice.exception.ApplicationException;
import com.fstevanovic.userservice.exception.ExceptionEnum;
import com.fstevanovic.userservice.mapper.UserToUserDtoMapper;
import com.fstevanovic.userservice.repository.UserRepository;
import com.fstevanovic.userservice.util.UserGenerator;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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
import static org.mockito.Mockito.never;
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
        // The password in the request matches the stored hash, so it is not a change.
        when(passwordEncoder.matches(any(), any())).thenReturn(true);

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

    @Test
    public void testUpdateUser_NewPasswordIsHashedBeforeItIsStored() {
        // Given
        User existing = UserGenerator.testUser();
        existing.setPassword("stored-hash");
        UserRequest request = new UserRequest("John Doe", "john.doe", "new-secret", "john.doe@test.com", "male", "user");
        when(userRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("new-secret", "stored-hash")).thenReturn(false);
        when(passwordEncoder.encode("new-secret")).thenReturn("new-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userService.updateUser(2L, request);

        // Then: the plain-text password must never reach the database
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals("new-hash", saved.getValue().getPassword());
    }

    @Test
    public void testUpdateUser_SamePasswordIsNotRehashedOrSaved() {
        // Given
        User existing = UserGenerator.testUser();
        existing.setPassword("stored-hash");
        UserRequest request = new UserRequest("John Doe", "john.doe", "same-secret", "john.doe@test.com", "male", "user");
        when(userRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("same-secret", "stored-hash")).thenReturn(true);

        // When
        userService.updateUser(2L, request);

        // Then
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    public void testCreateUser_DuplicateUsernameIsAConflict() {
        // Given
        UserRequest request = UserGenerator.testUserRequest();
        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        // When/Then
        ApplicationException thrown = assertThrows(ApplicationException.class, () -> userService.createUser(request));

        assertEquals(ExceptionEnum.CONFLICT, thrown.getExceptionEnum());
        assertEquals("Username already exists", thrown.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    public void testCreateUser_RoleDefaultsToUser() {
        // Given
        UserRequest request = new UserRequest("Ada", "ada", "secret123", "ada@test.com", "female", null);
        when(passwordEncoder.encode(any())).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userService.createUser(request);

        // Then
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals("user", saved.getValue().getRole());
    }

    @Test
    public void testUpdateUser_UsernameTakenByAnotherUserIsAConflict() {
        // Given
        User existing = UserGenerator.testUser();
        UserRequest request = new UserRequest(null, "taken", null, null, null, null);
        when(userRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        // When/Then
        ApplicationException thrown = assertThrows(ApplicationException.class, () -> userService.updateUser(2L, request));

        assertEquals(ExceptionEnum.CONFLICT, thrown.getExceptionEnum());
        verify(userRepository, never()).save(any(User.class));
    }
}
