package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.dto.BranchDTO;
import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.dto.ClassroomDTO;
import brk.mgmt.common.intf.dto.CourseDTO;
import brk.mgmt.common.intf.dto.HolidayDTO;
import brk.mgmt.common.intf.dto.InvoiceDTO;
import brk.mgmt.common.intf.dto.PackageDTO;
import brk.mgmt.common.intf.dto.StoreDTO;
import brk.mgmt.common.intf.dto.StoreHistoryDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.dto.UserDTO;
import brk.mgmt.common.intf.enums.classes.ClassroomStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.ScheduleSearchCriteria;
import brk.mgmt.common.intf.model.admin.HolidayUpdateRequest;
import brk.mgmt.common.intf.model.admin.InvoiceInformation;
import brk.mgmt.common.intf.model.admin.InvoiceRequest;
import brk.mgmt.common.intf.model.admin.InvoiceSearchCriteria;
import brk.mgmt.common.intf.model.admin.StaffInformation;
import brk.mgmt.common.intf.model.admin.StoreTransferRequest;
import brk.mgmt.common.intf.model.student.ParentSearchCriteria;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface AdminAdapter {
    List<TeacherDTO> saveTeachers(List<TeacherDTO> teacherDTOList);

    List<UserDTO> saveUsers(List<UserDTO> userDTOList);

    List<StudentDTO> saveStudents(List<StudentDTO> studentDTOList);

    List<PackageDTO> savePackages(List<PackageDTO> packageDTOList);

    BranchDTO findBranchByName(String branchName);

    BranchDTO createOrUpdateBranch(BranchDTO branchDTO);

    BranchDTO getBranchInformation(UUID branchUuid);

    List<BranchDTO> getAllBranches();

    List<ClassroomDTO> getAllClassrooms(UUID branchUuid, ClassroomStatusEnum status);

    UUID createNewClassroom(ClassroomDTO classroomDTO);

    ClassroomDTO updateClassroom(UUID classroomUuid, ClassroomDTO classroomDTO);

    List<CourseDTO> getAllCourses(UUID branchUuid);

    List<UserDTO> getAllParents(UUID branchUuid);

    BaseSearchResponse<HolidayDTO> findHolidaysBy(BaseSearchCriteria criteria);

    List<HolidayDTO> findAllHolidaysByRange(Date from, Date to);

    UUID addHoliday(HolidayDTO holidayRequest);

    void updateHoliday(UUID holidayUuid, HolidayUpdateRequest holidayUpdateRequest);

    List<ClassScheduleDTO> findScheduleBy(ScheduleSearchCriteria criteria);

    List<PackageDTO> getAllPackagesBy(UUID branchUuid, PackageStatusEnum status, List<PackageTypeEnum> types);

    List<UUID> findAllActiveStudentUuids();

    void recalculateEndDateAsync(List<UUID> studentUuid);

    void updateLOAHistoriesAsync(List<UUID> studentUuid);

    PackageDTO addPackage(PackageDTO packageDTO);

    void updatePackage(UUID packageUuid, PackageDTO packageDTO);

    InvoiceInformation findInvoiceDetailsByUuid(UUID invoiceUuid);

    BaseSearchResponse<InvoiceDTO> findInvoicesBy(InvoiceSearchCriteria invoiceSearchCriteria, boolean extraInfo);

    void updateInvoiceNote(UUID invoiceUuid, String note);

    InvoiceDTO addNewPaymentContract(InvoiceRequest invoiceRequest);

    InvoiceDTO updatePaymentContract(UUID invoiceUuid, InvoiceRequest invoiceRequest);

    void deleteInvoiceByUuid(UUID invoiceUuid);

    PackageDTO findPackageDetailsByUuid(UUID packageUuid);

    List<PackageDTO> findCoursePackagesByInvoiceUuid(UUID invoiceUuid);

    List<StaffInformation> getAllStaffsOfBranch(UUID branchUuid);

    UUID createNewStaff(StaffInformation staffInformation);

    void updateStaffWithUuid(UUID staffUuid, StaffInformation staffInformation);

    BaseSearchResponse<UserDTO> findParentsBy(ParentSearchCriteria criteria);

    UUID createNewParent(UserDTO parentRequest);

    void updateParentWithUuid(UUID parentUuid, UserDTO parentRequest);

    List<StoreDTO> getAllStoresByBranchUuid(UUID branchUuid);

    void addItemToStore(PackageDTO packageDTO);

    void updateStore(UUID storeUuid, StoreHistoryDTO storeHistoryDTO);

    void transferStore(UUID storeUuid, StoreTransferRequest storeTransferRequest);

    StoreDTO findStoreByUuid(UUID storeUuid);
}
