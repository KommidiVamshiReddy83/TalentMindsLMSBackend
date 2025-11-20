package com.hypergrid.lms.service.impl;

import com.hypergrid.lms.dto.LoginRequest;
import com.hypergrid.lms.dto.RegisterUserRequest;
import com.hypergrid.lms.dto.response.LoginResponse;
import com.hypergrid.lms.dto.response.UserResponse;
import com.hypergrid.lms.entity.Role;
import com.hypergrid.lms.entity.User;
import com.hypergrid.lms.exception.InvalidCredentialsException;
import com.hypergrid.lms.exception.ResourceAlreadyExistsException;
import com.hypergrid.lms.exception.ResourceNotFoundException;
import com.hypergrid.lms.repository.UserRepository;
import com.hypergrid.lms.security.JwtTokenUtil;
import com.hypergrid.lms.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private final JwtTokenUtil jwtTokenUtil;
    private final BCryptPasswordEncoder passwordEncoder;
private static final Logger log= LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserRepository userRepository;

    public UserServiceImpl(JwtTokenUtil jwtTokenUtil, BCryptPasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }


    @Override

    public UserResponse registerUser(RegisterUserRequest userRegister) {
        log.info("Registration attempt for email={}",userRegister.getEmail());
        if(userRepository.existsByEmail(userRegister.getEmail())){
            log.warn("Registration failed - email already Exists :{}",userRegister.getEmail());
            throw  new ResourceAlreadyExistsException("User with Email id already exist..");
        }

if(userRegister.getPhone()!=null && !userRegister.getPhone().isBlank()) {
    if (userRepository.existsByPhone(userRegister.getPhone())) {
log.warn("Registration failed - phone already exists :{}",userRegister.getPhone());
        throw new ResourceAlreadyExistsException("User with phone already exist");
    }
}

        User user=User.builder()
                .name(userRegister.getName())
                .email(userRegister.getEmail())
                .phone(userRegister.getPhone())
                .password(passwordEncoder.encode(userRegister.getPassword()))
                .role(Role.valueOf(userRegister.getRole().toUpperCase()))
                //here the Role.valueOf----used to convert string to enum
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User Registered Successfully : userId={},email={}",savedUser.getUserId(),savedUser.getEmail());

        return mapToResponse(savedUser);

    }

    @Override
    public LoginResponse loginUser(LoginRequest userLogin) {

        log.info("Login attempt with email={}", userLogin.getEmail());

        User user = userRepository.findByEmail(userLogin.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed - no user found with email={}", userLogin.getEmail());
                    return new ResourceNotFoundException("User not found with email: " + userLogin.getEmail());
                });

        // Check password
        if (!passwordEncoder.matches(userLogin.getPassword(), user.getPassword())) {
            log.warn("Login failed - invalid password for email={}", userLogin.getEmail());
            throw new InvalidCredentialsException("Invalid email or password");
        }

        log.info("Login success for email={}", userLogin.getEmail());

        // Generate JWT token
        String token = jwtTokenUtil.generateToken(user.getEmail(),user.getRole().name());

        return LoginResponse.builder()
                .token(token)
                .user(mapToResponse(user))
                .build();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name()) //enum-string
                //user.getRole() = Role enum
                //
                //user.getRole().name() = "STUDENT", "ADMIN", "TRAINER"
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();

    }





}
