package antifraud.suspiciousip;

import antifraud.suspiciousip.dto.SuspiciousIpRequest;
import antifraud.suspiciousip.dto.SuspiciousIpResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SuspiciousIpService {

    private final SuspiciousIpRepository repository;

    @Transactional
    public SuspiciousIpResponse create(SuspiciousIpRequest request) {
        if (repository.existsByIp(request.ip())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        SuspiciousIp suspiciousIp = new SuspiciousIp();
        suspiciousIp.setIp(request.ip());
        repository.save(suspiciousIp);
        return new SuspiciousIpResponse(suspiciousIp.getId(), suspiciousIp.getIp());
    }

    @Transactional
    public void deleteByIp(String ip) {
        SuspiciousIp suspiciousIp = getByIp(ip);
        repository.delete(suspiciousIp);
    }

    public List<SuspiciousIpResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(suspiciousIp ->
                        new SuspiciousIpResponse(suspiciousIp.getId(), suspiciousIp.getIp())).toList();
    }
    
    private SuspiciousIp getByIp(String ip) {
        return repository.findByIp(ip).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
