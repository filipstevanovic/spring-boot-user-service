package com.simple.app.service;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;
import com.simple.app.mapper.UserToUserDtoMapper;
import com.simple.app.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Long create(UserDto userDto) {
        User user = userRepository.save(UserToUserDtoMapper.MAPPER.toUser(userDto));

        return user.getId();
    }

    public List<UserDto> getAll() {
        List<User> users = userRepository.findAll();

        return UserToUserDtoMapper.MAPPER.usersToUserDtoList(users);
    }

    public UserDto get(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User is not found"));

        return UserToUserDtoMapper.MAPPER.toUserDto(user);
    }

    public UserDto update(Long id, UserDto userDto) {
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
        if (userDto.createdAt() != null) {
            user.setCreatedAt(userDto.createdAt());
        }
        if (userDto.updatedAt() != null) {
            user.setUpdatedAt(userDto.updatedAt());
        }

        return UserToUserDtoMapper.MAPPER.toUserDto(userRepository.save(user));
    }

    public Long delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User is not found"));

        userRepository.delete(user);

        return id;
    }
}
