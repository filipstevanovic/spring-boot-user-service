package com.simple.app.service;

import com.simple.app.dto.UserRequest;
import com.simple.app.dto.UserResponse;
import com.simple.app.entity.User;
import com.simple.app.exception.ApplicationException;
import com.simple.app.exception.ExceptionEnum;
import com.simple.app.mapper.UserToUserDtoMapper;
import com.simple.app.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(UserRequest userRequest) {
        if (userRequest == null) {
            throw new ApplicationException(ExceptionEnum.BAD_REQUEST);
        }

        User user = UserToUserDtoMapper.MAPPER.toUser(userRequest);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return UserToUserDtoMapper.MAPPER.toUserResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll();

        return UserToUserDtoMapper.MAPPER.toUserRepsonseList(users);
    }

    public UserResponse getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ExceptionEnum.NOT_FOUND));

        return UserToUserDtoMapper.MAPPER.toUserResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ExceptionEnum.NOT_FOUND));

        boolean changed = updateIfChanged(user::setName, user.getName(), userRequest.name());
        changed |= updateIfChanged(user::setUsername, user.getUsername(), userRequest.username());
        changed |= updateIfChanged(user::setPassword, user.getPassword(), userRequest.password());
        changed |= updateIfChanged(user::setEmail, user.getEmail(), userRequest.email());
        changed |= updateIfChanged(user::setGender, user.getGender(), userRequest.gender());
        changed |= updateIfChanged(user::setRole, user.getRole(), userRequest.role());

        if (changed) {
            user.setUpdatedAt(LocalDateTime.now());
            return UserToUserDtoMapper.MAPPER.toUserResponse(userRepository.save(user));
        }

        return UserToUserDtoMapper.MAPPER.toUserResponse(user);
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
