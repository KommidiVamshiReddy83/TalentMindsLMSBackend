package com.hypergrid.lms.controller;

import com.hypergrid.lms.dto.LoginRequest;
import com.hypergrid.lms.dto.RegisterUserRequest;
import com.hypergrid.lms.dto.response.LoginResponse;
import com.hypergrid.lms.dto.response.UserResponse;
import com.hypergrid.lms.entity.User;
import com.hypergrid.lms.service.UserService;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.hypergrid.lms.security.SecurityUtil;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private static final Logger log= LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    private final SecurityUtil securityUtil;

    public UserController(UserService userService, SecurityUtil securityUtil) {
        this.userService = userService;
        this.securityUtil = securityUtil;
    }
    


    @PostMapping("/register")
    ResponseEntity<UserResponse> registerUser( @Valid @RequestBody RegisterUserRequest registerUser){
        log.info("Registration Request received for use with email ={}",registerUser.getEmail());
        UserResponse userRegisterd = userService.registerUser(registerUser);
        log.info("User registered with email ={} ",registerUser.getEmail() );
        log.info("User registered with role = {}", userRegisterd.getRole());

        return ResponseEntity.status(HttpStatus.CREATED).body(userRegisterd);

    }

    @PostMapping("/login")

    ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest userLogin){
        log.info("Login Request request for user with email ={}",userLogin.getEmail());
        LoginResponse userLogged = userService.loginUser(userLogin);
        log.info("User logged in successfully with email ={}",userLogin.getEmail());
        log.info("User logged in with role = {}",userLogged.getUser().getRole() );


        return ResponseEntity.status(HttpStatus.OK).body(userLogged);
    }

    @GetMapping("/hello")
    public String securedHello() {
        return "You have accessed a PROTECTED endpoint!";
    }
    @GetMapping("/me")
    public UserResponse getMyProfile() {

        User user = securityUtil.getCurrentUser();

        return UserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

}
