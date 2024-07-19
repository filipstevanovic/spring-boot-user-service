package com.filip.myapp.service;

import com.filip.myapp.dto.UserDto;
import com.filip.myapp.entity.User;
import com.filip.myapp.repository.UserRepository;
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
