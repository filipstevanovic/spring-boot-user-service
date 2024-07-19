package com.filip.myapp.controller;

import com.filip.myapp.dto.UserDto;
import com.filip.myapp.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<Long> create(@RequestBody UserDto userDto) {
        Long id = userService.create(userDto);
        return new ResponseEntity<>(id, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> get(@PathVariable Long id) {
        UserDto userDto = userService.get(id);
        return new ResponseEntity<>(userDto, HttpStatus.OK);
    }
}
