package brk.mgmt.service.services.admin;

import brk.mgmt.common.intf.adapter.AdminStatisticsAdapter;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.model.admin.InvoiceInformation;
import brk.mgmt.common.intf.model.admin.OrderInformation;
import brk.mgmt.common.intf.model.admin.statistics.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminStatisticsService {
    AdminStatisticsAdapter adminStatisticsAdapter;

    public StudentStatResponse getStudentStats(UUID branchId, StudentStatRequest request) {
        StudentStatResponse response = new StudentStatResponse();
        response.setFrom(request.getFrom());
        response.setTo(request.getTo());
        List<StudentDTO> studentDTOList = adminStatisticsAdapter.findStudentsBy(branchId, request);

        List<StudentStatResponse.StudentStat> statistics = response.getStudentStats();
        request.getStudentStatuses().stream().map(status -> {
                    long totalStudents = studentDTOList.stream()
                            .filter(x -> x.getStatus() == status).count();
                    return new StudentStatResponse.StudentStat(status, totalStudents);
                })
                .forEach(statistics::add);
        if (request.isCountTotal()) {
            response.setTotalCount((long) studentDTOList.size());
        }
        return response;
    }

    public List<RevenueStatResponse> getRevenueStats(UUID branchId, RevenueStatRequest request) {
        List<RevenueStatResponse> response = new ArrayList<>();

        List<InvoiceInformation> invoiceInformation = adminStatisticsAdapter.findCompletedPaymentsBy(branchId, request);
        for (Integer month : this.getMonths(request.getFrom(), request.getTo())) {
            Map<PaymentContractTypeEnum, List<InvoiceInformation>> invoicesByType = this.getInvoicesByType(month, invoiceInformation);
            List<RevenueStatResponse.Statistics> statistics = new ArrayList<>();
            invoicesByType.forEach((contractType, invoices) -> {
                statistics.add(new RevenueStatResponse.Statistics(contractType,
                        invoices.stream()
                                .map(i -> i.getTotalAmount().subtract(i.getDiscount()))
                                .reduce(new BigDecimal(0), BigDecimal::add),
                        invoices.stream()
                                .map(InvoiceInformation::getOrders)
                                .flatMap(Collection::stream)
                                .filter(o -> o.getPackageValue().getPackageType() == PackageTypeEnum.ITEM)
                                .map(OrderInformation::getTotalAmount)
                                .reduce(new BigDecimal(0), BigDecimal::add),
                        null));
            });
            response.add(RevenueStatResponse.builder()
                    .month(month)
                    .statistics(statistics)
                    .build());
        }

        return response;
    }

    public List<ActualClassRevenueInformation> getActualRevenueStatistics(UUID branchId, Integer month, Integer year) {
        return adminStatisticsAdapter.getActualRevenueStatistics(branchId, month, year);
    }


    private Map<PaymentContractTypeEnum, List<InvoiceInformation>> getInvoicesByType(Integer month,
                                                                                     List<InvoiceInformation> invoices) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        cal.setTimeZone(TimeZone.getTimeZone(DefaultConstant.DEFAULT_ICT_ZONE));
        List<InvoiceInformation> invoicesInMonth = invoices.stream()
                .filter(i -> {
                    cal.setTime(i.getCreationDate());
                    return cal.get(Calendar.MONTH) == month;
                })
                .toList();
        return invoicesInMonth.stream()
                .collect(Collectors.groupingBy(
                        InvoiceInformation::getContractType,
                        Collectors.mapping(x -> x, Collectors.toList())
                ));
    }

    private List<Integer> getMonths(Date from, Date to) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        cal.setTimeZone(TimeZone.getTimeZone(DefaultConstant.DEFAULT_ICT_ZONE));
        cal.setTime(from);
        int startMonth = cal.get(Calendar.MONTH);
        cal.setTime(to);
        int endMonth = cal.get(Calendar.MONTH);
        List<Integer> months = new ArrayList<>();
        for (int i = startMonth; i <= endMonth; i++) {
            months.add(i);
        }
        return months;
    }

    public List<ClassReportInformation> getClassReports(UUID branchId, ClassReportSearchCriteria classReportSearchCriteria) {
        return adminStatisticsAdapter.getClassReports(branchId, classReportSearchCriteria);
    }

    public List<InvoiceReportInformation> getInvoiceReports(UUID branchId, UUID classUuid) {
        return adminStatisticsAdapter.getInvoiceReports(branchId, classUuid);
    }

    public ClassReportDetails getClassReportDetails(UUID branchId,
                                                    UUID classUuid,
                                                    ClassReportSearchCriteria classReportSearchCriteria) {
        return adminStatisticsAdapter.getClassReportDetails(branchId, classUuid, classReportSearchCriteria);
    }

    public List<ClassFinancialReportInformation> getFinanceReports(UUID branchId,
                                                                   FinanceReportSearchCriteria financeReportSearchCriteria) {
        return adminStatisticsAdapter.getFinanceReports(branchId, financeReportSearchCriteria);
    }

    public List<FinancialSummary> getFinancialSummary(UUID branchId,
                                                      UUID classUuid) {
        return adminStatisticsAdapter.getFinancialSummary(branchId, classUuid);
    }

}
