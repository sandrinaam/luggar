package com.example.luggar.user.services;

import com.example.luggar.common.Command;
import com.example.luggar.user.User;
import com.example.luggar.user.UserMapper;
import com.example.luggar.user.UserRepository;
import com.example.luggar.user.UserValidator;
import com.example.luggar.user.dto.UpdateUserCommand;
import com.example.luggar.user.dto.UpdateUserRequest;
import com.example.luggar.user.dto.UserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateUserService implements Command<UpdateUserCommand, UserResponse> {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserValidator userValidator;

    public UpdateUserService(UserMapper userMapper, UserRepository userRepository, UserValidator userValidator) {
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.userValidator = userValidator;
    }

    @Override
    @Transactional
    public ResponseEntity<UserResponse> execute(UpdateUserCommand command) {
        Long id = command.id();
        UpdateUserRequest request = command.request();

        User user = userRepository.findUserOrThrow(id);

        userValidator.validateEmailIsUniqueForUpdate(user, request.email());

        userMapper.updateEntity(user, request);

        User saved = userRepository.save(user);

        return ResponseEntity.ok(userMapper.toResponse(saved));
    }
}
