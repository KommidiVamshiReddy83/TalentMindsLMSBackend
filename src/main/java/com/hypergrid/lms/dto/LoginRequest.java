package com.hypergrid.lms.dto;



import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginRequest {

@NotBlank(message = "email is required")
@Email(message = "Invalid email format")
    private String email;

@NotBlank(message = "password is required")
@Size(min = 6,message = "password must be atleast 6 charactors")
    private String password;
}
