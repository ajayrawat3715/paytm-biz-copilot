package com.paytmbiz.copilot.dto;

import com.paytmbiz.copilot.model.CustomerEntity;
import com.paytmbiz.copilot.model.InventoryItemEntity;
import com.paytmbiz.copilot.model.UdharEntryEntity;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
        Map<String, Object> shop,
        List<CustomerEntity> customers,
        List<InventoryItemEntity> inventory,
        List<UdharEntryEntity> khataEntries,
        Map<String, Boolean> activeCampaigns,
        boolean autopilotCompleted,
        TotalsDto totals
) {}
