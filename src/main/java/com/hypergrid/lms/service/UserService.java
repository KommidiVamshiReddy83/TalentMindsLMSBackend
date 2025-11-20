package com.hypergrid.lms.service;

import com.hypergrid.lms.dto.LoginRequest;
import com.hypergrid.lms.dto.RegisterUserRequest;
import com.hypergrid.lms.dto.response.LoginResponse;
import com.hypergrid.lms.dto.response.UserResponse;
import com.hypergrid.lms.entity.User;
import com.hypergrid.lms.repository.UserRepository;

import java.util.Optional;

public interface UserService {
    UserResponse registerUser(RegisterUserRequest userRegister);

    LoginResponse loginUser(LoginRequest userLogin);

    Optional<User> findByEmail(String email);
}
