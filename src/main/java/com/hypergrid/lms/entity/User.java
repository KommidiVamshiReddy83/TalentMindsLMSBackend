package com.hypergrid.lms.entity;

import jakarta.persistence.*;
import lombok.*;
import com.hypergrid.lms.entity.Role;
import lombok.extern.apachecommons.CommonsLog;


import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@ToString(exclude = "password")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "user_id")
    private Long userId;
    @Column(name = "name",nullable = false,length = 100)
    private String name;

    @Column(name = "email",nullable = false,length = 255,unique = true)
    private String email;

    @Column(name = "phone",length = 32,unique = true)
    private String phone;

    @Column(name = "password",nullable = false,length = 255)
    private String password;

   @Enumerated(EnumType.STRING)
   @Column(name = "role", nullable = false, length = 20)
   private Role role;

    @Column(name = "created_at" , nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at",nullable = false)
    private LocalDateTime updatedAt;

}
