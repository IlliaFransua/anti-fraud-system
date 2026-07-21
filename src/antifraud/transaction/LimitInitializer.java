package antifraud.transaction;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LimitInitializer implements CommandLineRunner {

    private final LimitRepository repository;
    
    @Override
    public void run(String... args) throws Exception {
        if (repository.findById(1L).isEmpty()) {
            Limit limit = new Limit();
            repository.save(limit);
        }
    }
}
