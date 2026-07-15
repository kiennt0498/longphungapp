package com.example.longphungapp.controller;

import com.example.longphungapp.service.SetTimeSendDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test")
public class TestController {
    private final SetTimeSendDataService service;
    @GetMapping
    public String test() {
        LocalDateTime start =
                LocalDateTime.of(
                        2026, 5, 19,
                        9, 51, 31
                );

        LocalDateTime end =
                LocalDateTime.of(
                        2026, 5, 19,
                        10, 31, 36
                );
//        service.sendChamCong(start, end);
        return "OK";
    }
}
