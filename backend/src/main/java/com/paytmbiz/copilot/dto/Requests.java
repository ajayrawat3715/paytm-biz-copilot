package com.paytmbiz.copilot.dto;

public final class Requests {
    private Requests() {}

    public record NewUdharRequest(
            String customer,
            String phone,
            String items,
            double amount,
            Integer dueDays,
            String dueOn
    ) {}

    public record RepaymentRequest(
            double amount,
            String mode
    ) {}

    public record VoiceTransactionRequest(
            String customer,
            String items,
            double amount,
            String type
    ) {}

    public record RestockRequest(
            Integer quantity
    ) {}

    public record ReminderRequest(
            Boolean optimisticCollect
    ) {}

    public record ChatRequest(
            String query,
            String lang,
            String shopContext
    ) {}

    public record SuggestedAction(
            String label,
            String type
    ) {}

    public record ChatResponseDto(
            String text,
            SuggestedAction suggestedAction
    ) {}
}
