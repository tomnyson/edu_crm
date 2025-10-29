package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.AdminAdapter;
import brk.mgmt.common.intf.adapter.ClassAdapter;
import brk.mgmt.common.intf.dto.BranchDTO;
import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.dto.ClassroomDTO;
import brk.mgmt.common.intf.dto.CourseDTO;
import brk.mgmt.common.intf.dto.HolidayDTO;
import brk.mgmt.common.intf.dto.InstallmentDTO;
import brk.mgmt.common.intf.dto.InvoiceDTO;
import brk.mgmt.common.intf.dto.PackageDTO;
import brk.mgmt.common.intf.dto.StoreDTO;
import brk.mgmt.common.intf.dto.StoreHistoryDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.dto.UserDTO;
import brk.mgmt.common.intf.enums.HolidayStatusEnum;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassroomStatusEnum;
import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.invoices.InstallmentStatusEnum;
import brk.mgmt.common.intf.enums.invoices.InvoiceStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentMethodEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.ScheduleSearchCriteria;
import brk.mgmt.common.intf.model.admin.HolidayUpdateRequest;
import brk.mgmt.common.intf.model.admin.InvoiceInformation;
import brk.mgmt.common.intf.model.admin.InvoiceRequest;
import brk.mgmt.common.intf.model.admin.InvoiceSearchCriteria;
import brk.mgmt.common.intf.model.admin.OrderInformation;
import brk.mgmt.common.intf.model.admin.StaffInformation;
import brk.mgmt.common.intf.model.admin.StoreTransferRequest;
import brk.mgmt.common.intf.model.student.ParentSearchCriteria;
import brk.mgmt.common.util.CommonUtil;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.persistence.jpa.entity.Branch;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.ClassScheduleHistory;
import brk.mgmt.persistence.jpa.entity.Classroom;
import brk.mgmt.persistence.jpa.entity.Holiday;
import brk.mgmt.persistence.jpa.entity.Installment;
import brk.mgmt.persistence.jpa.entity.Invoice;
import brk.mgmt.persistence.jpa.entity.Order;
import brk.mgmt.persistence.jpa.entity.Package;
import brk.mgmt.persistence.jpa.entity.Store;
import brk.mgmt.persistence.jpa.entity.Student;
import brk.mgmt.persistence.jpa.entity.StudentClassHistory;
import brk.mgmt.persistence.jpa.entity.StudentDebt;
import brk.mgmt.persistence.jpa.entity.StudentSchedule;
import brk.mgmt.persistence.jpa.entity.Teacher;
import brk.mgmt.persistence.jpa.entity.User;
import brk.mgmt.persistence.jpa.repository.BranchRepository;
import brk.mgmt.persistence.jpa.repository.ClassRepository;
import brk.mgmt.persistence.jpa.repository.ClassScheduleHistoryRepository;
import brk.mgmt.persistence.jpa.repository.ClassScheduleRepository;
import brk.mgmt.persistence.jpa.repository.ClassroomRepository;
import brk.mgmt.persistence.jpa.repository.CourseRepository;
import brk.mgmt.persistence.jpa.repository.HolidayRepository;
import brk.mgmt.persistence.jpa.repository.InvoiceRepository;
import brk.mgmt.persistence.jpa.repository.JPACriteriaUtil;
import brk.mgmt.persistence.jpa.repository.PackageRepository;
import brk.mgmt.persistence.jpa.repository.StoreHistoryRepository;
import brk.mgmt.persistence.jpa.repository.StoreRepository;
import brk.mgmt.persistence.jpa.repository.StudentClassHistoryRepository;
import brk.mgmt.persistence.jpa.repository.StudentDebtRepository;
import brk.mgmt.persistence.jpa.repository.StudentRepository;
import brk.mgmt.persistence.jpa.repository.StudentScheduleRepository;
import brk.mgmt.persistence.jpa.repository.TeacherRepository;
import brk.mgmt.persistence.jpa.repository.UserRepository;
import brk.mgmt.persistence.mapper.BranchMapper;
import brk.mgmt.persistence.mapper.ClassMapper;
import brk.mgmt.persistence.mapper.ClassScheduleMapper;
import brk.mgmt.persistence.mapper.ClassroomMapper;
import brk.mgmt.persistence.mapper.CourseMapper;
import brk.mgmt.persistence.mapper.HolidayMapper;
import brk.mgmt.persistence.mapper.InstallmentMapper;
import brk.mgmt.persistence.mapper.InvoiceMapper;
import brk.mgmt.persistence.mapper.PackageMapper;
import brk.mgmt.persistence.mapper.StoreHistoryMapper;
import brk.mgmt.persistence.mapper.StoreMapper;
import brk.mgmt.persistence.mapper.StudentMapper;
import brk.mgmt.persistence.mapper.TeacherMapper;
import brk.mgmt.persistence.mapper.UserMapper;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.restinterface.constants.PrincipalRole;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import omnibox.springframework.security.AppSecurityContext;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

import static omnibox.springframework.restinterface.constants.DefaultConstant.DEFAULT_PASSWORD;

@Log4j2
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminAdapterImpl implements AdminAdapter {
    ClassAdapter classAdapter;

    BranchRepository branchRepository;
    BranchMapper branchMapper;

    UserRepository userRepository;
    UserMapper userMapper;

    TeacherRepository teacherRepository;
    TeacherMapper teacherMapper;

    StudentRepository studentRepository;
    StudentMapper studentMapper;

    ClassroomRepository classroomRepository;
    ClassroomMapper classroomMapper;

    CourseRepository courseRepository;
    CourseMapper courseMapper;

    HolidayRepository holidayRepository;
    HolidayMapper holidayMapper;

    InvoiceRepository invoiceRepository;
    InvoiceMapper invoiceMapper;

    PackageRepository packageRepository;
    PackageMapper packageMapper;

    ClassScheduleRepository classScheduleRepository;
    ClassScheduleMapper classScheduleMapper;

    StudentDebtRepository studentDebtRepository;
    StudentClassHistoryRepository studentClassHistoryRepository;
    StudentScheduleRepository studentScheduleRepository;
    ClassScheduleHistoryRepository classScheduleHistoryRepository;
    ClassRepository classRepository;

    ClassMapper classMapper;
    InstallmentMapper installmentMapper;

    StoreRepository storeRepository;
    StoreMapper storeMapper;

    StoreHistoryRepository storeHistoryRepository;
    StoreHistoryMapper storeHistoryMapper;

    @Override
    public List<TeacherDTO> saveTeachers(List<TeacherDTO> teacherDTOList) {
        Map<UUID, List<TeacherDTO>> usernamesByBranch =
                teacherDTOList.stream().collect(Collectors.groupingBy(
                        t -> t.getBranchUuids().get(0), // this method only contains 1 branchUuid
                        Collectors.mapping(x -> x, Collectors.toList())));
        List<Teacher> persistedTeachers = new ArrayList<>();
        usernamesByBranch.forEach((branchUuid, teacherDTOs) -> {
            Set<String> usernameSet = teacherDTOs.stream().map(TeacherDTO::getUsername).collect(Collectors.toSet());
            Set<String> existedTeachers =
                    teacherRepository.findAllByBranchUuidsContainingAndUsernameIn(branchUuid.toString(), usernameSet).stream().map(Teacher::getUsername).collect(Collectors.toSet());
            usernameSet.removeAll(existedTeachers);
            if (!usernameSet.isEmpty()) {
                List<Teacher> newTeachers = teacherMapper.toTeacherEntityList(teacherDTOs.stream().filter(teacher -> usernameSet.contains(teacher.getUsername())).collect(Collectors.toList()));
                persistedTeachers.addAll(IterableUtils.toList(teacherRepository.saveAll(newTeachers)));
            }
        });
        log.info("{} teacher(s) added to DB!", persistedTeachers.size());
        return teacherMapper.toTeacherDTOList(IterableUtils.toList(persistedTeachers));
    }

    @Override
    public List<UserDTO> saveUsers(List<UserDTO> userDTOList) {
        Map<UUID, List<UserDTO>> usernamesByBranch =
                userDTOList.stream().collect(Collectors.groupingBy(
                        u -> u.getBranchUuids().get(0), // this method only contains 1 branchUuid
                        Collectors.mapping(x -> x, Collectors.toList())));
        List<User> persistedUsers = new ArrayList<>();
        usernamesByBranch.forEach((branchUuid, userDTOs) -> {
            // parent's phone has to be unique
            Set<String> mobileSet = userDTOs.stream().map(UserDTO::getMobile).collect(Collectors.toSet());
            Set<String> existedUsers =
                    userRepository.findAllByBranchUuidsContainingAndMobileIn(branchUuid.toString(), mobileSet).stream().map(User::getMobile).collect(Collectors.toSet());
            mobileSet.removeAll(existedUsers);
            if (!mobileSet.isEmpty()) {
                List<User> newUsers =
                        userMapper.toUserEntityList(userDTOs.stream()
                                .filter(user -> mobileSet.contains(user.getMobile()))
                                .collect(Collectors.collectingAndThen(
                                        Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(UserDTO::getMobile))),
                                        ArrayList::new)
                                ));
                persistedUsers.addAll(IterableUtils.toList(userRepository.saveAll(newUsers)));
            }
        });
        log.info("{} user(s) added to DB!", persistedUsers.size());
        return userMapper.toUserDTOList(IterableUtils.toList(persistedUsers));
    }

    @Override
    public List<StudentDTO> saveStudents(List<StudentDTO> studentDTOList) {
        Map<UUID, List<StudentDTO>> usernamesByBranch =
                studentDTOList.stream().collect(Collectors.groupingBy(
                        s -> s.getBranchUuids().get(0), // this method only contains 1 branchUuid
                        Collectors.mapping(x -> x, Collectors.toList())));
        List<Student> persistedStudents = new ArrayList<>();
        usernamesByBranch.forEach((branchUuid, studentDTOs) -> {
            Set<String> usernameSet = studentDTOs.stream().map(StudentDTO::getUsername).collect(Collectors.toSet());
            Set<String> existedStudents =
                    studentRepository.findAllByBranchUuidsContainingAndUsernameIn(branchUuid.toString(), usernameSet).stream().map(Student::getUsername).collect(Collectors.toSet());
            usernameSet.removeAll(existedStudents);
            if (!usernameSet.isEmpty()) {
                List<Student> newStudents = studentMapper.toStudentEntityList(studentDTOs.stream().filter(std -> usernameSet.contains(std.getUsername())).collect(Collectors.toList()));
                persistedStudents.addAll(IterableUtils.toList(studentRepository.saveAll(newStudents)));
            }
        });
        log.info("{} students(s) added to DB!", persistedStudents.size());
        return studentMapper.toStudentDTOList(persistedStudents);
    }

    @Override
    public List<PackageDTO> savePackages(List<PackageDTO> packageDTOList) {
        List<Package> persistedCourses = new ArrayList<>();
        Set<String> packageNameSet = packageDTOList.stream().map(PackageDTO::getPackageName).collect(Collectors.toSet());
        Set<String> existedPackages =
                packageRepository.findAllByPackageNameInAndPackageType(packageNameSet, PackageTypeEnum.COURSE).stream().map(Package::getPackageName).collect(Collectors.toSet());
        packageNameSet.removeAll(existedPackages);
        if (!packageNameSet.isEmpty()) {
            List<Package> newPackages =
                    packageMapper.toPackageEntityList(packageDTOList.stream().filter(pkg -> packageNameSet.contains(pkg.getPackageName())).collect(Collectors.toList()));
            persistedCourses.addAll(IterableUtils.toList(packageRepository.saveAll(newPackages)));
        }
        log.info("{} package(s) added to DB!", persistedCourses.size());
        return packageMapper.toPackageDTOList(persistedCourses);
    }

    @Override
    public BranchDTO findBranchByName(String branchName) {
        return branchMapper.toBranchDTO(branchRepository.findFirstByBranchName(branchName));
    }

    @Override
    public BranchDTO createOrUpdateBranch(BranchDTO branchDTO) {
        Branch branch = branchMapper.toBranchEntity(branchDTO);
        // for updating branch, set branchUuid to entity
        if (branchDTO.getUuid() != null) {
            branch.setUuid(branchDTO.getUuid());
        }
        return branchMapper.toBranchDTO(branchRepository.save(branch));
    }

    @Override
    public BranchDTO getBranchInformation(UUID branchUuid) {
        return branchMapper.toBranchDTO(branchRepository.findById(branchUuid).orElse(null));
    }

    @Override
    public List<BranchDTO> getAllBranches() {
        List<BranchDTO> branchDTOList = new ArrayList<>();
        branchRepository.findAll().forEach(branch -> branchDTOList.add(branchMapper.toBranchDTO(branch)));
        return branchDTOList;
    }

    @Override
    public List<ClassroomDTO> getAllClassrooms(UUID branchUuid, ClassroomStatusEnum status) {
        List<ClassroomDTO> classroomDTOList = new ArrayList<>();
        if (branchUuid != null) {
            classroomRepository.findAllByBranchUuid(branchUuid).forEach(classroom -> classroomDTOList.add(classroomMapper.toClassroomDTO(classroom)));
        } else {
            classroomRepository.findAll().forEach(classroom -> classroomDTOList.add(classroomMapper.toClassroomDTO(classroom)));
        }

        return status != null ? classroomDTOList.stream().filter(cr -> cr.getStatus() == status).toList() : classroomDTOList;
    }

    @Override
    public UUID createNewClassroom(ClassroomDTO classroomDTO) {
        if (classroomDTO.getClassroomName() == null) {
            log.error("Classroom name is required!");
            throw new IllegalArgumentException("serviceError.classroomNameRequired");
        }

        if (classroomRepository.findFirstByBranchUuidAndClassroomName(classroomDTO.getBranchUuid(), classroomDTO.getClassroomName()) != null) {
            log.error("Classroom with name {} is already existed!", classroomDTO.getClassroomName());
            throw new NonUniqueResultException("serviceError.classroomNameExisted");
        }

        return classroomRepository.save(classroomMapper.toClassroomEntity(classroomDTO)).getUuid();
    }

    @Override
    public ClassroomDTO updateClassroom(UUID uuid, ClassroomDTO classroomDTO) {
        Classroom classroom = classroomRepository.findById(uuid).orElse(null);
        if (classroom == null) {
            log.error("Cannot find classroom with UUID: {}", uuid);
            throw new NoResultException();
        }
        classroom = classroomMapper.toClassroomEntity(classroomDTO);
        classroom.setUuid(uuid);
        return classroomMapper.toClassroomDTO(classroomRepository.save(classroom));
    }

    @Override
    public List<CourseDTO> getAllCourses(UUID branchUuid) {
        List<CourseDTO> courseDTOList = new ArrayList<>();
        if (branchUuid != null) {
            courseRepository.findAllByBranchUuid(branchUuid).forEach(course -> courseDTOList.add(courseMapper.toCourseDTO(course)));
        } else {
            courseRepository.findAll().forEach(course -> courseDTOList.add(courseMapper.toCourseDTO(course)));
        }
        return courseDTOList;
    }

    @Override
    public List<UserDTO> getAllParents(UUID branchUuid) {
        List<UserDTO> parentDTOList;
        if (branchUuid != null) {
            parentDTOList = userMapper.toUserDTOList(userRepository.findAllByBranchUuidsContainingAndRolesContaining(branchUuid.toString(),
                    PrincipalRole.PARENT));
        } else {
            parentDTOList = userMapper.toUserDTOList(userRepository.findAllByRoles(PrincipalRole.PARENT));
        }
        return parentDTOList;
    }

    @Override
    public BaseSearchResponse<HolidayDTO> findHolidaysBy(BaseSearchCriteria criteria) {
        Specification<Holiday> specs = Specification.where(HolidayRepository.withAny(criteria.getAny()));
        Page<Holiday> holidayPaging = holidayRepository.findAll(specs, JPACriteriaUtil.buildPageRequest(criteria));
        List<HolidayDTO> results = holidayMapper.toHolidayDTOList(holidayPaging.getContent());
        return BaseSearchResponse.<HolidayDTO>builder().total(holidayPaging.getTotalElements()).currentPage(holidayPaging.getNumber()).results(results).build();
    }

    @Override
    public List<HolidayDTO> findAllHolidaysByRange(Date from, Date to) {
        Specification<Holiday> specs = Specification.where(HolidayRepository.withinDateRange(from, to));
        List<Holiday> holidays = holidayRepository.findAll(specs);
        return holidayMapper.toHolidayDTOList(holidays);
    }

    @Override
    public UUID addHoliday(HolidayDTO holidayRequest) {
        Holiday holiday = holidayRepository.save(holidayMapper.toHolidayEntity(holidayRequest));
        return holiday.getUuid();
    }

    @Override
    public void updateHoliday(UUID holidayUuid, HolidayUpdateRequest holidayUpdateRequest) {
        Holiday holiday = holidayRepository.findById(holidayUuid).orElse(null);
        if (holiday == null) {
            log.error("No holiday found with uuid {}", holidayUuid);
            throw new NoResultException();
        }
        holiday.setStartDate(holidayUpdateRequest.getStartDate());
        holiday.setEndDate(holidayUpdateRequest.getEndDate());
        holiday.setExcludedClassUuids(holidayUpdateRequest.getExcludedClassUuids().stream().map(UUID::toString).collect(Collectors.joining(",")));
        holiday.setStatus(holidayUpdateRequest.getStatus());
        holidayRepository.save(holiday);
    }

    @Override
    public List<ClassScheduleDTO> findScheduleBy(ScheduleSearchCriteria criteria) {
        UUID teacherUuid = criteria.getTeacherUuid();
        if (CommonUtil.isTeacher(AppSecurityContext.getAuthentication())
                // temporary force teachers search by their own uuid
                && !AppSecurityContext.getUserUuid().equals(teacherUuid)) {
            teacherUuid = AppSecurityContext.getUserUuid();
        }
        Specification<ClassSchedule> specs =
                Specification.where(ClassScheduleRepository.withBranchUuid(criteria.getBranchUuid()))
                        .and(ClassScheduleRepository.withActiveSchedule())
                        .and(ClassScheduleRepository.withinDateRange(criteria.getFrom(), criteria.getTo()))
                        .and(ClassScheduleRepository.withWeekDay(criteria.getWeekDay()))
                        .and(ClassScheduleRepository.withTeacherUuid(teacherUuid))
                        .and(ClassScheduleRepository.withClassUuid(criteria.getClassUuid()))
                        .and(ClassScheduleRepository.withCourseUuid(criteria.getCourseUuid()))
                        .and(ClassScheduleRepository.withClassroomUuid(criteria.getClassroomUuid()))
                        .and(ClassScheduleRepository.withClassType(criteria.getClassType()));
        List<ClassSchedule> scheduleList = classScheduleRepository.findAll(specs);
        scheduleList = filterWithinTimeSlots(scheduleList, criteria.getStartTime(), criteria.getEndTime());
        return classScheduleMapper.toAllActiveClassScheduleDTOList(scheduleList);
    }

    @Override
    public List<PackageDTO> getAllPackagesBy(UUID branchUuid, PackageStatusEnum status, List<PackageTypeEnum> types) {
        Specification<Package> specs =
                Specification.where(PackageRepository.withBranchUuid(branchUuid))
                        .and(PackageRepository.withStatus(status))
                        .and(PackageRepository.withTypes(types));
        return packageMapper.toPackageDTOList(packageRepository.findAll(specs));
    }

    @Override
    public PackageDTO addPackage(PackageDTO packageDTO) {
        Package newPackage =
                packageRepository.findFirstByBranchUuidAndPackageName(packageDTO.getBranchUuid(),
                        packageDTO.getPackageName());
        if (newPackage != null) {
            log.error("Non-unique result found for package with name {}", packageDTO.getPackageName());
            throw new NonUniqueResultException("Package already existed!");
        }
        return packageMapper.toPackageDTO(packageRepository.save(packageMapper.toPackageEntity(packageDTO)));
    }

    @Override
    public void updatePackage(UUID packageUuid, PackageDTO packageDTO) {
        Package packageEntity = packageRepository.findById(packageUuid).orElse(null);
        if (packageEntity == null) {
            log.error("No result found for package with uuid {}", packageDTO.getPackageName());
            throw new NoResultException("Package does not found!");
        }
        packageEntity = packageMapper.toPackageEntity(packageDTO);
        packageEntity.setUuid(packageUuid);
        packageRepository.save(packageEntity);
    }

    @Override
    public InvoiceInformation findInvoiceDetailsByUuid(UUID invoiceUuid) {
        Invoice invoice = this.findInvoiceById(invoiceUuid);
        StudentClassHistory history = studentClassHistoryRepository.findFirstByInvoiceUuidAndUpdateType(invoiceUuid, ScheduleUpdateTypeEnum.PAYMENT_CONTRACT);
        return invoiceMapper.toInvoiceDetails(invoice, history, userMapper, studentMapper, classMapper, packageMapper,
                installmentMapper);
    }

    @Override
    public void updateInvoiceNote(UUID invoiceUuid, String note) {
        Invoice invoice = this.findInvoiceById(invoiceUuid);
        invoice.setNote(note);
        invoiceRepository.save(invoice);
    }

    private Invoice findInvoiceById(UUID invoiceUuid) {
        Invoice invoice = invoiceRepository.findById(invoiceUuid).orElse(null);
        if (invoice == null) {
            log.error("No result found for invoice with uuid {}", invoiceUuid);
            throw new NoResultException("Invoice does not found!");
        }
        return invoice;
    }

    @Override
    public BaseSearchResponse<InvoiceDTO> findInvoicesBy(InvoiceSearchCriteria criteria, boolean extraInfo) {
        Page<Invoice> invoicePaging = this.findInvoicesByCriteria(criteria);
        List<InvoiceDTO> results = invoiceMapper.toInvoiceDTOList(invoicePaging.getContent());

        // get debt note in case of search uncompleted payments
        if (criteria.getInvoiceStatus() == InvoiceStatusEnum.IN_PROGRESS) {
            List<StudentDebt> debts =
                    studentDebtRepository.findAllByBranchUuidAndInvoiceUuidInAndStatusAndDebtType(criteria.getBranchUuid(),
                            results.stream().map(InvoiceDTO::getUuid).toList(),
                            StudentDebtStatusEnum.ACTIVE,
                            StudentDebtTypeEnum.PAYMENT_IN_DEBT);
            results.forEach(i -> {
                StudentDebt debt =
                        debts.stream().filter(d -> i.getUuid().equals(d.getInvoiceUuid())).findFirst().orElse(null);
                i.setDebtNote(debt == null ? null : debt.getNote());
                i.setDebtNoteUuid(debt == null ? null : debt.getUuid());
            });
        }

        if (extraInfo) {
            List<UUID> invoiceUuids = results.stream().map(InvoiceDTO::getUuid).toList();
            List<StudentClassHistory> invoiceHistories =
                    studentClassHistoryRepository.findAllByInvoiceUuidInAndUpdateTypeInAndStartDateNotNull(invoiceUuids,
                            List.of(ScheduleUpdateTypeEnum.PAYMENT_CONTRACT, ScheduleUpdateTypeEnum.ADDITION));
            results.forEach(invoice -> {
                List<StudentClassHistory> histories = invoiceHistories.stream()
                        .filter(i -> i.getInvoiceUuid().equals(invoice.getUuid()))
                        .toList();
                histories.stream()
                        .filter(h -> (h.getUpdateType() == ScheduleUpdateTypeEnum.PAYMENT_CONTRACT))
                        .findFirst()
                        .ifPresent(invoiceHistory -> {
                            if (invoiceHistory.getUpdateQuantity() > 0) {
                                invoice.setUpdateQuantity(invoiceHistory.getUpdateQuantity());
                            } else {
                                invoice.setUpdateQuantity(histories.stream()
                                        .filter(h -> h.getUpdateType() == ScheduleUpdateTypeEnum.ADDITION)
                                        .map(StudentClassHistory::getUpdateQuantity)
                                        .findFirst().orElse(0));
                            }
                            invoice.setCreatorName(this.getCreator(invoiceHistory.getCreatedBy()));
                        });
            });
        }

        return BaseSearchResponse.<InvoiceDTO>builder()
                .total(invoicePaging.getTotalElements())
                .currentPage(invoicePaging.getNumber())
                .results(results)
                .build();
    }

    private String getCreator(String createdBy) {
        try {
            UUID creatorUuid = UUID.fromString(createdBy);
            return userRepository.findById(creatorUuid).map(User::getNiceName).orElse(null);
        } catch (IllegalArgumentException _ignore) {
            return createdBy;
        }
    }

    private Page<Invoice> findInvoicesByCriteria(InvoiceSearchCriteria criteria) {
        Specification<Invoice> specs = Specification.where(InvoiceRepository.withBranchUuid(criteria.getBranchUuid()))
                .and(InvoiceRepository.withCreatedBy(criteria.getCreatedBy()))
                .and(InvoiceRepository.withStudentUuid(criteria.getStudentUuid()))
                .and(InvoiceRepository.withStartDate(criteria.getFromDate()))
                .and(InvoiceRepository.withEndDate(criteria.getToDate()))
                .and(InvoiceRepository.withPaymentContractType(criteria.getContractType()))
                .and(InvoiceRepository.withInvoiceStatus(criteria.getInvoiceStatus()));
        return invoiceRepository.findAll(specs, JPACriteriaUtil.buildPageRequest(criteria));
    }

    @Override
    public InvoiceDTO addNewPaymentContract(InvoiceRequest invoiceRequest) {
        Invoice newInvoice = this.saveInvoicePrimaryData(new Invoice(), invoiceRequest, true);
        this.deactivateRelatedDebts(invoiceRequest);
        return invoiceMapper.toInvoiceDTO(newInvoice);
    }

    @Override
    public InvoiceDTO updatePaymentContract(UUID invoiceUuid, InvoiceRequest invoiceRequest) {
        Invoice invoice = invoiceRepository.findById(invoiceUuid).orElse(null);
        if (invoice == null) {
            log.error("No result found for invoice with uuid {}", invoiceUuid);
            throw new NoResultException("Invoice does not found!");
        }
        invoice = this.saveInvoicePrimaryData(invoice, invoiceRequest, false);
        this.deactivateRelatedDebts(invoiceRequest);
        return invoiceMapper.toInvoiceDTO(invoice);
    }

    private Invoice saveInvoicePrimaryData(Invoice invoice, InvoiceRequest request, boolean isNewInvoice) {
        invoice.setInvoiceId(request.getContractId());
        invoice.setDesBranchUuid(request.getBranchUuid());
        invoice.setStudentUuid(request.getStudentUuid());
        invoice.setSrcParentUuid(request.getParentUuid());
        invoice.setCurrency(DefaultConstant.DEFAULT_CURRENCY);
        invoice.setCreatorUuid(request.getCreatorUuid());
        invoice.setCreationDate(request.getCreationDate());
        invoice.setTotalAmount(request.getTotalAmount());
        invoice.setPaymentMethod(request.getPaymentMethod());
        invoice.setContractType(request.getContractType());
        invoice.setDiscountAmount(request.getDiscount());
        invoice.setPaidDate(request.getPaidDate());
        updateInvoiceStatus(invoice, request);
        // in case of new invoice: persist child entities (orders, installments) via invoiceRepository directly
        if (isNewInvoice) {
            if (request.getPayAmount().compareTo(request.getPaidAmount()) == 0) {
                invoice.setCompletedDate(request.getPaidDate());
                invoice.setStatus(InvoiceStatusEnum.COMPLETED);
            }
            invoice = invoiceRepository.save(invoice);
        }
        try {
            addOrdersToInvoice(invoice, request);
        } catch (Exception e) {
            // manually rollback for now, need to apply rollback later
            if (isNewInvoice) {
                invoiceRepository.delete(invoice);
                throw e;
            }
        }
        BigDecimal paidAmount = request.getPaidAmount();
        if (request.getPaymentMethod() == PaymentMethodEnum.INSTALLMENT) {
            paidAmount = addInstallmentsAndReturnPaidAmount(invoice, request);
        }
        invoice.setPaidAmount(paidAmount);
        return invoiceRepository.save(invoice);
    }

    private void deactivateRelatedDebts(InvoiceRequest request) {
        UUID classUuid = request.getOrders().stream()
                .map(OrderInformation::getClassUuid)
                .filter(Objects::nonNull)
                .findFirst().orElse(null);
        // deactivate debts related to new payment contract
        if (classUuid != null) {
            List<StudentDebt> relatedDebts = studentDebtRepository.findAllByBranchUuidAndStatusAndStudentUuidAndClassUuid(request.getBranchUuid(),
                    StudentDebtStatusEnum.ACTIVE, request.getStudentUuid(), classUuid);
            relatedDebts.forEach(debt -> debt.setStatus(StudentDebtStatusEnum.INACTIVE));
            studentDebtRepository.saveAll(relatedDebts);
        }
    }

    private void updateInvoiceStatus(Invoice invoice, InvoiceRequest request) {
        BigDecimal totalPaidAmount;
        if (request.getPaymentMethod() == PaymentMethodEnum.INSTALLMENT) {
            totalPaidAmount = request.getInstallments().stream()
                    .map(InstallmentDTO::getPaidAmount)
                    .reduce(new BigDecimal(0), BigDecimal::add);
        } else {
            totalPaidAmount = request.getPaidAmount();
        }

        if (isDraftPaymentContract(request, totalPaidAmount)) {
            invoice.setStatus(InvoiceStatusEnum.ACTIVE);
        } else {
            // to avoid decimal point, allow diff up to 1 VND
            if (request.getPayAmount().subtract(totalPaidAmount).abs().compareTo(BigDecimal.ONE) < 0
                    || request.getPaidAmount().equals(request.getTotalAmount().subtract(
                    Optional.ofNullable(request.getDiscount()).orElse(BigDecimal.ZERO)))) {
                invoice.setCompletedDate(request.getPaidDate());
                invoice.setStatus(InvoiceStatusEnum.COMPLETED);
            } else {
                invoice.setStatus(InvoiceStatusEnum.IN_PROGRESS);
            }
        }
    }

    private boolean isDraftPaymentContract(InvoiceRequest request, BigDecimal paidAmount) {
        if (request.isSaveAsDraft() || request.getOrders().stream().map(OrderInformation::getClassUuid).noneMatch(Objects::nonNull)) {
            return true;
        }
        // no amount paid yet, set payment as draft
        return paidAmount.compareTo(new BigDecimal(0)) == 0;
    }

    private BigDecimal addInstallmentsAndReturnPaidAmount(Invoice invoice, InvoiceRequest invoiceRequest) {
        if (invoice.getInstallments() == null) {
            invoice.setInstallments(new ArrayList<>());
        }

        if (invoiceRequest.getInstallments() != null) {
            List<UUID> completedInstallmentUuids =
                    invoice.getInstallments().stream()
                            .filter(i -> i.getStatus() == InstallmentStatusEnum.COMPLETED)
                            .map(Installment::getUuid)
                            .toList();
            List<InstallmentDTO> newInstallmentDTOList = invoiceRequest.getInstallments().stream()
                    .filter(i -> !completedInstallmentUuids.contains(i.getUuid()))
                    .toList();

            List<Installment> newInstallments = new ArrayList<>();
            for (InstallmentDTO installmentDTO : newInstallmentDTOList) {
                Installment installment = installmentMapper.toInstallment(installmentDTO);
                installment.setInvoiceUuid(invoice.getUuid());
                installment.setCreationDate(invoiceRequest.getCreationDate());
                // currently, set to COMPLETED if new installment persisted
                installment.setStatus(InstallmentStatusEnum.COMPLETED);
                newInstallments.add(installment);
            }
            invoice.getInstallments().addAll(newInstallments);
        }

        return invoice.getInstallments().stream().map(Installment::getPaidAmount).reduce(new BigDecimal(0),
                BigDecimal::add);
    }

    @Override
    public void deleteInvoiceByUuid(UUID invoiceUuid) {
        Invoice invoice = invoiceRepository.findById(invoiceUuid).orElse(null);
        if (invoice == null) {
            log.error("No result found for invoice with uuid {}", invoiceUuid);
            throw new NoResultException("Invoice does not found!");
        }
        invoiceRepository.delete(invoice);

        // remove invoice references
        List<StudentClassHistory> histories = studentClassHistoryRepository.findAllByInvoiceUuid(invoiceUuid);
        histories.forEach(history -> history.setInvoiceUuid(null));
        studentClassHistoryRepository.saveAll(histories);
    }

    @Override
    public PackageDTO findPackageDetailsByUuid(UUID packageUuid) {
        return packageMapper.toPackageDTO(packageRepository.findById(packageUuid).orElse(null));
    }

    @Override
    public List<PackageDTO> findCoursePackagesByInvoiceUuid(UUID invoiceUuid) {
        Invoice invoice = invoiceRepository.findById(invoiceUuid).orElseThrow(NoResultException::new);
        return packageMapper.toPackageDTOList(invoice.getOrders().stream()
                .map(Order::getPackageEntity)
                .filter(p -> p.getPackageType() == PackageTypeEnum.COURSE)
                .toList());
    }

    @Override
    public List<UUID> findAllActiveStudentUuids() {
        return studentRepository.findAllStudentUuidsWithStatus(List.of(
                StudentStatusEnum.STD_ACTIVE,
                StudentStatusEnum.STD_TRIAL,
                StudentStatusEnum.STD_IN_DEBT,
                StudentStatusEnum.STD_TRIAL_IN_DEBT,
                StudentStatusEnum.STD_LOA
        ));
    }

    @Async
    @Transactional
    @Override
    public void recalculateEndDateAsync(List<UUID> studentUuids) {
        List<StudentSchedule> studentScheduleList = studentScheduleRepository.findAllByStudentUuidInAndStatusIn(studentUuids,
                StudentScheduleStatusEnum.belongsToClass);
        log.info("[ASYNC] Update {} schedule of {} students: Starting...", studentScheduleList.size(), studentUuids.size());
        Map<Pair<UUID, UUID>, List<StudentSchedule>> scheduleMap = studentScheduleList.stream()
                .collect(Collectors.groupingBy(ss -> Pair.of(ss.getStudentUuid(), ss.getClassSchedule().getClassUuid()),
                        Collectors.mapping(sc -> sc, Collectors.toList())));
        List<StudentSchedule> updatedSchedule = new ArrayList<>();
        List<StudentClassHistory> updatedHistories = new ArrayList<>();
        scheduleMap.forEach((uuids, scheduleList) -> {
            UUID studentUuid = uuids.getLeft();
            UUID classUuid = uuids.getRight();
            StudentSchedule schedule = scheduleList.get(0);
            log.info("Start update endDate of students with uuid {}, classUuid {}, studentScheduleUuid {}", studentUuid,
                    classUuid, schedule.getUuid());

            Date lastStudiedDate = this.findLastStudiedDateOfStudent(schedule);
            Date startDate = lastStudiedDate != null ? DateUtils.addDays(lastStudiedDate, 1) : schedule.getStartDate();
            log.info("startDate {}, endDate before updating: {}", startDate, schedule.getEndDate());
            int remainingSessions = schedule.getRegisteredQuantity() - schedule.getCompletedQuantity();
            Set<DayOfWeek> dayOfWeekSet = classScheduleRepository.findAllByClassUuidAndStatus(classUuid, ClassStatusEnum.ACTIVE).stream()
                    .map(ClassSchedule::getWeekDay)
                    .sorted()
                    .map(DayOfWeek::of)
                    .collect(Collectors.toCollection(TreeSet::new));
            List<Holiday> holidayList = holidayRepository.findAllByStartDateGreaterThanEqualAndStatus(startDate,
                    HolidayStatusEnum.ACTIVE);
            int dayOffCount = holidayList.size();
            Date endDate;
            // no holidays found => endDate is calculated based on number of registered sessions
            if (dayOffCount == 0) {
                endDate = DateTimeUtil.getPotentialEndDateFrom(startDate, remainingSessions, dayOfWeekSet);
            } else {
                List<LocalDateTime> holidays = DateTimeUtil.getDistinctDateTimeList(holidayMapper.toHolidayDTOList(holidayList));
                boolean isClassExcludedFromHoliday = holidayList.stream()
                        .map(h -> holidayMapper.toExcludedClassUuids(h.getExcludedClassUuids()))
                        .flatMap(Collection::stream)
                        .anyMatch(classUuid::equals);
                // loop until end of holidays to get total day-off
                dayOffCount = this.getTotalDaysOff(schedule, isClassExcludedFromHoliday, holidays);
                endDate = DateTimeUtil.getPotentialEndDateFrom(startDate, remainingSessions + dayOffCount, dayOfWeekSet);
            }
            for (StudentSchedule ss : scheduleList) {
                ss.setOldEndDate(ss.getEndDate());
                ss.setEndDate(endDate);
            }
            log.info("Total day-off: {}, endDate after updated: {}", dayOffCount, scheduleList.get(0).getEndDate());
            updatedSchedule.addAll(scheduleList);

            List<StudentClassHistory> classHistories =
                    studentClassHistoryRepository.findAllByStudentUuidAndClassUuidAndUpdateTypeIn(studentUuid,
                            classUuid,
                            List.of(ScheduleUpdateTypeEnum.ADDITION, ScheduleUpdateTypeEnum.PAYMENT_CONTRACT));
            for (StudentClassHistory h : classHistories) {
                if (h.getStartDate() != null) {
                    h.setEndDate(classAdapter.getPotentialEndDate(classUuid, h.getStartDate(), h.getUpdateQuantity()));
                }
            }
            updatedHistories.addAll(classHistories);
        });
        studentScheduleRepository.saveAll(updatedSchedule);
        log.info("[ASYNC] Update {} schedule of {} students: Done!", updatedSchedule.size(), studentUuids.size());

        studentClassHistoryRepository.saveAll(updatedHistories);
        log.info("[ASYNC] Update {} class histories of {} students: Done!", updatedHistories.size(),
                studentUuids.size());
    }

    private Date findLastStudiedDateOfStudent(StudentSchedule schedule) {
        List<ClassScheduleHistory> classScheduleHistories =
                classScheduleHistoryRepository.findByClassUuidAndStudentUuidAndHistoryStatusInOrderByScheduleDateDesc(
                        schedule.getClassSchedule().getClassUuid(),
                        schedule.getStudentUuid(),
                        ClassScheduleHistoryStatusEnum.feeStates
                );
        if (classScheduleHistories == null || classScheduleHistories.isEmpty()) {
            return null;
        }
        return classScheduleHistories.get(0).getScheduleDate();
    }

    private int getTotalDaysOff(StudentSchedule schedule, boolean isClassExcludedFromHoliday,
                                List<LocalDateTime> holidays) {
        UUID classUuid = schedule.getClassSchedule().getClassUuid();
        UUID studentUuid = schedule.getStudentUuid();
        int registeredSessions = schedule.getRegisteredQuantity();

        Date endDate = DateTimeUtil.fromICTLocalDate(holidays.get(holidays.size() - 1).toLocalDate());
        Date currentDate = new Date();
        if (endDate.before(currentDate)) {
            endDate = currentDate;
        }
        List<ClassScheduleHistory> histories =
                classScheduleHistoryRepository.findAllByClassUuidAndStudentUuidAndScheduleDateBetween(classUuid,
                        studentUuid, schedule.getStartDate(), endDate);

        int daysOff = 0;
        int learningDays = 0;
        for (ClassScheduleHistory history : histories) {
            // count day-off if schedule is holiday or loa
            if ((!isClassExcludedFromHoliday && holidays.contains(DateTimeUtil.toICTLocalDate(history.getScheduleDate()).atStartOfDay()))
                    || history.getHistoryStatus() == ClassScheduleHistoryStatusEnum.LEAVE_OF_ABSENCE) {
                daysOff++;
            } else {
                learningDays += 1;
            }
            // stop looping if registeredSessions exceeded
            if (learningDays == registeredSessions) {
                break;
            }
        }
        return daysOff;
    }

    @Async
    @Transactional
    @Override
    public void updateLOAHistoriesAsync(List<UUID> studentUuids) {
        List<StudentSchedule> studentScheduleList = studentScheduleRepository.findAllByStudentUuidInAndStatusIn(studentUuids,
                List.of(StudentScheduleStatusEnum.STUDENT_LEAVE_OF_ABSENCE));
        List<ClassScheduleHistory> classHistories = new ArrayList<>();
        studentScheduleList.forEach(schedule -> classHistories.addAll(classScheduleHistoryRepository.findAllByClassScheduleUuidAndStudentUuidAndScheduleDateGreaterThanEqualAndHistoryStatusNotIn(schedule.getClassScheduleUuid(),
                schedule.getStudentUuid(),
                schedule.getLoaEffectiveDate(),
                List.of(
                        ClassScheduleHistoryStatusEnum.CHECKED_IN,
                        ClassScheduleHistoryStatusEnum.ABSENCE,
                        ClassScheduleHistoryStatusEnum.MAKE_UP_UNCOMPLETED,
                        ClassScheduleHistoryStatusEnum.MAKE_UP_COMPLETED
                ))
        ));
        classScheduleHistoryRepository.deleteAll(classHistories);
    }

    private void addOrdersToInvoice(Invoice invoice, InvoiceRequest invoiceRequest) {
        if (invoice.getOrders() == null) {
            invoice.setOrders(new ArrayList<>());
        }
        // reset stocks (if have)
        this.resetStocks(invoice.getOrders());
        invoice.getOrders().clear();
        List<Order> newOrders = new ArrayList<>();
        List<Store> storesToUpdate = new ArrayList<>();
        for (OrderInformation request : invoiceRequest.getOrders()) {
            UUID packageUuid = request.getPackageUuid();
            Order order = new Order();
            order.setInvoiceUuid(invoice.getUuid());
            order.setDiscountAmount(request.getDiscount());
            order.setRegisteredSessions(request.getRegisteredSessions());

            Package packageEntity = packageRepository.findById(packageUuid).orElse(null);
            order.setPackageUuid(packageUuid);
            order.setPackageEntity(packageEntity);

            if (packageEntity != null && packageEntity.getPackageType() == PackageTypeEnum.ITEM) {
                Store store = storesToUpdate.stream()
                        .filter(s -> s.getPackageUuid().equals(packageUuid))
                        .findFirst()
                        .orElse(storeRepository.findFirstByPackageUuid(packageUuid));
                if (store == null || store.getStockQuantity() == null || store.getStockQuantity() <= 0) {
                    throw new BusinessException("Item is out of stock!");
                }
                store.setStockQuantity(store.getStockQuantity() - 1);
                storesToUpdate.add(store);
            }

            if (request.getClassUuid() != null) {
                Class classEntity = classRepository.findById(request.getClassUuid()).orElse(null);
                order.setClassUuid(request.getClassUuid());
                order.setClassEntity(classEntity);
            }
            newOrders.add(order);
        }
        storeRepository.saveAll(storesToUpdate);
        invoice.getOrders().addAll(newOrders);
    }

    private void resetStocks(List<Order> orders) {
        List<Store> storesToUpdate = new ArrayList<>();
        orders.stream()
                .filter(o -> o.getPackageEntity().getPackageType() == PackageTypeEnum.ITEM)
                .map(Order::getPackageUuid)
                .forEach(packageUuid -> {
                    Store store = storesToUpdate.stream()
                            .filter(s -> s.getPackageUuid().equals(packageUuid))
                            .findFirst()
                            .orElse(storeRepository.findFirstByPackageUuid(packageUuid));
                    store.setStockQuantity(Optional.ofNullable(store.getStockQuantity()).orElse(0) + 1);
                    storesToUpdate.add(store);
                });
        storeRepository.saveAll(storesToUpdate);
    }

    private List<ClassSchedule> filterWithinTimeSlots(List<ClassSchedule> rawList, String fromTime, String toTime) {
        if (fromTime == null && toTime == null) {
            return rawList;
        }

        Integer fromMinutes = Optional.ofNullable(getTimeAsMinutes(fromTime))
                // as start of the day
                .orElse(0);
        Integer toMinutes = Optional.ofNullable(getTimeAsMinutes(toTime))
                // as end of the day
                .orElse(1440);
        return rawList.stream().filter(schedule -> {
            // timeSlot formatted as hh:mm-hh:mm
            String[] timeSlotParts = schedule.getTimeSlot().split("-");
            Integer startTime = getTimeAsMinutes(timeSlotParts[0]);
            Integer endTime = getTimeAsMinutes(timeSlotParts[1]);
            return (fromMinutes >= startTime && toMinutes <= endTime);
        }).collect(Collectors.toList());
    }

    private static Integer getTimeAsMinutes(String time) {
        if (time == null) {
            return null;
        }
        // time formatted as hh:mm
        String[] timeParts = time.split(":");
        // return (hours * 60) + minutes
        return (Integer.parseInt(timeParts[0]) * 60) + Integer.parseInt(timeParts[1]);
    }

    @Override
    public List<StaffInformation> getAllStaffsOfBranch(UUID branchUuid) {
        Specification<User> specs = Specification.where(UserRepository.withBranchUuid(branchUuid))
                .and(UserRepository.withRolesIn(UserRoleEnum.staffs));
        List<User> users = userRepository.findAll(specs);
        List<StaffInformation> staffs = new ArrayList<>(userMapper.fromUsers(users));

        List<Teacher> teachers = teacherRepository.findAllByBranchUuidsContaining(branchUuid.toString());
        staffs.addAll(teacherMapper.fromTeachers(teachers));

        if (!CommonUtil.isAdmin(AppSecurityContext.getAuthentication())) {
            staffs.stream()
                    .filter(staff -> !AppSecurityContext.getUserUuid().equals(staff.getUuid()))
                    .forEach(staff -> staff.setPassword(null));
        }
        return staffs;
    }

    @Override
    public UUID createNewStaff(StaffInformation staffInformation) {
        // we don't care about user's branch for now => will apply to ALL branches
        staffInformation.setBranchUuids(this.getAllBranches().stream()
                .map(BranchDTO::getUuid)
                .toList());

        staffInformation.setMobile(CommonUtil.trailingFirstZero(staffInformation.getMobile()));
        // currently, one user is belonged to only 1 department (departments size = 1)
        switch (staffInformation.getDepartments().get(0)) {
            case OFFICE -> {
                if (userRepository.findFirstByMobileAndUsername(staffInformation.getMobile(),
                        staffInformation.getUsername()) != null) {
                    log.error("Staff with id {} is already existed!", staffInformation.getUsername());
                    throw new NonUniqueResultException("serviceError.staffExisted");
                }
                User newStaff = userRepository.save(userMapper.fromStaffInformation(staffInformation));
                return newStaff.getUuid();
            }
            case ACADEMIC -> {
                if (teacherRepository.findFirstByMobileAndUsername(staffInformation.getMobile(),
                        staffInformation.getUsername()) != null) {
                    log.error("Teacher with id {} is already existed!", staffInformation.getUsername());
                    throw new NonUniqueResultException("serviceError.teacherExisted");
                }
                Teacher newTeacher = teacherRepository.save(teacherMapper.fromStaffInformation(staffInformation));
                return newTeacher.getUuid();
            }
        }
        return null;
    }

    @Override
    @SneakyThrows
    public void updateStaffWithUuid(UUID staffUuid, StaffInformation staffInformation) {
        if (!CommonUtil.isAdmin(AppSecurityContext.getAuthentication())
                && !AppSecurityContext.getUserUuid().equals(staffUuid)) {
            throw new IllegalAccessException("User does not have right access to perform the action!");
        }
        staffInformation.setMobile(CommonUtil.trailingFirstZero(staffInformation.getMobile()));
        // currently, one user is belonged to only 1 department (departments size = 1)
        switch (staffInformation.getDepartments().get(0)) {
            case OFFICE -> {
                User existedUser = userRepository.findById(staffUuid).orElse(null);
                if (existedUser == null) {
                    log.error("Staff with uuid {} cannot be found!", staffUuid);
                    throw new NoResultException("serviceError.staffNotFound");
                }
                existedUser = userMapper.fromStaffInformation(staffInformation);
                existedUser.setUuid(staffUuid);
                userRepository.save(existedUser);
            }
            case ACADEMIC -> {
                Teacher existedTeacher = teacherRepository.findById(staffUuid).orElse(null);
                if (existedTeacher == null) {
                    log.error("Teacher with uuid {} cannot be found!", staffUuid);
                    throw new NoResultException("serviceError.teacherNotFound");
                }
                existedTeacher = teacherMapper.fromStaffInformation(staffInformation);
                existedTeacher.setUuid(staffUuid);
                teacherRepository.save(existedTeacher);
            }
        }
    }

    @Override
    public BaseSearchResponse<UserDTO> findParentsBy(ParentSearchCriteria criteria) {
        Specification<User> specs = Specification.where(UserRepository.withBranchUuid(criteria.getBranchUuid()))
                .and(UserRepository.withName(criteria.getAny()))
                .and(UserRepository.withRolesIn(List.of(UserRoleEnum.U_PARENT)))
                .and(UserRepository.withParentPhone(CommonUtil.trailingFirstZero(criteria.getParentPhone())))
                .and(UserRepository.withStatus(criteria.getStatus()))
                .and(UserRepository.withExcludedStatuses(criteria.getExcludedStatuses()));
        Page<User> parentPaging = userRepository.findAll(specs, JPACriteriaUtil.buildPageRequest(criteria));
        List<UserDTO> results =
                userMapper.toUserDTOList(parentPaging.getContent());
        return BaseSearchResponse.<UserDTO>builder()
                .total(parentPaging.getTotalElements())
                .currentPage(parentPaging.getNumber())
                .results(results)
                .build();
    }

    @Override
    public UUID createNewParent(UserDTO parentRequest) {
        // we don't care about user's branch for now => will apply to ALL branches
        parentRequest.setBranchUuids(this.getAllBranches().stream()
                .map(BranchDTO::getUuid)
                .toList());

        parentRequest.setMobile(CommonUtil.trailingFirstZero(parentRequest.getMobile()));
        if (userRepository.findFirstByMobileAndUsername(parentRequest.getMobile(),
                parentRequest.getUsername()) != null) {
            log.error("Parent with id {} is already existed!", parentRequest.getUsername());
            throw new NonUniqueResultException("serviceError.parentExisted");
        }
        parentRequest.setCountryCode(DefaultConstant.DEFAULT_COUNTRY_CODE);
        parentRequest.setCountry(DefaultConstant.DEFAULT_COUNTRY);
        parentRequest.setPassword(DEFAULT_PASSWORD);
        parentRequest.setRoles(Collections.singletonList(UserRoleEnum.valueOf(PrincipalRole.PARENT)));
        User newParent = userRepository.save(userMapper.toUserEntity(parentRequest));
        return newParent.getUuid();
    }

    @Override
    public void updateParentWithUuid(UUID parentUuid, UserDTO parentRequest) {
        parentRequest.setMobile(CommonUtil.trailingFirstZero(parentRequest.getMobile()));
        User existedParent = userRepository.findById(parentUuid).orElse(null);
        if (existedParent == null) {
            log.error("Parent with uuid {} cannot be found!", parentUuid);
            throw new NoResultException("serviceError.parentNotFound");
        }
        existedParent = userMapper.toUserEntity(parentRequest);
        existedParent.setUuid(parentUuid);
        userRepository.save(existedParent);
    }

    @Override
    public List<StoreDTO> getAllStoresByBranchUuid(UUID branchUuid) {
        return storeMapper.fromStores(storeRepository.findAllByBranchUuid(branchUuid));
    }

    @Override
    public void addItemToStore(PackageDTO packageDTO) {
        Store newItem = new Store();
        newItem.setPackageUuid(packageDTO.getUuid());
        storeRepository.save(newItem);
    }

    @Override
    public void updateStore(UUID storeUuid, StoreHistoryDTO storeHistoryDTO) {
        Store store = storeRepository.findById(storeUuid).orElseThrow(() -> new NoResultException(String.format("Cannot " +
                "find store item with uuid %s", storeUuid)));
        int currentStocks = Optional.ofNullable(store.getStockQuantity()).orElse(0);
        store.setStockQuantity(currentStocks + Optional.ofNullable(storeHistoryDTO.getAddQuantity()).orElse(0));
        storeRepository.save(store);
        storeHistoryRepository.save(storeHistoryMapper.toStoreHistory(storeHistoryDTO));
    }

    @Override
    public void transferStore(UUID storeUuid, StoreTransferRequest storeTransferRequest) {
        Store fromStore = storeRepository.findById(storeUuid).orElseThrow(() -> new NoResultException(String.format(
                "Cannot find store item with uuid %s", storeUuid)));
        int transferQuantity = storeTransferRequest.getQuantity();
        Integer remainingQuantity = fromStore.getStockQuantity();
        if (remainingQuantity == null || remainingQuantity == 0 ||
                transferQuantity > remainingQuantity) {
            throw new BusinessException("Item quantity is not valid to transfer");
        }

        String packageName = fromStore.getPackageEntity().getPackageName();
        UUID toBranchUuid = storeTransferRequest.getToBranchUuid();
        Store toStore =
                storeRepository.findFirstByPackageNameAndBranchUuid(packageName,
                        storeTransferRequest.getToBranchUuid()).orElseThrow(() -> new NoResultException(String.format(
                        "Item name %s does not found in selected branch %s", packageName, toBranchUuid)));
        int toQuantity = Optional.ofNullable(toStore.getStockQuantity()).orElse(0);
        fromStore.setStockQuantity(remainingQuantity - transferQuantity);
        toStore.setStockQuantity(toQuantity + transferQuantity);
        storeRepository.saveAll(List.of(fromStore, toStore));
        storeHistoryRepository.save(storeHistoryMapper.toStoreHistory(StoreHistoryDTO.builder()
                .storeUuid(storeUuid)
                .branchUuid(storeTransferRequest.getFromBranchUuid())
                .packageName(packageName)
                .addQuantity(-transferQuantity)
                .receivedUserUuid(AppSecurityContext.getUserUuid())
                .addedDate(new Date())
                .build()));
        storeHistoryRepository.save(storeHistoryMapper.toStoreHistory(StoreHistoryDTO.builder()
                .storeUuid(toStore.getUuid())
                .branchUuid(storeTransferRequest.getToBranchUuid())
                .packageName(packageName)
                .addQuantity(transferQuantity)
                .receivedUserUuid(AppSecurityContext.getUserUuid())
                .addedDate(new Date())
                .build()));
    }

    @Override
    public StoreDTO findStoreByUuid(UUID storeUuid) {
        return storeMapper.fromStore(storeRepository.findById(storeUuid).orElseThrow(() -> new NoResultException(String.format(
                "Cannot find store item with uuid %s", storeUuid))));
    }
}