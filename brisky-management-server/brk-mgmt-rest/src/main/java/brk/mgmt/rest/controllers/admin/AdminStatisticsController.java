package brk.mgmt.rest.controllers.admin;

import brk.mgmt.common.intf.model.admin.statistics.ActualClassRevenueInformation;
import brk.mgmt.common.intf.model.admin.statistics.ClassFinancialReportInformation;
import brk.mgmt.common.intf.model.admin.statistics.ClassReportDetails;
import brk.mgmt.common.intf.model.admin.statistics.ClassReportInformation;
import brk.mgmt.common.intf.model.admin.statistics.ClassReportSearchCriteria;
import brk.mgmt.common.intf.model.admin.statistics.FinanceReportSearchCriteria;
import brk.mgmt.common.intf.model.admin.statistics.FinancialSummary;
import brk.mgmt.common.intf.model.admin.statistics.InvoiceReportInformation;
import brk.mgmt.common.intf.model.admin.statistics.RevenueStatRequest;
import brk.mgmt.common.intf.model.admin.statistics.RevenueStatResponse;
import brk.mgmt.common.intf.model.admin.statistics.StudentStatRequest;
import brk.mgmt.common.intf.model.admin.statistics.StudentStatResponse;
import brk.mgmt.service.services.admin.AdminStatisticsService;
import jakarta.annotation.security.RolesAllowed;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.PrincipalRole;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/admin/statistics")
@AllArgsConstructor
@RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminStatisticsController {
    AdminStatisticsService adminStatisticsService;

    @GetMapping("/{branchId}/students")
    @ResponseStatus(code = HttpStatus.OK)
    public StudentStatResponse getStudentStatistics(@PathVariable("branchId") UUID branchId,
                                                    StudentStatRequest studentStatRequest) {
        return adminStatisticsService.getStudentStats(branchId, studentStatRequest);
    }

    @GetMapping("/{branchId}/revenue")
    @ResponseStatus(code = HttpStatus.OK)
    public List<RevenueStatResponse> getRevenueStatistics(@PathVariable("branchId") UUID branchId,
                                                          RevenueStatRequest revenueStatRequest) {
        return adminStatisticsService.getRevenueStats(branchId, revenueStatRequest);
    }

    @GetMapping("/{branchId}/revenue/actual")
    @ResponseStatus(code = HttpStatus.OK)
    public List<ActualClassRevenueInformation> getActualRevenueStatistics(@PathVariable("branchId") UUID branchId,
                                                                          @RequestParam(required = false) Integer month,
                                                                          @RequestParam(required = false) Integer year) {
        return adminStatisticsService.getActualRevenueStatistics(branchId, month, year);
    }

    @GetMapping("/{branchId}/classReports")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<ClassReportInformation> getClassReports(@PathVariable("branchId") UUID branchId,
                                                        ClassReportSearchCriteria classReportSearchCriteria) {
        return adminStatisticsService.getClassReports(branchId, classReportSearchCriteria);
    }

    @GetMapping("/{branchId}/invoiceReports")
    @ResponseStatus(code = HttpStatus.OK)
    public List<InvoiceReportInformation> getInvoiceReports(@PathVariable("branchId") UUID branchId,
                                                            @RequestParam(required = false) UUID classUuid) {
        return adminStatisticsService.getInvoiceReports(branchId, classUuid);
    }

    @GetMapping("/{branchId}/classReports/{classUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public ClassReportDetails getClassReportDetails(@PathVariable("branchId") UUID branchId,
                                                    @PathVariable("classUuid") UUID classUuid,
                                                    ClassReportSearchCriteria classReportSearchCriteria) {
        return adminStatisticsService.getClassReportDetails(branchId, classUuid, classReportSearchCriteria);
    }

    @GetMapping("/{branchId}/financeReports")
    @ResponseStatus(code = HttpStatus.OK)
    public List<ClassFinancialReportInformation> getFinanceReports(@PathVariable("branchId") UUID branchId,
                                                                   FinanceReportSearchCriteria financeReportSearchCriteria) {
        return adminStatisticsService.getFinanceReports(branchId, financeReportSearchCriteria);
    }

    @GetMapping("/{branchId}/financialSummary")
    @ResponseStatus(code = HttpStatus.OK)
    public List<FinancialSummary> getFinancialSummary(@PathVariable("branchId") UUID branchId,
                                                      @RequestParam(required = false) UUID classUuid) {
        return adminStatisticsService.getFinancialSummary(branchId, classUuid);
    }
}
