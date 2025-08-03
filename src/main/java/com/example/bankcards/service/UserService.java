package com.example.bankcards.service;

import com.example.bankcards.dto.answer.UserDtoAnswer;
import com.example.bankcards.dto.request.UserDtoRequest;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.EntityExistException;
import com.example.bankcards.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final AuthenticationService authenticationService;

    @Transactional
    public UserDtoAnswer registrUser(UserDtoRequest request) {
        Optional<User> byEmail = userRepository.findByEmail(request.getEmail());
        if (byEmail.isPresent()) {
            User existUser = byEmail.get();

            UserDtoAnswer existUserDto = UserDtoAnswer.builder()
                    .id(existUser.getId())
                    .username(existUser.getUsername())
                    .email(existUser.getEmail())
                    .password(existUser.getPassword())
                    .build();

            throw new EntityExistException(String.format("User with email %s exist", existUserDto.getEmail()),  existUserDto);
        }
        String encodeUserPassword = authenticationService.encodePassword(request.getPassword());

        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .isBlocked(false)
                .password(encodeUserPassword)
                .roles(request.getRoles())
                .build();

        userRepository.save(user);

        return UserDtoAnswer.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .build();
    }

    @Transactional(readOnly = true)
    public List<UserDtoAnswer> findAll(@NotNull Integer pageNumber, @NotNull Integer pageSize) {
        return userRepository.findAll(PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "id")))
                .getContent()
                .stream()
                .map(user -> UserDtoAnswer.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .password(user.getPassword())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public UserDtoAnswer getUserById(UUID id) {
        User user = getUserEntity(id);;

        return UserDtoAnswer.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .build();
    }

    @Transactional
    public void blockUSer(UUID id) {
        User user = getUserEntity(id);
        user.setIsBlocked(true);
    }

    public User getUserEntity(UUID userId) {
        return userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User with id " + userId + " not found"));
    }
}
