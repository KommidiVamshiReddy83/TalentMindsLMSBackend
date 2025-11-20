package com.hypergrid.lms.service;

import com.hypergrid.lms.dto.CourseRequest;
import com.hypergrid.lms.dto.response.CourseResponse;

import java.util.List;

public interface CourseService  {

    CourseResponse createCourse(CourseRequest courseRequest);

    List<CourseResponse > getAllCourses();

    CourseResponse getCourseById(Long courseId);

    CourseResponse updateCourse(Long courseId,CourseRequest courseRequest);


    void deleteCourse(Long courseId);

     List< CourseResponse>getCourseByTrainer(Long trainerId);

     List< CourseResponse> getCoursesCreatedBy(Long userId);


      CourseResponse assignTrainer(Long courseId,Long trainerId);

    CourseResponse unassignTrainer(Long courseId);


}
