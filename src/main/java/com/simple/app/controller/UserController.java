package com.simple.app.controller;

import com.simple.app.dto.UserDto;
import com.simple.app.exception.ExceptionHandler;
import com.simple.app.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/users")
@SuppressWarnings("unused")
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<Long> createUser(@RequestBody UserDto userDto) {
        try {
            Long id = userService.createUser(userDto);
            return new ResponseEntity<>(id, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ExceptionHandler.getException(e);
        }
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        try {
            List<UserDto> userDtoList = userService.getAllUsers();
            return new ResponseEntity<>(userDtoList, HttpStatus.OK);
        } catch (RuntimeException e) {
            return ExceptionHandler.getException(e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable Long id) {
        try {
            UserDto userDto = userService.getUser(id);
            return new ResponseEntity<>(userDto, HttpStatus.OK);
        } catch (RuntimeException e) {
            return ExceptionHandler.getException(e);
        }
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<UserDto> someAdminAction(@PathVariable Long id) {
        try {
            UserDto userDto = userService.someAdminAction(id);
            return new ResponseEntity<>(userDto, HttpStatus.OK);
        } catch (RuntimeException e) {
            return ExceptionHandler.getException(e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        try {
            UserDto user = userService.updateUser(id, userDto);
            return new ResponseEntity<>(user, HttpStatus.OK);
        } catch (RuntimeException e) {
            return ExceptionHandler.getException(e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Long> deleteUser(@PathVariable Long id) {
        try {
            Long userId = userService.deleteUser(id);
            return new ResponseEntity<>(userId, HttpStatus.OK);
        } catch (RuntimeException e) {
            return ExceptionHandler.getException(e);
        }
    }
}
