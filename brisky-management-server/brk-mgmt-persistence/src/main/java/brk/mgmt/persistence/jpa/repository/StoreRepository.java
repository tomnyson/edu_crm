package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.persistence.jpa.entity.Store;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoreRepository extends CrudRepository<Store, UUID> {
    @Query("select s from Store s where s.packageEntity.branchUuid = :branchUuid")
    List<Store> findAllByBranchUuid(@Param("branchUuid") UUID branchUuid);

    Store findFirstByPackageUuid(UUID packageUuid);

    @Query("select s from Store s where s.packageEntity.packageName = :packageName and s.packageEntity.branchUuid = " +
            ":branchUuid")
    Optional<Store> findFirstByPackageNameAndBranchUuid(@Param("packageName") String packageName,
                                                        @Param("branchUuid") UUID branchUuid);
}
