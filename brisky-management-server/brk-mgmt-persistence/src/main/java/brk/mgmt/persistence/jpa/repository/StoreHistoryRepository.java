package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.persistence.jpa.entity.StoreHistory;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface StoreHistoryRepository extends CrudRepository<StoreHistory, UUID> {
}
