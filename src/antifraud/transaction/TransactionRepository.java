package antifraud.transaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findAllByNumberAndDateBetween(String number, LocalDateTime start, LocalDateTime end);

    List<Transaction> findByNumber(String number);
}
