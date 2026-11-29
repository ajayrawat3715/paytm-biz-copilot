package com.paytmbiz.copilot.controller;

import com.paytmbiz.copilot.dto.DashboardResponse;
import com.paytmbiz.copilot.service.KiranaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class CampaignController {

    private final KiranaService kiranaService;

    public CampaignController(KiranaService kiranaService) {
        this.kiranaService = kiranaService;
    }

    @GetMapping("/campaigns")
    public Map<String, Boolean> listCampaigns() {
        return kiranaService.getDashboard().activeCampaigns();
    }

    @PostMapping("/campaigns/{id}/launch")
    public DashboardResponse launchCampaign(@PathVariable String id) {
        return kiranaService.launchCampaign(id);
    }

    @PostMapping("/autopilot/approve")
    public DashboardResponse approveAutopilot() {
        return kiranaService.approveAutopilotActions();
    }
}
