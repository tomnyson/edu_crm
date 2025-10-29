package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.persistence.jpa.entity.Installment;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface InstallmentRepository extends CrudRepository<Installment, UUID> {
}
