package com.hypergrid.lms.controller.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/common")
public class CommonController {


    @GetMapping("/hello")

    public String helloAll(){
        return "Hello from common endpoint - any logged in user ";
    }

}
