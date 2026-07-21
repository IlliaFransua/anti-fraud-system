package antifraud.transaction;

import antifraud.stolencard.StolenCardRepository;
import antifraud.stolencard.validator.LuhnValidator;
import antifraud.suspiciousip.SuspiciousIpRepository;
import antifraud.transaction.dto.FeedbackRequest;
import antifraud.transaction.dto.TransactionCheckResponse;
import antifraud.transaction.dto.TransactionRequest;
import antifraud.transaction.dto.TransactionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final SuspiciousIpRepository suspiciousIpRepository;

    private final StolenCardRepository stolenCardRepository;

    private final TransactionMapper mapper;

    private final TransactionRepository repository;

    private final LimitRepository limitRepository;

    @Transactional
    public TransactionCheckResponse create(TransactionRequest request) {
        if (!LuhnValidator.isValid(request.number())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        List<String> prohibited = new ArrayList<>();
        List<String> manual = new ArrayList<>();

        Limit limit = limitRepository.findById(1L).orElseThrow();
        if (request.amount() > limit.getMaxManual()) {
            prohibited.add("amount");
        } else if (request.amount() > limit.getMaxAllowed()) {
            manual.add("amount");
        }

        if (suspiciousIpRepository.existsByIp(request.ip())) {
            prohibited.add("ip");
        }
        if (stolenCardRepository.existsByNumber(request.number())) {
            prohibited.add("card-number");
        }

        List<Transaction> history = repository.findAllByNumberAndDateBetween(request.number(), request.date().minusHours(1), request.date());

        Transaction.Region targetRegion = Transaction.Region.valueOf(request.region().name());
        long ipCount = history.stream().map(Transaction::getIp).filter(ip -> !ip.equals(request.ip())).distinct().count();
        long regionCount = history.stream().map(Transaction::getRegion).filter(region -> !region.equals(targetRegion)).distinct().count();

        if (ipCount > 2) {
            prohibited.add("ip-correlation");
        } else if (ipCount == 2) {
            manual.add("ip-correlation");
        }

        if (regionCount > 2) {
            prohibited.add("region-correlation");
        } else if (regionCount == 2) {
            manual.add("region-correlation");
        }

        if (!prohibited.isEmpty()) {
            Collections.sort(prohibited);
            repository.save(mapper.toEntity(request, Transaction.Result.PROHIBITED));
            return new TransactionCheckResponse("PROHIBITED", String.join(", ", prohibited));
        }
        if (!manual.isEmpty()) {
            Collections.sort(manual);
            repository.save(mapper.toEntity(request, Transaction.Result.MANUAL_PROCESSING));
            return new TransactionCheckResponse("MANUAL_PROCESSING", String.join(", ", manual));
        }
        repository.save(mapper.toEntity(request, Transaction.Result.ALLOWED));
        return new TransactionCheckResponse("ALLOWED", "none");
    }

    @Transactional
    public TransactionResponse addFeedback(FeedbackRequest request) {
        var transaction = repository.findById(request.transactionId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (transaction.getFeedback() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        var feedback = Transaction.Feedback.valueOf(request.feedback().name());
        var result = transaction.getResult();

        if (feedback.name().equals(result.name())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY);
        }

        adjustLimits(result, feedback, transaction.getAmount());
        transaction.setFeedback(feedback);
        return mapper.toResponse(transaction);
    }

    public List<TransactionResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(mapper::toResponse).toList();
    }

    public List<TransactionResponse> findByNumber(String number) {
        if (number == null || number.isBlank() || !LuhnValidator.isValid(number)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var transactions = repository.findByNumber(number);
        if (transactions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return transactions.stream().map(mapper::toResponse).toList();
    }

    private void adjustLimits(Transaction.Result result, Transaction.Feedback feedback, long amount) {
        Limit limit = limitRepository.findById(1L).orElseThrow();
        long allowed = limit.getMaxAllowed();
        long manual = limit.getMaxManual();

        switch (result) {
            case ALLOWED -> {
                allowed = down(allowed, amount);
                if (feedback == Transaction.Feedback.PROHIBITED) {
                    manual = down(manual, amount);
                }
            }
            case MANUAL_PROCESSING -> {
                if (feedback == Transaction.Feedback.ALLOWED) {
                    allowed = up(allowed, amount);
                } else {
                    manual = down(manual, amount);
                }
            }
            case PROHIBITED -> {
                manual = up(manual, amount);
                if (feedback == Transaction.Feedback.ALLOWED) {
                    allowed = up(allowed, amount);
                }
            }
        }
        limit.setMaxAllowed(allowed);
        limit.setMaxManual(manual);
        limitRepository.save(limit);
    }

    private long up(long current, long amount) {
        return (long) Math.ceil(0.8 * current + 0.2 * amount);
    }

    private long down(long current, long amount) {
        return (long) Math.ceil(0.8 * current - 0.2 * amount);
    }
}

