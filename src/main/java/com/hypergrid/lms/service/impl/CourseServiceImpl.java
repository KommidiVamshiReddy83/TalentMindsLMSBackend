package com.hypergrid.lms.service.impl;

import com.hypergrid.lms.dto.CourseRequest;
import com.hypergrid.lms.dto.UserDto;
import com.hypergrid.lms.dto.response.CourseResponse;
import com.hypergrid.lms.entity.Course;
import com.hypergrid.lms.entity.Role;
import com.hypergrid.lms.entity.User;
import com.hypergrid.lms.exception.ResourceNotFoundException;
import com.hypergrid.lms.repository.CourseRepository;
import com.hypergrid.lms.repository.UserRepository;
import com.hypergrid.lms.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseServiceImpl(CourseRepository courseRepository,
                             UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    // ----------------- HELPER METHODS -----------------

    private User getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with id={}", userId);
                    return new ResourceNotFoundException("User not found with id: " + userId);
                });
    }

    private Course getCourseOrThrow(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.warn("Course not found with id={}", courseId);
                    return new ResourceNotFoundException("Course not found with id: " + courseId);
                });
    }

    private UserDto mapUserToDto(User user) {
        if (user == null) return null;

        return UserDto.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())

                .role(user.getRole().name())
                .build();
    }

    private CourseResponse mapCourseToResponse(Course course) {
        return CourseResponse.builder()
                .courseId(course.getCourseId())
                .title(course.getTitle())
                .description(course.getDescription())
                .duration(course.getDuration())
                .createdBy(mapUserToDto(course.getCreatedBy()))
                .assignedTrainer(mapUserToDto(course.getAssignedTrainer()))
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }

    // ----------------- SERVICE METHODS -----------------

    @Override
    public CourseResponse createCourse(CourseRequest request) {
        log.info("Creating course with title='{}' by userId={}",
                request.getTitle(), request.getCreatedById());

        // 1) Validate creator
        User creator = getUserOrThrow(request.getCreatedById());

        // 2) Validate assigned trainer (if provided)
        User trainer = null;
        if (request.getAssignedTrainerId() != null) {
            trainer = getUserOrThrow(request.getAssignedTrainerId());

            if (trainer.getRole() != Role.TRAINER) {
                log.warn("Cannot assign non-trainer (role={}) as trainer. userId={}",
                        trainer.getRole(), trainer.getUserId());
                throw new IllegalArgumentException("Assigned user is not a TRAINER");
                // later you can replace with BadRequestException
            }
        }

        // 3) Build Course entity
        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .duration(request.getDuration())
                .createdBy(creator)
                .assignedTrainer(trainer)
                .build(); // createdAt & updatedAt set by @PrePersist

        // 4) Save
        Course saved = courseRepository.save(course);
        log.info("Course created successfully id={}", saved.getCourseId());

        // 5) Return response DTO
        return mapCourseToResponse(saved);
    }

    @Override
    public List<CourseResponse> getAllCourses() {
        log.info("Fetching all courses");
        List<Course> courses = courseRepository.findAll();
        return courses.stream()
                .map(this::mapCourseToResponse)
                .toList();
    }

    @Override
    public CourseResponse getCourseById(Long courseId) {
        log.info("Fetching course by id={}", courseId);
        Course course = getCourseOrThrow(courseId);
        return mapCourseToResponse(course);
    }

    @Override
    public CourseResponse updateCourse(Long courseId, CourseRequest request) {
        log.info("Updating course id={}", courseId);

        Course existing = getCourseOrThrow(courseId);

        // Optionally validate/resolve new creator
        User creator = getUserOrThrow(request.getCreatedById());

        User trainer = null;
        if (request.getAssignedTrainerId() != null) {
            trainer = getUserOrThrow(request.getAssignedTrainerId());
            if (trainer.getRole() != Role.TRAINER) {
                log.warn("Cannot assign non-trainer (role={}) as trainer. userId={}",
                        trainer.getRole(), trainer.getUserId());
                throw new IllegalArgumentException("Assigned user is not a TRAINER");
            }
        }

        // Update fields
        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        existing.setDuration(request.getDuration());
        existing.setCreatedBy(creator);
        existing.setAssignedTrainer(trainer);

        Course saved = courseRepository.save(existing);
        log.info("Course updated successfully id={}", saved.getCourseId());

        return mapCourseToResponse(saved);
    }

    @Override
    public void deleteCourse(Long courseId) {
        log.info("Deleting course id={}", courseId);
        Course course = getCourseOrThrow(courseId);
        courseRepository.delete(course);
        log.info("Course deleted id={}", courseId);
    }

    @Override
    public List<CourseResponse> getCourseByTrainer(Long trainerId) {
        log.info("Fetching courses for trainerId={}", trainerId);

        User trainer = getUserOrThrow(trainerId);
        if (trainer.getRole() != Role.TRAINER) {
            log.warn("User id={} is not a TRAINER (role={})", trainerId, trainer.getRole());
            throw new IllegalArgumentException("User is not a TRAINER");
        }

        List<Course> courses = courseRepository.findByAssignedTrainerUserId(trainerId);
        return courses.stream()
                .map(this::mapCourseToResponse)
                .toList();
    }

    @Override
    public List<CourseResponse> getCoursesCreatedBy(Long userId) {
        log.info("Fetching courses created by userId={}", userId);

        getUserOrThrow(userId); // just to validate that user exists

        List<Course> courses = courseRepository.findByCreatedByUserId(userId);
        return courses.stream()
                .map(this::mapCourseToResponse)
                .toList();
    }

    @Override
    public CourseResponse assignTrainer(Long courseId, Long trainerId) {
        log.info("Assigning trainerId={} to courseId={}", trainerId, courseId);

        Course course = getCourseOrThrow(courseId);
        User trainer = getUserOrThrow(trainerId);

        if (trainer.getRole() != Role.TRAINER) {
            log.warn("User id={} is not a TRAINER (role={})", trainerId, trainer.getRole());
            throw new IllegalArgumentException("Assigned user is not a TRAINER");
        }

        course.setAssignedTrainer(trainer);
        Course saved = courseRepository.save(course);

        log.info("Trainer assigned. courseId={}, trainerId={}", courseId, trainerId);

        return mapCourseToResponse(saved);
    }

    @Override
    public CourseResponse unassignTrainer(Long courseId) {
        log.info("Unassigning trainer from courseId={}", courseId);

        Course course = getCourseOrThrow(courseId);
        course.setAssignedTrainer(null);

        Course saved = courseRepository.save(course);

        log.info("Trainer unassigned from courseId={}", courseId);

        return mapCourseToResponse(saved);
    }
}
