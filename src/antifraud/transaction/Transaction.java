package antifraud.transaction;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
public class Transaction {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull
    @Positive
    private Long amount;

    @NotBlank
    @Pattern(regexp = "^(([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])\\.){3}([0-9]|[1-9][0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])$")
    private String ip;

    @NotBlank
    private String number;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Region region;

    @NotNull
    private LocalDateTime date;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Result result;

    @Enumerated(EnumType.STRING)
    private Feedback feedback;


    public enum Region {
        EAP, ECA, HIC, LAC, MENA, SA, SSA
    }

    public enum Result {
        ALLOWED, MANUAL_PROCESSING, PROHIBITED
    }

    public enum Feedback {
        ALLOWED, MANUAL_PROCESSING, PROHIBITED
    }

}
