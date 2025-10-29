package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.persistence.jpa.entity.Order;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Set;
import java.util.UUID;

public interface OrderRepository extends CrudRepository<Order, UUID> {
    @Query("select distinct(o.classUuid) from Order o where o.invoice.studentUuid = :studentUuid " +
            " and o.classUuid is not null")
    Set<UUID> findClassUuidsByStudentUuid(@Param("studentUuid") UUID studentUuid);
}
