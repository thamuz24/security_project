package com.bezkoder.springjwt.payload.dto;


import com.bezkoder.springjwt.models.User;
import lombok.Data;

@Data
public class UserDto {
    private Long id;

    private String username;

    private String email;

    private String password;

    private Boolean enabled;

    public User updateUser(User user) {
        user.setEmail(this.email);
        return user;
    }
}
