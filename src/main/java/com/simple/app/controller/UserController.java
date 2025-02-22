package com.simple.app.controller;

import com.simple.app.dto.UserRequest;
import com.simple.app.dto.UserResponse;
import com.simple.app.exception.ApplicationException;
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
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest userRequest) {
        try {
            UserResponse response = userService.createUser(userRequest);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (ApplicationException e) {
            return ExceptionHandler.getException(e);
        }
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> userResponseList = userService.getAllUsers();
        return new ResponseEntity<>(userResponseList, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        try {
            UserResponse userResponse = userService.getUser(id);
            return new ResponseEntity<>(userResponse, HttpStatus.OK);
        } catch (ApplicationException e) {
            return ExceptionHandler.getException(e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @RequestBody UserRequest userRequest) {
        try {
            UserResponse userResponse = userService.updateUser(id, userRequest);
            return new ResponseEntity<>(userResponse, HttpStatus.OK);
        } catch (ApplicationException e) {
            return ExceptionHandler.getException(e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Long> deleteUser(@PathVariable Long id) {
        try {
            Long userId = userService.deleteUser(id);
            return new ResponseEntity<>(userId, HttpStatus.OK);
        } catch (ApplicationException e) {
            return ExceptionHandler.getException(e);
        }
    }
}
