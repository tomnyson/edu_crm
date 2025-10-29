package brk.mgmt.rest.controllers.admin;

import brk.mgmt.common.intf.dto.BranchDTO;
import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.dto.ClassroomDTO;
import brk.mgmt.common.intf.dto.CourseDTO;
import brk.mgmt.common.intf.dto.HolidayDTO;
import brk.mgmt.common.intf.dto.InvoiceDTO;
import brk.mgmt.common.intf.dto.PackageDTO;
import brk.mgmt.common.intf.dto.StoreDTO;
import brk.mgmt.common.intf.dto.StoreHistoryDTO;
import brk.mgmt.common.intf.dto.StudentClassHistoryDTO;
import brk.mgmt.common.intf.dto.UserDTO;
import brk.mgmt.common.intf.enums.EntityTypeEnum;
import brk.mgmt.common.intf.enums.classes.ClassroomStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.ScheduleSearchCriteria;
import brk.mgmt.common.intf.model.admin.AdminClassHistoryRequest;
import brk.mgmt.common.intf.model.admin.HolidayUpdateRequest;
import brk.mgmt.common.intf.model.admin.InvoiceInformation;
import brk.mgmt.common.intf.model.admin.InvoiceNoteRequest;
import brk.mgmt.common.intf.model.admin.InvoiceRequest;
import brk.mgmt.common.intf.model.admin.InvoiceSearchCriteria;
import brk.mgmt.common.intf.model.admin.StaffInformation;
import brk.mgmt.common.intf.model.admin.StoreTransferRequest;
import brk.mgmt.common.intf.model.student.ParentSearchCriteria;
import brk.mgmt.service.services.admin.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.PrincipalRole;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

import static brk.mgmt.rest.configuration.RestConfiguration.TARGET_BRANCH_UUID;

@RestController
@RequestMapping("/v1/admin")
@AllArgsConstructor
@RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminController {
    AdminService adminService;

    @Operation(summary = "Import data from file in CSV format", description =
            "API to import CSV content from existing template (for each file type)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully imported!"),
            @ApiResponse(responseCode = "500", description = "An exception during import process")
    })
    @PostMapping("/csv")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public List<?> uploadDataFromCSV(@RequestParam("file") MultipartFile csvFile,
                                     @RequestParam("fileType") EntityTypeEnum entityType) {
        return adminService.uploadDataFromCSV(csvFile, entityType);
    }

    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    @PostMapping("/branches")
    @ResponseStatus(code = HttpStatus.OK)
    public BranchDTO createOrUpdateBranch(@RequestBody BranchDTO branchDTO) {
        return adminService.createOrUpdateBranch(branchDTO);
    }

    @GetMapping("/branches/{branchUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    public BranchDTO getBranchInformation(@PathVariable("branchUuid") UUID branchUuid) {
        return adminService.getBranchInformation(branchUuid);
    }

    @GetMapping("/branches")
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT, PrincipalRole.STUDENT, PrincipalRole.PARENT})
    @ResponseStatus(code = HttpStatus.OK)
    public List<BranchDTO> getAllBranches() {
        return adminService.getAllBranches();
    }

    @GetMapping("/classrooms")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<ClassroomDTO> getAllClassrooms(@RequestParam(required = false) UUID branchUuid,
                                               @RequestParam(required = false) ClassroomStatusEnum status) {
        return adminService.getAllClassrooms(branchUuid, status);
    }

    @PostMapping("/classrooms")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public UUID createNewClassroom(@NotNull @RequestBody ClassroomDTO classroomDTO) {
        return adminService.createNewClassroom(classroomDTO);
    }

    @PutMapping("/classrooms/{classroomUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public ClassroomDTO updateClassroom(@PathVariable("classroomUuid") UUID classroomUuid,
                                        @NotNull @RequestBody ClassroomDTO classroomDTO) {
        return adminService.updateClassroom(classroomUuid, classroomDTO);
    }

    @GetMapping("/courses")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<CourseDTO> getAllCourses(@RequestParam(required = false) UUID branchUuid) {
        return adminService.getAllCourses(branchUuid);
    }

    @GetMapping("/holidays")
    @ResponseStatus(code = HttpStatus.OK)
    public BaseSearchResponse<HolidayDTO> findHolidaysByCriteria(@NotNull BaseSearchCriteria criteria) {
        return adminService.findHolidaysByCriteria(criteria);
    }

    @GetMapping("/holidays/byRange")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<HolidayDTO> findAllHolidaysByRange(@RequestParam Long from, @RequestParam Long to) {
        return adminService.findAllHolidaysByRange(from, to);
    }

    @PostMapping("/holidays")
    @ResponseStatus(code = HttpStatus.OK)
    public UUID addHoliday(@RequestBody @NotNull HolidayDTO holidayRequest) {
        return adminService.addHoliday(holidayRequest);
    }

    @PutMapping("/holidays/{holidayUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    public void updateHoliday(@PathVariable("holidayUuid") @NotNull UUID holidayUuid,
                              @RequestBody @NotNull HolidayUpdateRequest holidayUpdateRequest) {
        adminService.updateHoliday(holidayUuid, holidayUpdateRequest);
    }

    @PostMapping("/timetable/sync")
    @ResponseStatus(code = HttpStatus.OK)
    public void updateTimetable() {
        adminService.updateClassHistories();
    }

    @PostMapping("/timetable/all/sync")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public void updateAllTimetable() {
        adminService.updateAllClassHistories();
    }

    @GetMapping("/schedule")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<ClassScheduleDTO> findSchedule(@NotNull ScheduleSearchCriteria criteria) {
        return adminService.findScheduleByCriteria(criteria);
    }

    @PostMapping("/schedule/recalculateEndDate")
    @ResponseStatus(code = HttpStatus.OK)
    public void recalculateEndDate(@RequestParam(required = false) UUID studentUuid) {
        adminService.recalculateEndDate(studentUuid);
    }

    @PostMapping("/schedule/recalculateStudentsEndDateOfClass")
    @ResponseStatus(code = HttpStatus.OK)
    public void recalculateStudentsEndDateOfClass(@RequestParam(required = false) UUID classUuid) {
        adminService.recalculateStudentsEndDateOfClass(classUuid);
    }

    @PostMapping("/schedule/updateLOAHistories")
    @ResponseStatus(code = HttpStatus.OK)
    public void updateLOAHistories() {
        adminService.updateLOAHistories();
    }

    @GetMapping("/packages")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<PackageDTO> getAllPackages(@RequestParam UUID branchUuid,
                                           @RequestParam(required = false) PackageStatusEnum status,
                                           @RequestParam(required = false) List<PackageTypeEnum> types) {
        return adminService.getAllPackages(branchUuid, status, types);
    }

    @PostMapping("/packages")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public void addPackage(@NotNull @RequestBody PackageDTO packageDTO) {
        adminService.addPackage(packageDTO);
    }

    @PutMapping("/packages/{packageUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public void updatePackage(@PathVariable("packageUuid") @NotNull UUID packageUuid,
                              @NotNull @RequestBody PackageDTO packageDTO) {
        adminService.updatePackage(packageUuid, packageDTO);
    }

    @GetMapping("/invoices")
    @ResponseStatus(code = HttpStatus.OK)
    public BaseSearchResponse<InvoiceDTO> findInvoices(@NotNull InvoiceSearchCriteria invoiceSearchCriteria,
                                                       @RequestParam(required = false, defaultValue = "false") boolean extraInfo) {
        return adminService.findInvoices(invoiceSearchCriteria, extraInfo);
    }

    @GetMapping("/invoices/{invoiceUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    public InvoiceInformation findInvoiceDetails(@PathVariable("invoiceUuid") @NotNull UUID invoiceUuid) {
        return adminService.findInvoiceDetails(invoiceUuid);
    }

    @PostMapping("/invoices")
    @ResponseStatus(code = HttpStatus.OK)
    public UUID addNewPaymentContract(@NotNull @RequestBody InvoiceRequest invoiceRequest) {
        return adminService.addNewPaymentContract(invoiceRequest);
    }

    @PutMapping("/invoices/{invoiceUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    public String updatePaymentContract(@PathVariable("invoiceUuid") @NotNull UUID invoiceUuid,
                                        @NotNull @RequestBody InvoiceRequest invoiceRequest) {
        return adminService.updatePaymentContract(invoiceUuid, invoiceRequest);
    }

    @PutMapping("/invoices/{invoiceUuid}/note")
    @ResponseStatus(code = HttpStatus.OK)
    public void updateInvoiceNote(@PathVariable("invoiceUuid") @NotNull UUID invoiceUuid,
                                  @NotNull @RequestBody InvoiceNoteRequest noteRequest) {
        adminService.updateInvoiceNote(invoiceUuid, noteRequest);
    }

    @GetMapping("/invoices/{invoiceUuid}/export")
    @ResponseStatus(code = HttpStatus.OK)
    public String exportInvoiceByUuid(@PathVariable("invoiceUuid") @NotNull UUID invoiceUuid) {
        return adminService.exportInvoiceByUuid(invoiceUuid);
    }

    @DeleteMapping("/invoices/{invoiceUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public void deleteInvoiceByUuid(@PathVariable("invoiceUuid") @NotNull UUID invoiceUuid) {
        adminService.deleteInvoiceByUuid(invoiceUuid);
    }

    @PostMapping("/studentClassHistory")
    public void updateStudentClassHistory(@RequestBody StudentClassHistoryDTO studentClassHistoryDTO) {
        adminService.updateStudentClassHistory(studentClassHistoryDTO);
    }

    @GetMapping("/{branchUuid}/staffs")
    @ResponseStatus(code = HttpStatus.OK)
    public List<StaffInformation> getAllStaffs(@PathVariable("branchUuid") UUID branchUuid) {
        return adminService.getAllStaffsOfBranch(branchUuid);
    }

    @PostMapping("/staffs")
    @ResponseStatus(code = HttpStatus.OK)
    public UUID createNewStaff(@RequestBody @NotNull StaffInformation staffInformation) {
        return adminService.createNewStaff(staffInformation);
    }

    @PutMapping("/staffs/{staffUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    public void updateStaff(@PathVariable("staffUuid") UUID staffUuid,
                            @RequestBody @NotNull StaffInformation staffInformation) {
        adminService.updateStaffWithUuid(staffUuid, staffInformation);
    }

    @GetMapping("/parents")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT, PrincipalRole.STUDENT, PrincipalRole.PARENT})
    public BaseSearchResponse<UserDTO> findParentsByCriteria(@NotNull ParentSearchCriteria criteria) {
        return adminService.findParentsByCriteria(criteria);
    }

    @PostMapping("/parents")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT, PrincipalRole.STUDENT, PrincipalRole.PARENT})
    public UUID createParent(@NotNull UserDTO parentRequest) {
        return adminService.createNewParent(parentRequest);
    }

    @PutMapping("/parents/{parentUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT, PrincipalRole.STUDENT, PrincipalRole.PARENT})
    public void updateParent(@PathVariable("parentUuid") UUID parentUuid, @NotNull UserDTO parentRequest) {
        adminService.updateParentWithUuid(parentUuid, parentRequest);
    }

    @PostMapping("/students/{studentUuid}/addClassHistory")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public void addNewClassHistoryOfStudent(@PathVariable("studentUuid") UUID studentUuid,
                                            @RequestBody @NotNull AdminClassHistoryRequest adminClassHistoryRequest) {
        adminService.addNewClassHistoryOfStudent(studentUuid, adminClassHistoryRequest);
    }

    @GetMapping("/stores")
    @ResponseStatus(code = HttpStatus.OK)
    public List<StoreDTO> getAllStoredItems(@RequestHeader(TARGET_BRANCH_UUID) String strBranchUuid) {
        return adminService.getAllStoredItems(strBranchUuid);
    }

    @PutMapping("/stores/{storeUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    public void updateStoredItem(@PathVariable("storeUuid") UUID storeUuid,
                                 @NotNull @RequestBody StoreHistoryDTO storeRequest) {
        adminService.updateStoredItem(storeUuid, storeRequest);
    }

    @PutMapping("/stores/{storeUuid}/transfer")
    @ResponseStatus(code = HttpStatus.OK)
    public void updateStoredItem(@PathVariable("storeUuid") UUID storeUuid,
                                 @NotNull @RequestBody StoreTransferRequest storeRequest) {
        adminService.transferStoreItem(storeUuid, storeRequest);
    }

    @PostMapping("/schedule/inDebt/renewAll")
    @ResponseStatus(code = HttpStatus.OK)
    public void renewAllInDebtStudentSchedule() {
        adminService.renewAllInDebtStudentSchedule();
    }

    @PostMapping("/schedule/student/{studentUuid}/renew")
    @ResponseStatus(code = HttpStatus.OK)
    public void renewScheduleOfStudent(@RequestParam UUID classUuid,
                                       @PathVariable("studentUuid") UUID studentUuid) {
        adminService.renewScheduleOfStudent(classUuid, studentUuid);
    }
}
