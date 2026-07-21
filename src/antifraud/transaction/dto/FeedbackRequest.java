package antifraud.transaction.dto;

import jakarta.validation.constraints.NotNull;

public record FeedbackRequest(@NotNull Long transactionId, @NotNull Feedback feedback) {

    public enum Feedback {
        ALLOWED, MANUAL_PROCESSING, PROHIBITED;
    }
}
