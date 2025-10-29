package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.persistence.jpa.entity.Branch;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface BranchRepository extends CrudRepository<Branch, UUID> {
    Branch findFirstByBranchName(String branchName);
}
