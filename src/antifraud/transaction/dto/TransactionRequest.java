package antifraud.transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record TransactionRequest(@NotNull @Positive Long amount,
                                 @NotBlank @Pattern(regexp = "^(([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\.){3}([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])$") String ip,
                                 @NotBlank String number, @NotNull Region region, @NotNull LocalDateTime date) {

    public enum Region {
        EAP, ECA, HIC, LAC, MENA, SA, SSA
    }
}
