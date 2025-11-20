package com.hypergrid.lms.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder

public class UserDto {

    private Long userId;

    private String name;

    private String email;

    private String role;

}
