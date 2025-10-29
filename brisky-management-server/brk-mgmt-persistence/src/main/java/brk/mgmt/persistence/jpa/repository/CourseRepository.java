package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.persistence.jpa.entity.Course;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface CourseRepository extends CrudRepository<Course, UUID> {
    List<Course> findAllByBranchUuid(UUID branchUuid);
}
