package com.hypergrid.lms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CourseRequest {
    //This DTO will contain the fields the user needs to submit when creating or updating a course.

@NotBlank(message = "Title is Mandatory")
@Size(max = 255,message = "Title cannot exceed 255 charactors")
    private String title;
@NotBlank(message = "Description is mandatory")
    private String description;
@NotNull(message = "Duration is mandatory")
@Min(value = 1,message = "Duration must be atleat 1 minute")
    private Integer duration;
@NotNull(message = "Creator ID is mandatory")
    private Long createdById; // The ID of the User creating the course
//we may have courses that not assinged to anyone yet

    private Long assignedTrainerId;
}
