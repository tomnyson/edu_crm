package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.model.admin.InvoiceInformation;
import brk.mgmt.common.intf.model.admin.statistics.*;
import brk.mgmt.common.intf.dto.StudentDTO;

import java.util.List;
import java.util.UUID;

public interface AdminStatisticsAdapter {
    List<StudentDTO> findStudentsBy(UUID branchId, StudentStatRequest studentStatRequest);

    List<InvoiceInformation> findCompletedPaymentsBy(UUID branchId, RevenueStatRequest revenueStatRequest);

    List<ClassReportInformation> getClassReports(UUID branchId, ClassReportSearchCriteria criteria);

    List<InvoiceReportInformation> getInvoiceReports(UUID branchId, UUID classUuid);

    List<ActualClassRevenueInformation> getActualRevenueStatistics(UUID branchId, Integer month, Integer year);

    ClassReportDetails getClassReportDetails(UUID branchId,
                                             UUID classUuid,
                                             ClassReportSearchCriteria criteria);

    List<ClassFinancialReportInformation> getFinanceReports(UUID branchId,
                                                            FinanceReportSearchCriteria financeReportSearchCriteria);

    List<FinancialSummary> getFinancialSummary(UUID branchId, UUID classUuid);
}
