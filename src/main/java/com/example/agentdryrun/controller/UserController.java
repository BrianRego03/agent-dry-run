package com.example.agentdryrun.controller;

import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.agentdryrun.dtos.ChangePasswordRequest;
import com.example.agentdryrun.dtos.RegisterUserRequest;
import com.example.agentdryrun.entity.Role;
import com.example.agentdryrun.mappers.UserMapper;
import com.example.agentdryrun.repository.UserRepository;
import com.example.agentdryrun.service.UserService;

import jakarta.validation.Valid;

@Tag(name = "Users", description = "User registration and account management")
@RestController
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, UserMapper userMapper, UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(summary = "Health check", description = "Returns a simple welcome string; no authentication required")
    @ApiResponse(responseCode = "200", description = "Service is up")
    @GetMapping("/test")
    public String hello() {
        return "Hello! Welcome to my Spring Boot application.";
    }

    @Operation(summary = "Register a new user", description = "Creates a user account; no authentication required")
    @ApiResponse(responseCode = "201", description = "User created")
    @ApiResponse(responseCode = "400", description = "Email already in use or validation failed")
    @SecurityRequirements
    @PostMapping("/users")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterUserRequest registerUserRequest,
                                                            UriComponentsBuilder uriBuilder) {
        if(userRepository.existsByEmail(registerUserRequest.getEmail())){
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("email","Email is already in use"));
        }

        var user = userMapper.toEntity(registerUserRequest);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        userRepository.save(user);

        var userDto = userMapper.toDto(user);
        var uri = uriBuilder.path("/users/{id}")
                .buildAndExpand(userDto.getId())
                .toUri();
        return ResponseEntity.created(uri).body(userDto);


    }

    @Operation(summary = "Change password", description = "Changes the password for a user given the old and new passwords")
    @ApiResponse(responseCode = "204", description = "Password changed successfully")
    @ApiResponse(responseCode = "400", description = "New password is blank")
    @ApiResponse(responseCode = "401", description = "Old password incorrect")
    @ApiResponse(responseCode = "404", description = "User not found")
    @PostMapping("/users/{id}/change-password")
    public ResponseEntity<?> changePassword(@PathVariable int id,
                                            @RequestBody ChangePasswordRequest passwordRequest){
        var user = userRepository.findById(id).orElse(null);
        if(user==null){
            return ResponseEntity.notFound().build();
        }
        String newPassword = passwordRequest.getNewPassword();
        if(newPassword==null || newPassword.isBlank()){
            return ResponseEntity.badRequest()
                    .body(Map.of("newPassword","New password must not be blank"));
        }
        if(!(passwordEncoder.matches(passwordRequest.getOldPassword(),user.getPassword()))){
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.noContent().build();
    }
}
