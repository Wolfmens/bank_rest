package com.example.bankcards.controller;

import com.example.bankcards.dto.answer.UserDtoAnswer;
import com.example.bankcards.dto.request.UserDtoRequest;
import com.example.bankcards.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/create")
    public UserDtoAnswer createUser(@Valid @RequestBody UserDtoRequest request) {
        return userService.registrUser(request);
    }

    @GetMapping
    public List<UserDtoAnswer> getUsers(@RequestParam @NotNull Integer pageSize,
                                        @RequestParam @NotNull Integer pageNumber) {
        return userService.findAll(pageNumber, pageSize);
    }

    @GetMapping("/{id}")
    public UserDtoAnswer getUserById(@PathVariable(value = "id") UUID id) {
        return userService.getUserById(id);
    }

    @PutMapping("/blocking/{id}")
    public ResponseEntity<Void> blockUser(@PathVariable(value = "id") UUID id) {
        userService.blockUSer(id);
        return ResponseEntity.ok().build();
    }
}
