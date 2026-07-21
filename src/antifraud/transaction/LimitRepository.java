package antifraud.transaction;

import org.springframework.data.repository.CrudRepository;

public interface LimitRepository extends CrudRepository<Limit, Long> {
}
