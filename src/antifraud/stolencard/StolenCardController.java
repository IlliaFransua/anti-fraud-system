package antifraud.stolencard;

import antifraud.stolencard.dto.StolenCardRequest;
import antifraud.stolencard.dto.StolenCardResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class StolenCardController {

    private final StolenCardService service;

    @PostMapping("/api/antifraud/stolencard")
    public StolenCardResponse create(@RequestBody @Valid StolenCardRequest request) {
        return service.create(request);
    }

    @DeleteMapping("/api/antifraud/stolencard/{number}")
    public Map<String, String> delete(@PathVariable String number) {
        service.delete(number);
        return Map.of("status", "Card %s successfully removed!".formatted(number));
    }

    @GetMapping("/api/antifraud/stolencard")
    public List<StolenCardResponse> findAll() {
        return service.findAll();
    }

}
