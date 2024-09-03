package com.simple.app.service;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;
import com.simple.app.mapper.UserToUserDtoMapper;
import com.simple.app.repository.UserRepository;
import com.simple.app.util.UserGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Test
    public void testCreateUser() {
        // Given
        UserDto userDto = UserGenerator.testUserDto();
        User user = new User();
        user.setId(1L);

        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        Long result = userService.createUser(userDto);

        // Then
        assertNotNull(result);
        assertEquals(result, 1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testGetAllUsers() {
        // Given
        UserDto userDto = UserGenerator.testUserDto();
        when(userRepository.findAll()).thenReturn(Collections.singletonList(UserToUserDtoMapper.MAPPER.toUser(userDto)));

        // When
        List<UserDto> userDtoList = userService.getAllUsers();

        // Then
        assertNotNull(userDtoList);
        assertEquals(1, userDtoList.size());
        assertEquals(userDto.name(), userDtoList.getFirst().name());
        verify(userRepository).findAll();
    }

    @Test
    void testGetUser() {
        // Given
        UserDto userDto = UserGenerator.testUserDto();
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(UserToUserDtoMapper.MAPPER.toUser(userDto)));

        // When
        UserDto result = userService.getUser(1L);

        // Then
        assertNotNull(result);
        assertEquals(userDto.name(), result.name());
        verify(userRepository).findById(anyLong());
    }

    @Test
    void testGetUserNotFound() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When/Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> userService.getUser(1L));
        assertEquals("User is not found", thrown.getMessage());
    }

    @Test
    void testUpdateUser() {
        // Given
        UserDto userDto = UserGenerator.testUserDto();
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(UserToUserDtoMapper.MAPPER.toUser(userDto));

        // When
        UserDto updatedUserDto = userService.updateUser(1L, userDto);

        // Then
        assertNotNull(updatedUserDto);
        assertEquals(userDto.name(), updatedUserDto.name());
        verify(userRepository).findById(anyLong());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testUpdateUserNotFound() {
        // Given
        UserDto userDto = UserGenerator.testUserDto();
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When/Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> userService.updateUser(1L, userDto));
        assertEquals("User is not found", thrown.getMessage());
    }

    @Test
    void testDeleteUser() {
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
    void testDeleteUserNotFound() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When/Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> userService.deleteUser(1L));
        assertEquals("User is not found", thrown.getMessage());
    }
}