package com.example.luggar.user.services;

import com.example.luggar.common.Command;
import com.example.luggar.security.CurrentUser;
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
    private final CurrentUser currentUser;

    public DeleteUserService(UserRepository userRepository, UserValidator userValidator, CurrentUser currentUser) {
        this.userRepository = userRepository;
        this.userValidator = userValidator;
        this.currentUser = currentUser;
    }

    @Override
    @Transactional
    public ResponseEntity<Void> execute (Long id){
        User user = userRepository.findUserOrThrow(id);
        userValidator.validateAdminNotDeletingSelf(user, currentUser.id());
        userValidator.validateCanBeDeleted(id);

        userRepository.delete(user);

        return ResponseEntity.noContent().build();
    }
}
