package antifraud.transaction.dto;

import java.time.LocalDateTime;

public record TransactionResponse(Long transactionId, Long amount, String ip,
                                  String number, String region,
                                  LocalDateTime date, String result, String feedback) {
}
