package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.payload.dto.UserDto;
import com.bezkoder.springjwt.security.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getUserInfo(@PathVariable Long id) {
        return userService.getUserInfo(id);
    }

    @PutMapping()
    public ResponseEntity<Object> updateUser(@RequestBody UserDto userDto) {
        return userService.updateUser(userDto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> changeStatus(@PathVariable Long id) {
        return userService.changeStatus(id);
    }

}
