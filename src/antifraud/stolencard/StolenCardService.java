package antifraud.stolencard;

import antifraud.stolencard.dto.StolenCardRequest;
import antifraud.stolencard.dto.StolenCardResponse;
import antifraud.stolencard.validator.LuhnValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StolenCardService {

    private final StolenCardRepository repository;

    private final StolenCardMapper mapper;

    @Transactional
    public StolenCardResponse create(StolenCardRequest request) {
        if (!LuhnValidator.isValid(request.number())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (repository.existsByNumber(request.number())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        StolenCard stolenCard = new StolenCard();
        stolenCard.setNumber(request.number());
        repository.save(stolenCard);
        return mapper.toResponse(stolenCard);
    }

    @Transactional
    public void delete(String number) {
        if (!LuhnValidator.isValid(number)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        StolenCard stolenCard = getByNumber(number);
        repository.delete(stolenCard);
    }

    private StolenCard getByNumber(String number) {
        return repository.findByNumber(number).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<StolenCardResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(mapper::toResponse).toList();
    }
}
