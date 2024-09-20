package com.simple.app.service;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;
import com.simple.app.mapper.UserToUserDtoMapper;
import com.simple.app.repository.UserRepository;
import com.simple.app.util.annotation.IsNotAdmin;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserService2 userService2;

    public Long createUser(UserDto userDto) {
        User user = UserToUserDtoMapper.MAPPER.toUser(userDto);

        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user).getId();
    }

    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();

        return UserToUserDtoMapper.MAPPER.usersToUserDtoList(users);
    }

    @IsNotAdmin("#userId")
    public UserDto getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User is not found"));

        return UserToUserDtoMapper.MAPPER.toUserDto(user);
    }

    public UserDto someAdminAction(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User is not found"));

        userService2.someAdminAction(user);

        return UserToUserDtoMapper.MAPPER.toUserDto(user);
    }

    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User is not found"));

        if (userDto.name() != null) {
            user.setName(userDto.name());
        }
        if (userDto.username() != null) {
            user.setUsername(userDto.username());
        }
        if (userDto.password() != null) {
            user.setPassword(userDto.password());
        }
        if (userDto.email() != null) {
            user.setEmail(userDto.email());
        }
        if (userDto.gender() != null) {
            user.setGender(userDto.gender());
        }

        user.setUpdatedAt(LocalDateTime.now());

        return UserToUserDtoMapper.MAPPER.toUserDto(userRepository.save(user));
    }

    public Long deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User is not found"));

        userRepository.delete(user);

        return id;
    }
}
