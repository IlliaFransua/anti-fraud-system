package antifraud.stolencard.dto;

import jakarta.validation.constraints.NotBlank;

public record StolenCardRequest(@NotBlank String number) {
}
