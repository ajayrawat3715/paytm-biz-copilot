package com.paytmbiz.copilot.dto;

import java.util.Map;

public record TotalsDto(
        double outstanding,
        int openCount,
        double overdueAmount,
        int overdueCount,
        double udharCollectedToday,
        double collectedCash,
        double collectedPaytm,
        double cashSales,
        double expenses,
        double netDaily,
        int totalStockoutItems,
        double estimatedStockLoss,
        double lentTotal,
        double repaidTotal
) {
    public static Map<String, Object> shopInfo() {
        return Map.of(
                "name", "Annapurna Kirana",
                "area", "Goripur, Patna",
                "owner", "Ramesh",
                "initial", "A"
        );
    }
}
