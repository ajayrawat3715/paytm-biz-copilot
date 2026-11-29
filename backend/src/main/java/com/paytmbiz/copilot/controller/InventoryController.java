package com.paytmbiz.copilot.controller;

import com.paytmbiz.copilot.dto.DashboardResponse;
import com.paytmbiz.copilot.dto.Requests;
import com.paytmbiz.copilot.model.InventoryItemEntity;
import com.paytmbiz.copilot.service.KiranaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final KiranaService kiranaService;

    public InventoryController(KiranaService kiranaService) {
        this.kiranaService = kiranaService;
    }

    @GetMapping
    public List<InventoryItemEntity> listInventory() {
        return kiranaService.getDashboard().inventory();
    }

    @PostMapping("/{id}/restock")
    public DashboardResponse restockItem(
            @PathVariable String id,
            @RequestBody(required = false) Requests.RestockRequest request) {
        Integer qty = request != null ? request.quantity() : null;
        return kiranaService.restockInventory(id, qty);
    }
}
