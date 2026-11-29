package com.paytmbiz.copilot.controller;

import com.paytmbiz.copilot.dto.DashboardResponse;
import com.paytmbiz.copilot.dto.Requests;
import com.paytmbiz.copilot.model.UdharEntryEntity;
import com.paytmbiz.copilot.service.KiranaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UdharController {

    private final KiranaService kiranaService;

    public UdharController(KiranaService kiranaService) {
        this.kiranaService = kiranaService;
    }

    @GetMapping("/udhar")
    public List<UdharEntryEntity> listUdhar() {
        return kiranaService.getDashboard().khataEntries();
    }

    @PostMapping("/udhar")
    @ResponseStatus(HttpStatus.CREATED)
    public DashboardResponse addUdhar(@RequestBody Requests.NewUdharRequest request) {
        return kiranaService.addUdhar(request);
    }

    @PostMapping("/udhar/{id}/repayments")
    @ResponseStatus(HttpStatus.CREATED)
    public DashboardResponse recordRepayment(
            @PathVariable String id,
            @RequestBody Requests.RepaymentRequest request) {
        return kiranaService.recordRepayment(id, request.amount(), request.mode());
    }

    @PostMapping("/voice-transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public DashboardResponse applyVoiceTransaction(@RequestBody Requests.VoiceTransactionRequest request) {
        return kiranaService.applyVoiceTransaction(request);
    }
}
