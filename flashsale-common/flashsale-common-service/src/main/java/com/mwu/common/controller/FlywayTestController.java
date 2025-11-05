package com.mwu.common.controller;

import com.mwu.common.FlywayTest.FlywayTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/flyway/test")
public class FlywayTestController {
    @Autowired
    private FlywayTestService flywayTestService;
    @RequestMapping("/hello")
    public String hello() {

        flywayTestService.test();
        return "hello world";
    }
}
