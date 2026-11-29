package com.paytmbiz.copilot.controller;

import com.paytmbiz.copilot.dto.DashboardResponse;
import com.paytmbiz.copilot.service.KiranaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final KiranaService kiranaService;

    public DashboardController(KiranaService kiranaService) {
        this.kiranaService = kiranaService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return kiranaService.getDashboard();
    }

    @PostMapping("/state/reset")
    public DashboardResponse resetState() {
        return kiranaService.resetState();
    }
}
