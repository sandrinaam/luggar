package com.example.luggar.user.services;

import com.example.luggar.common.Command;
import com.example.luggar.user.User;
import com.example.luggar.user.UserRepository;
import com.example.luggar.user.UserValidator;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteUserService implements Command<Long, Void> {

    private final UserRepository userRepository;
    private final UserValidator userValidator;

    public DeleteUserService(UserRepository userRepository, UserValidator userValidator) {
        this.userRepository = userRepository;
        this.userValidator = userValidator;
    }

    @Override
    @Transactional
    public ResponseEntity<Void> execute (Long id){
        User user = userRepository.findUserOrThrow(id);

        userValidator.validateCanBeDeleted(id);

        userRepository.delete(user);

        return ResponseEntity.noContent().build();
    }
}
