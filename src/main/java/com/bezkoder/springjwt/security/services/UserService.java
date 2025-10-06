package com.bezkoder.springjwt.security.services;

import com.bezkoder.springjwt.models.ERole;
import com.bezkoder.springjwt.models.User;
import com.bezkoder.springjwt.payload.dto.UserDto;
import com.bezkoder.springjwt.repository.UserRepository;
import com.bezkoder.springjwt.unit.BusinessUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public ResponseEntity<Object> getUserInfo(Long id) {
        UserDetailsImpl userDetails = BusinessUtil.getUserDetails();
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (hasPermission(userDetails, userOpt.get())) {
            User user = userOpt.get();
            user.setPassword(null);
          return new ResponseEntity<>(user, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }

    public ResponseEntity<Object> updateUser(UserDto userDto) {
        UserDetailsImpl userDetails = BusinessUtil.getUserDetails();
        Optional<User> userOpt = userRepository.findById(userDto.getId());
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        User user = userOpt.get();
        if (!hasPermission(userDetails, user)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        user.setEmail(userDto.getEmail());
        userRepository.save(user);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    private boolean hasPermission(UserDetailsImpl userDetails, User user) {
        if (Objects.equals(userDetails.getId(), user.getId())) {
            return true;
        }
        return false;
    }

    public ResponseEntity<Object> changeStatus(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        User user = userOpt.get();
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
