package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.persistence.jpa.entity.Classroom;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface ClassroomRepository extends CrudRepository<Classroom, UUID> {
    List<Classroom> findAllByBranchUuid(UUID branchUuid);

    Classroom findFirstByBranchUuidAndClassroomName(UUID branchUuid, String classroomName);
}
