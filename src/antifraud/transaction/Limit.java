package antifraud.transaction;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "limits")
@Getter
@Setter
public class Limit {

    @Id
    private Long id = 1L;

    private Long maxAllowed = 200L;

    private Long maxManual = 1500L;
}
