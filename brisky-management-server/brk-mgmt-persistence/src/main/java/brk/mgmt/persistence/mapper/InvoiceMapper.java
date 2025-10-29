package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.InvoiceDTO;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.model.admin.InvoiceInformation;
import brk.mgmt.common.intf.model.admin.OrderInformation;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.Package;
import brk.mgmt.persistence.jpa.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.math.BigDecimal;
import java.util.*;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface InvoiceMapper {
    List<InvoiceDTO> toInvoiceDTOList(List<Invoice> invoices);

    @Mapping(target = "studentStatus", source = "invoice.student.status")
    @Mapping(target = "studentName", source = "invoice.student.niceName")
    @Mapping(target = "className", expression = "java(getClassNameFromInvoice(invoice))")
    @Mapping(target = "studentUuid", source = "invoice.student.uuid")
    @Mapping(target = "classUuid", expression = "java(getClassUuidFromInvoice(invoice))")
    @Mapping(target = "itemAmount", expression = "java(getItemAmountFromInvoice(invoice))")
    // These are additional fields, need to be manually set
    @Mapping(target = "updateQuantity", ignore = true)
    @Mapping(target = "creatorName", ignore = true)
    @Mapping(target = "debtNote", ignore = true)
    @Mapping(target = "debtNoteUuid", ignore = true)
    InvoiceDTO toInvoiceDTO(Invoice invoice);

    default String getClassNameFromInvoice(Invoice invoice) {
        Optional<Order> optClassOrder = invoice.getOrders().stream()
                .filter(o -> o.getPackageEntity().getPackageType() == PackageTypeEnum.COURSE)
                .findFirst();
        if (optClassOrder.isPresent()) {
            Class classEntity = optClassOrder.get().getClassEntity();
            return classEntity != null ? classEntity.getClassName() : "";
        }
        return "";
    }

    default UUID getClassUuidFromInvoice(Invoice invoice) {
        Optional<Order> optClassOrder = invoice.getOrders().stream()
                .filter(o -> o.getPackageEntity().getPackageType() == PackageTypeEnum.COURSE)
                .findFirst();
        if (optClassOrder.isPresent()) {
            Class classEntity = optClassOrder.get().getClassEntity();
            return classEntity != null ? classEntity.getUuid() : null;
        }
        return null;
    }

    default BigDecimal getItemAmountFromInvoice(Invoice invoice) {
        return invoice.getOrders().stream()
                .filter(o -> o.getPackageEntity().getPackageType() == PackageTypeEnum.ITEM)
                .map(o -> o.getPackageEntity().getTotalPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    default InvoiceInformation toInvoiceDetails(Invoice invoice,
                                                StudentClassHistory history,
                                                UserMapper userMapper,
                                                StudentMapper studentMapper,
                                                ClassMapper classMapper,
                                                PackageMapper packageMapper,
                                                InstallmentMapper installmentMapper) {
        InvoiceInformation invoiceInformation = new InvoiceInformation();
        invoiceInformation.setBranchUuid(invoice.getDesBranchUuid());
        invoiceInformation.setStudentUuid(invoice.getStudentUuid());
        invoiceInformation.setCreatorUuid(invoice.getCreatorUuid());
        invoiceInformation.setParentUuid(invoice.getSrcParentUuid());
        invoiceInformation.setContractId(invoice.getInvoiceId());
        invoiceInformation.setContractType(invoice.getContractType());
        invoiceInformation.setDiscount(invoice.getDiscountAmount());
        invoiceInformation.setPaidAmount(invoice.getPaidAmount());
        invoiceInformation.setPaidDate(invoice.getPaidDate());
        invoiceInformation.setCreationDate(invoice.getCreationDate());
        invoiceInformation.setPaymentMethod(invoice.getPaymentMethod());
        invoiceInformation.setTotalAmount(invoice.getTotalAmount());
        invoiceInformation.setStatus(invoice.getStatus());
        invoiceInformation.setStudentValue(studentMapper.toStudentDTO(invoice.getStudent()));
        if (invoice.getCreator() != null) {
            invoiceInformation.setCreatorValue(userMapper.toUserDTO(invoice.getCreator()));
        }

        invoiceInformation.setOrders(getOrderInformationList(invoice, history, classMapper, packageMapper));
        invoiceInformation.setInstallments(installmentMapper.toInstallmentDTOList(invoice.getInstallments().stream()
                .sorted(Comparator.comparing(Installment::getCreatedAt).reversed())
                .toList()));

        return invoiceInformation;
    }

    private List<OrderInformation> getOrderInformationList(Invoice invoice, StudentClassHistory history, ClassMapper classMapper
            , PackageMapper packageMapper) {
        List<OrderInformation> orderList = new ArrayList<>();
        for (Order order : invoice.getOrders()) {
            Package packageEntity = order.getPackageEntity();
            BigDecimal orderDiscount = Optional.ofNullable(order.getDiscountAmount()).orElse(new BigDecimal(0));
            BigDecimal totalAmount =
                    packageEntity.getSinglePrice().multiply(BigDecimal.valueOf(packageEntity.getQuantity()));
            OrderInformation orderInformation = new OrderInformation();
            orderInformation.setTotalAmount(totalAmount);
            orderInformation.setDiscount(orderDiscount);
            orderInformation.setPayAmount(totalAmount.subtract(orderDiscount));
            orderInformation.setClassUuid(order.getClassUuid());
            orderInformation.setClassValue(classMapper.toClassDTO(order.getClassEntity()));
            orderInformation.setPackageUuid(order.getPackageUuid());
            orderInformation.setPackageValue(packageMapper.toPackageDTO(order.getPackageEntity()));
            // get start and end date in case of course order
            if (order.getClassUuid() != null && history != null) {
                orderInformation.setStartDate(history.getStartDate());
                orderInformation.setEndDate(history.getEndDate());
            }
            orderList.add(orderInformation);
        }
        return orderList;
    }
}
