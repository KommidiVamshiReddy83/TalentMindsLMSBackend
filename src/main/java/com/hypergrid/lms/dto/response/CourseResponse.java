package com.hypergrid.lms.dto.response;

import com.hypergrid.lms.dto.UserDto;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class CourseResponse {

    private Long courseId;

    private String title;

    private String description;

    private Integer duration;

    private UserDto createdBy;

    private UserDto assignedTrainer;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
