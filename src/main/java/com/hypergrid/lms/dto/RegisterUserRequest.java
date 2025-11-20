package com.hypergrid.lms.dto;



import lombok.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import javax.crypto.Mac;


@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class RegisterUserRequest {
@NotBlank(message = "Name is Required")

    private String name;

@NotBlank(message = "Email is Required")
@Email(message = "Invalid Email Format")


    private String email;



    private String phone;
    @NotBlank(message = "Password is Required")
    @Size(min = 6,message = "Password must be atleast 6 charactors")


    private String password;
    @NotBlank(message = "Role is Required")


    private String role;
}
