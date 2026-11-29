package com.paytmbiz.copilot.controller;

import com.paytmbiz.copilot.dto.DashboardResponse;
import com.paytmbiz.copilot.dto.Requests;
import com.paytmbiz.copilot.model.CustomerEntity;
import com.paytmbiz.copilot.service.KiranaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final KiranaService kiranaService;

    public CustomerController(KiranaService kiranaService) {
        this.kiranaService = kiranaService;
    }

    @GetMapping
    public List<CustomerEntity> listCustomers() {
        return kiranaService.getDashboard().customers();
    }

    @PostMapping("/{id}/remind")
    public DashboardResponse remindCustomer(
            @PathVariable String id,
            @RequestBody(required = false) Requests.ReminderRequest request) {
        boolean optimisticCollect = request == null || request.optimisticCollect() == null || request.optimisticCollect();
        return kiranaService.sendCustomerReminder(id, optimisticCollect);
    }

    @PostMapping("/remind-overdue")
    public Map<String, Object> remindAllOverdue(
            @RequestBody(required = false) Requests.ReminderRequest request) {
        boolean optimisticCollect = request == null || request.optimisticCollect() == null || request.optimisticCollect();
        return kiranaService.sendAllOverdueReminders(optimisticCollect);
    }
}
