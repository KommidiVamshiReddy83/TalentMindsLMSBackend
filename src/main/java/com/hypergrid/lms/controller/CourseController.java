package com.hypergrid.lms.controller;

import com.hypergrid.lms.dto.CourseRequest;
import com.hypergrid.lms.dto.response.CourseResponse;
import com.hypergrid.lms.service.CourseService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final Logger log = LoggerFactory.getLogger(CourseController.class);
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // 1️ Create Course (ADMIN + TRAINER)
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CourseRequest request) {
        log.info("Course Create Request: title={}, createdById={}, assignedTrainerId={}",
                request.getTitle(), request.getCreatedById(), request.getAssignedTrainerId());
        return ResponseEntity.ok(courseService.createCourse(request));
    }

    // 2️ Get All Courses (PUBLIC)
    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        log.info("Fetching ALL courses");
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    // 3️ Get Course By ID (PUBLIC)
    @GetMapping("/{courseId}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long courseId) {
        log.info("Fetching course id={}", courseId);
        return ResponseEntity.ok(courseService.getCourseById(courseId));
    }

    // 4️ Update Course (ADMIN + TRAINER)
    @PutMapping("/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseRequest request) {
        log.info("Updating course id={} with title={}", courseId, request.getTitle());
        return ResponseEntity.ok(courseService.updateCourse(courseId, request));
    }

    // 5️ Delete Course (ADMIN only)
    @DeleteMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteCourse(@PathVariable Long courseId) {
        log.warn("Request to DELETE course id={}", courseId);
        courseService.deleteCourse(courseId);
        return ResponseEntity.ok("Course deleted successfully");
    }

    // 6️ Get Courses Assigned to Trainer (ADMIN + TRAINER)
    @GetMapping("/trainer/{trainerId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<CourseResponse>> getCourseByTrainer(@PathVariable Long trainerId) {
        log.info("Fetching courses assigned to trainerId={}", trainerId);
        return ResponseEntity.ok(courseService.getCourseByTrainer(trainerId));
    }

    // 7⃣ Get Courses Created By User (ADMIN + TRAINER)
    @GetMapping("/createdBy/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<CourseResponse>> getCoursesCreatedBy(@PathVariable Long userId) {
        log.info("Fetching courses createdBy userId={}", userId);
        return ResponseEntity.ok(courseService.getCoursesCreatedBy(userId));
    }

    // 8️ Assign Trainer to Course (ADMIN only)
    @PutMapping("/{courseId}/assign/{trainerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> assignTrainer(
            @PathVariable Long courseId,
            @PathVariable Long trainerId) {
        log.info("Assign request: trainerId={} to courseId={}", trainerId, courseId);
        return ResponseEntity.ok(courseService.assignTrainer(courseId, trainerId));
    }

    // 9️ Unassign Trainer from Course (ADMIN only)
    @PutMapping("/{courseId}/unassign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> unassignTrainer(@PathVariable Long courseId) {
        log.info("Unassign trainer from courseId={}", courseId);
        return ResponseEntity.ok(courseService.unassignTrainer(courseId));
    }
}
