package com.simple.app.service;

import com.simple.app.dto.UserDto;
import com.simple.app.entity.User;
import com.simple.app.exception.ApplicationException;
import com.simple.app.exception.ExceptionEnum;
import com.simple.app.mapper.UserToUserDtoMapper;
import com.simple.app.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public Long createUser(UserDto userDto) {
        if (userDto == null) {
            throw new ApplicationException(ExceptionEnum.BAD_REQUEST);
        }

        User user = UserToUserDtoMapper.MAPPER.toUser(userDto);

        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user).getId();
    }

    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();

        return UserToUserDtoMapper.MAPPER.usersToUserDtoList(users);
    }

    public UserDto getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ExceptionEnum.NOT_FOUND));

        return UserToUserDtoMapper.MAPPER.toUserDto(user);
    }

    @Transactional
    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ExceptionEnum.NOT_FOUND));

        boolean changed = updateIfChanged(user::setName, user.getName(), userDto.name());
        changed |= updateIfChanged(user::setUsername, user.getUsername(), userDto.username());
        changed |= updateIfChanged(user::setPassword, user.getPassword(), userDto.password());
        changed |= updateIfChanged(user::setEmail, user.getEmail(), userDto.email());
        changed |= updateIfChanged(user::setGender, user.getGender(), userDto.gender());
        changed |= updateIfChanged(user::setRole, user.getRole(), userDto.role());

        if (changed) {
            user.setUpdatedAt(LocalDateTime.now());
            return UserToUserDtoMapper.MAPPER.toUserDto(userRepository.save(user));
        }

        return UserToUserDtoMapper.MAPPER.toUserDto(user);
    }

    private <T> boolean updateIfChanged(Consumer<T> setter, T currentValue, T newValue) {
        if (newValue != null && !newValue.equals(currentValue)) {
            setter.accept(newValue);
            return true;
        }

        return false;
    }

    @Transactional
    public Long deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ExceptionEnum.NOT_FOUND));

        userRepository.delete(user);

        return id;
    }
}
