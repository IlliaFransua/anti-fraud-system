package antifraud.transaction;

import antifraud.transaction.dto.FeedbackRequest;
import antifraud.transaction.dto.TransactionCheckResponse;
import antifraud.transaction.dto.TransactionRequest;
import antifraud.transaction.dto.TransactionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping("/api/antifraud/transaction")
    public TransactionCheckResponse create(@RequestBody @Valid TransactionRequest request) {
        return service.create(request);
    }

    @PutMapping("/api/antifraud/transaction")
    public TransactionResponse addFeedback(@RequestBody @Valid FeedbackRequest request) {
        return service.addFeedback(request);
    }

    @GetMapping("/api/antifraud/history")
    public List<TransactionResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/api/antifraud/history/{number}")
    public List<TransactionResponse> findByNumber(@PathVariable String number) {
        return service.findByNumber(number);
    }
}
