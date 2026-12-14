package com.devconnect.DevConnect.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public String getHealth() {
        return "SpringBoot Application running Healthy";
    }

    @GetMapping("/api/v1/status")
    public Map<String, Object> getStatus() {
        Map<String, Object> map = new HashMap<>();
        map.put("status", "OK");
        map.put("Service", "DevConnectB");
        map.put("version", "1.0.0");
        map.put("timestamp", LocalDateTime.now().toString());

        return map;
    }

}
