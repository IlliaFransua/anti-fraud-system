package antifraud.suspiciousip;

import antifraud.suspiciousip.dto.SuspiciousIpRequest;
import antifraud.suspiciousip.dto.SuspiciousIpResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequiredArgsConstructor
public class SuspiciousIpController {

    private static final Pattern ipv4 = Pattern.compile("^((25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)$");
    private final SuspiciousIpService service;

    @PostMapping("/api/antifraud/suspicious-ip")
    public SuspiciousIpResponse create(@RequestBody @Valid SuspiciousIpRequest request) {
        return service.create(request);
    }

    @DeleteMapping("/api/antifraud/suspicious-ip/{ip}")
    public Map<String, String> delete(@PathVariable String ip) {
        if (!ipv4.matcher(ip).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        service.deleteByIp(ip);
        return Map.of("status", "IP %s successfully removed!".formatted(ip));
    }

    @GetMapping("/api/antifraud/suspicious-ip")
    public List<SuspiciousIpResponse> findAll() {
        return service.findAll();
    }
}
