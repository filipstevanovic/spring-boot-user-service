package com.fstevanovic.userservice.service;

import com.fstevanovic.userservice.dto.UserRequest;
import com.fstevanovic.userservice.dto.UserResponse;
import com.fstevanovic.userservice.entity.User;
import com.fstevanovic.userservice.exception.ApplicationException;
import com.fstevanovic.userservice.exception.ExceptionEnum;
import com.fstevanovic.userservice.util.annotation.IsAdmin;
import com.fstevanovic.userservice.mapper.UserToUserDtoMapper;
import com.fstevanovic.userservice.repository.UserRepository;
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

    @IsAdmin
    @Transactional
    public UserResponse createUser(UserRequest userRequest) {
        if (userRequest == null) {
            throw new ApplicationException(ExceptionEnum.BAD_REQUEST);
        }
        if (userRepository.existsByUsername(userRequest.username())) {
            throw new ApplicationException(ExceptionEnum.CONFLICT, "Username already exists");
        }

        User user = UserToUserDtoMapper.MAPPER.toUser(userRequest);
        if (user.getRole() == null) {
            user.setRole("user");
        }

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

    @IsAdmin
    @Transactional
    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ExceptionEnum.NOT_FOUND));

        if (userRequest.username() != null && !userRequest.username().equals(user.getUsername())
                && userRepository.existsByUsername(userRequest.username())) {
            throw new ApplicationException(ExceptionEnum.CONFLICT, "Username already exists");
        }

        boolean changed = updateIfChanged(user::setName, user.getName(), userRequest.name());
        changed |= updateIfChanged(user::setUsername, user.getUsername(), userRequest.username());
        // The stored value is a hash, so compare through the encoder and never store the raw password.
        if (userRequest.password() != null && !passwordEncoder.matches(userRequest.password(), user.getPassword())) {
            user.setPassword(passwordEncoder.encode(userRequest.password()));
            changed = true;
        }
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

    @IsAdmin
    @Transactional
    public Long deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ExceptionEnum.NOT_FOUND));

        userRepository.delete(user);

        return id;
    }
}
