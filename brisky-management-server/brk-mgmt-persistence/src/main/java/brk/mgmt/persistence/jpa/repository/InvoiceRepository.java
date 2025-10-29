package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.invoices.InvoiceStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.persistence.jpa.entity.Invoice;
import brk.mgmt.persistence.jpa.entity.Invoice_;
import brk.mgmt.persistence.jpa.entity.Order;
import brk.mgmt.persistence.jpa.entity.Order_;
import brk.mgmt.persistence.jpa.entity.Package;
import brk.mgmt.persistence.jpa.entity.Package_;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface InvoiceRepository extends CrudRepository<Invoice, UUID>, JpaSpecificationExecutor<Invoice> {
    static Specification<Invoice> withBranchUuid(@Nullable UUID branchUuid) {
        if (branchUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Invoice_.desBranchUuid), branchUuid);
    }

    static Specification<Invoice> withStudentUuid(@Nullable UUID studentUuid) {
        if (studentUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Invoice_.studentUuid), studentUuid);
    }

    static Specification<Invoice> withCreatedBy(@Nullable UUID createdBy) {
        if (createdBy == null) {
            return null;
        }
        final String createdValue = JPACriteriaUtil.toLikeValue(createdBy.toString()).toLowerCase();
        return (root, cq, cb) -> cb.like(cb.lower(root.get(Invoice_.createdBy)), createdValue);
    }

    static Specification<Invoice> withStartDate(@Nullable Date startDate) {
        if (startDate == null) {
            return null;
        }
        return (root, cq, cb) -> cb.greaterThanOrEqualTo(root.get(Invoice_.creationDate), startDate);
    }

    static Specification<Invoice> withEndDate(@Nullable Date endDate) {
        if (endDate == null) {
            return null;
        }
        return (root, cq, cb) -> cb.lessThanOrEqualTo(root.get(Invoice_.creationDate), endDate);
    }

    static Specification<Invoice> withPaymentContractType(@Nullable PaymentContractTypeEnum paymentContractType) {
        if (paymentContractType == null) {
            return null;
        }
        return (root, cq, cb) -> {
            if (paymentContractType != PaymentContractTypeEnum.ITEM) {
                return cb.equal(root.get(Invoice_.contractType), paymentContractType);
            } else {
                Join<Invoice, Order> invoiceOrderJoin = root.join("orders");
                Path<Package> rPackage = invoiceOrderJoin.get(Order_.packageEntity);
                return cb.or(
                        cb.equal(root.get(Invoice_.contractType), PaymentContractTypeEnum.ITEM),
                        cb.equal(rPackage.get(Package_.packageType), PackageTypeEnum.ITEM)
                );
            }
        };
    }

    static Specification<Invoice> withInvoiceStatus(@Nullable InvoiceStatusEnum status) {
        if (status == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Invoice_.status), status);
    }

    List<Invoice> findAllByDesBranchUuidAndStatusNotAndCreationDateBetween(UUID branchId,
                                                                           InvoiceStatusEnum excludedStatus,
                                                                           Date from,
                                                                           Date to);

    List<Invoice> findAllByStudentUuidOrderByCreationDateDesc(UUID studentUuid);

    @Query("select i from Invoice i inner join i.orders o where i.studentUuid = :studentUuid and o.classUuid = :classUuid" +
            " order by i.creationDate desc, i.createdAt desc limit 1")
    List<Invoice> findInvoicesByStudentUuidAndClassUuidOrderByCreationTimeDesc(@Param("studentUuid") UUID studentUuid, @Param("classUuid") UUID classUuid);

    @Query("select i from Invoice i inner join i.orders o where i.studentUuid in :studentUuids " +
            "and o.classUuid = :classUuid order by i.creationDate desc, i.createdAt desc")
    List<Invoice> findInvoicesByStudentUuidInAndClassUuidOrderByCreationTimeDesc(@Param("studentUuids") List<UUID> studentUuids, @Param("classUuid") UUID classUuid);
}
