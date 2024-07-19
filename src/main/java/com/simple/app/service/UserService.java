package com.simple.app.service;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;
import com.simple.app.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Long create(UserDto userDto) {
        User user = new User();

        user.setName(userDto.name());
        user.setUsername(userDto.username());
        user.setPassword(userDto.password());

        User user1 = userRepository.save(user);

        return user1.getId();
    }

    public UserDto get(Long id) {
        Optional<User> user = userRepository.findById(id);
        return new UserDto(user.get().getName(), user.get().getUsername(), null);
    }
}
