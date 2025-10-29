package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.invoices.PackageStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.persistence.jpa.entity.Package;
import brk.mgmt.persistence.jpa.entity.Package_;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.lang.Nullable;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface PackageRepository extends CrudRepository<Package, UUID>, JpaSpecificationExecutor<Package> {
    static Specification<Package> withBranchUuid(UUID branchUuid) {
        return (root, cq, cb) -> cb.equal(root.get(Package_.branchUuid), branchUuid);
    }

    static Specification<Package> withStatus(@Nullable PackageStatusEnum status) {
        if (status == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Package_.status), status);
    }

    static Specification<Package> withTypes(@Nullable List<PackageTypeEnum> types) {
        if (types == null) {
            return null;
        }
        return (root, cq, cb) -> root.get(Package_.packageType).in(types);
    }

    Package findFirstByBranchUuidAndPackageName(UUID branchUuid, String packageName);

    List<Package> findAllByPackageNameInAndPackageType(Set<String> packagenameSet, PackageTypeEnum packageType);
}
