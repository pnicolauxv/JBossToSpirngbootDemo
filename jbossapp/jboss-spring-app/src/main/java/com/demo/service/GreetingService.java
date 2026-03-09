package com.demo.service;

import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    public String getMessage() {
        return "Hello from Spring running on JBoss EAP 8!";
    }
}