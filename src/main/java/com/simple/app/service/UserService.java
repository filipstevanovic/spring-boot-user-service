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
        return UserToUserDtoMapper.MAPPER.toUserDto(user.get());
    }
}
