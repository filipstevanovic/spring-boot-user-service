package com.simple.app.service;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;
import com.simple.app.mapper.UserToUserDtoMapper;
import com.simple.app.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Long create(UserDto userDto) {
        User user = userRepository.save(UserToUserDtoMapper.MAPPER.toUser(userDto));

        return user.getId();
    }

    public UserDto get(Long id) {
        Optional<User> user = userRepository.findById(id);

        if (user.isEmpty()) {
            throw new RuntimeException("User is not found");
        }

        return UserToUserDtoMapper.MAPPER.toUserDto(user.get());
    }

    public UserDto update(Long id, UserDto userDto) {
        Optional<User> user = userRepository.findById(id);

        if (user.isEmpty()) {
            throw new RuntimeException("User is not found");
        }

        // Resolve for partial fields update
        User userToUpdate = UserToUserDtoMapper.MAPPER.toUser(userDto);
        userToUpdate.setId(user.get().getId());

        return UserToUserDtoMapper.MAPPER.toUserDto(userRepository.save(userToUpdate));
    }
}
