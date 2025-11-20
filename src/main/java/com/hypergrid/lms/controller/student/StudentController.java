package com.hypergrid.lms.controller.student;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/student")
public class StudentController {
    @GetMapping("dashboard")

    public  String studentDashboard()
    {
        return "Student dashboard - only who gets logged in with role=student";
    }
}
