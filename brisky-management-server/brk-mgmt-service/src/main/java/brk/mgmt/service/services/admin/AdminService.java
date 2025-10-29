package brk.mgmt.service.services.admin;

import brk.mgmt.common.intf.adapter.AdminAdapter;
import brk.mgmt.common.intf.adapter.ClassAdapter;
import brk.mgmt.common.intf.adapter.ClassScheduleAdapter;
import brk.mgmt.common.intf.adapter.ClassScheduleHistoryAdapter;
import brk.mgmt.common.intf.adapter.StudentAdapter;
import brk.mgmt.common.intf.adapter.StudentClassHistoryAdapter;
import brk.mgmt.common.intf.adapter.StudentScheduleAdapter;
import brk.mgmt.common.intf.dto.BranchDTO;
import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.dto.ClassroomDTO;
import brk.mgmt.common.intf.dto.CourseDTO;
import brk.mgmt.common.intf.dto.HolidayDTO;
import brk.mgmt.common.intf.dto.InvoiceDTO;
import brk.mgmt.common.intf.dto.PackageDTO;
import brk.mgmt.common.intf.dto.StoreDTO;
import brk.mgmt.common.intf.dto.StoreHistoryDTO;
import brk.mgmt.common.intf.dto.StudentClassHistoryDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.dto.StudentScheduleDTO;
import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.dto.UserDTO;
import brk.mgmt.common.intf.enums.EntityTypeEnum;
import brk.mgmt.common.intf.enums.GenderEnum;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.common.intf.enums.UserStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassroomStatusEnum;
import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.invoices.InvoiceStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentClassHistoryStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.ScheduleSearchCriteria;
import brk.mgmt.common.intf.model.admin.AdminClassHistoryRequest;
import brk.mgmt.common.intf.model.admin.HolidayUpdateRequest;
import brk.mgmt.common.intf.model.admin.InvoiceInformation;
import brk.mgmt.common.intf.model.admin.InvoiceNoteRequest;
import brk.mgmt.common.intf.model.admin.InvoiceRequest;
import brk.mgmt.common.intf.model.admin.InvoiceSearchCriteria;
import brk.mgmt.common.intf.model.admin.OrderInformation;
import brk.mgmt.common.intf.model.admin.StaffInformation;
import brk.mgmt.common.intf.model.admin.StoreTransferRequest;
import brk.mgmt.common.intf.model.student.ParentSearchCriteria;
import brk.mgmt.common.intf.model.student.StudentClassRequest;
import brk.mgmt.common.util.CSVUtil;
import brk.mgmt.common.util.CurrencyUtil;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.common.util.DocxUtil;
import brk.mgmt.service.services.ScheduleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.restinterface.constants.PrincipalRole;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import omnibox.springframework.restinterface.exceptions.TechnicalException;
import omnibox.springframework.security.authentication.AuthenticationAdapter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Future;

import static omnibox.springframework.restinterface.constants.DefaultConstant.DEFAULT_PASSWORD;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdminService {
    static final int CHUNK_SIZE = 100;
    static final String DATE_DELIMITER = "/";
    static final SimpleDateFormat DATE_FORMATTER = new SimpleDateFormat(DefaultConstant.DEFAULT_DATE_FORMAT);
    static final String TEACHER_ROLE = "Giáo viên";
    static final List<String> STUDENTS_HEADERS = Arrays.asList("STT", "Chi nhánh", "Mã học viên", "Học viên", "Tên tiếng anh", "Giới tính", "Ngày sinh", "Tài khoản", "SĐT", "Email", "Lớp học (ngoài TT)", "Trường học (ngoài TT)", "tỉnh", "Huyện/Thành phố", "Xã phường", "địa chỉ", "Nơi sinh", "Phụ huynh1", "Số điện thoại PH1", "Email PH 1", "Phụ huynh2", "Số điện thoại PH2", "Email PH 2", "Sale", "SĐT nhân viên sale", "Email NV sale", "NV hỗ trợ", "SĐT Nv hỗ trợ", "Email NV hỗ trợ", "Trạng thái", "Lớp", "Trạng thái lớp", "Ghi chú");
    static final List<String> TEACHERS_HEADERS = Arrays.asList("STT", "Giáo viên", "Tài khoản", "Liên hệ", "Quốc tịch",
            "Phân quyền", "Trung tâm", "Trạng thái");
    static final List<String> PARENTS_HEADERS = Arrays.asList("STT", "Phụ huynh", "Tài khoản", "Liên hệ", "Học viên", "Trung tâm", "Trạng thái");
    static final List<String> CLASSES_HEADERS = Arrays.asList("STT", "Mã lớp", "Lớp học", "Giáo viên", "Ca học", "Ngày học trong tháng", "Ngày tạo", "Trạng thái", "Ngày bắt đầu", "Ngày kết thúc", "Tổng số học viên", "Học viên (Đang học)", "Số buổi", "Số buổi đã học", "Số buổi còn lại", "CM Chính", "CM phụ",
            "Trung tâm", "Trạng thái");
    static final List<String> COURSES_HEADERS = Arrays.asList("STT", "Mã", "Gói khóa học", "Khóa học", "Trạng thái",
            "Giá/Thực thu", "Giảm");
    static final List<String> ITEMS_HEADERS = Arrays.asList("STT", "Mã vật phẩm", "Danh mục", "Tên vật phẩm", "Khóa học áp dụng",
            "Đơn vị tính", "Trung tâm áp dụng", "Số lượng còn", "Giá bán", "Trạng thái");
    static final List<String> INVOICE_HEADERS = Arrays.asList("Khoá học/ Sản phẩm", "Lớp học", "Số buổi",
            "Bắt đầu", "Kết thúc", "Giá trị", "ƯĐHĐ", "Thành tiền");

    final AuthenticationAdapter authenticationAdapter;
    final AdminAdapter adminAdapter;
    final ClassAdapter classAdapter;
    final StudentAdapter studentAdapter;
    final StudentClassHistoryAdapter studentClassHistoryAdapter;
    final StudentScheduleAdapter studentScheduleAdapter;
    final ClassScheduleAdapter classScheduleAdapter;
    final ClassScheduleHistoryAdapter classScheduleHistoryAdapter;
    final ScheduleService scheduleService;

    public List<?> uploadDataFromCSV(MultipartFile csvFile, EntityTypeEnum entityType) {
        if (!CSVUtil.hasCSVFormat(csvFile) || csvFile.isEmpty()) {
            throw new IllegalArgumentException("Invalid csv content!");
        }

        try {
            switch (entityType) {
                case TEACHER -> {
                    return this.importTeachersFromCSV(csvFile);
                }
                case PARENT -> {
                    return this.importParentsFromCSV(csvFile);
                }
                case STUDENT -> {
                    return this.importStudentsFromCSV(csvFile);
                }
                case CLASS -> {
                    return this.importClassesFromCSV(csvFile);
                }
                case COURSE -> {
                    return this.importCoursesFromCSV(csvFile);
                }
                case ITEM -> {
                    return this.importItemsFromCSV(csvFile);
                }
                default -> {
                    return new ArrayList<>();
                }
            }
        } catch (Exception e) {
            log.error("Could not upload the file: {}", csvFile.getOriginalFilename(), e);
            throw new TechnicalException("Could not upload the file: " + csvFile.getOriginalFilename());
        }
    }

    private List<TeacherDTO> importTeachersFromCSV(MultipartFile csvFile) throws IOException {
        List<TeacherDTO> teacherDTOList = CSVUtil.readCSV(csvFile.getInputStream(), TEACHERS_HEADERS,
                this::buildTeacherDTOs);
        return adminAdapter.saveTeachers(teacherDTOList);
    }

    private List<TeacherDTO> buildTeacherDTOs(Iterable<CSVRecord> records) {
        List<TeacherDTO> teacherDTOList = new ArrayList<>();
        Set<String> addedUsernames = new HashSet<>();
        CSVRecord teacherRecord = null;
        Map<String, String> teacherMap = new HashMap<>();
        Set<String> teacherBranches = new HashSet<>();
        for (CSVRecord nextRow : records) {
            if (StringUtils.isNotEmpty(getFieldValue(nextRow, TEACHERS_HEADERS, "STT"))) {
                // Save previous teacher data
                for (String branchName : teacherBranches) {
                    TeacherDTO newTeacher = persistNewTeacher(branchName, teacherMap, addedUsernames);
                    if (newTeacher != null) {
                        teacherDTOList.add(newTeacher);
                    }
                }

                // Get new teacher data
                teacherRecord = nextRow;
                teacherMap = new HashMap<>();
                teacherBranches = new HashSet<>();
                String username = getFieldValue(teacherRecord, TEACHERS_HEADERS, "Tài khoản");
                String role = getFieldValue(teacherRecord, TEACHERS_HEADERS, "Phân quyền");
                // username is required, ignore duplicated records
                if (username == null || addedUsernames.contains(username)) {
                    teacherRecord = null;
                    continue;
                }
                teacherMap.put("username", username);
                if (TEACHER_ROLE.equals(role)) {
                    teacherBranches.add(getFieldValue(teacherRecord, TEACHERS_HEADERS, "Trung tâm"));
                }
                String mobileNumber = trailingFirstZero(getFieldValue(teacherRecord, TEACHERS_HEADERS, "Liên hệ"));
                teacherMap.put("mobile", mobileNumber == null ? "-" : mobileNumber);
                teacherMap.put("status", getFieldValue(teacherRecord, TEACHERS_HEADERS, "Trạng thái"));
                teacherMap.put("displayName", getFieldValue(teacherRecord, TEACHERS_HEADERS, "Giáo viên"));
                teacherMap.put("country", getFieldValue(teacherRecord, TEACHERS_HEADERS, "Quốc tịch"));
                continue;
            }
            // ignore invalid rows
            if (teacherRecord == null) {
                continue;
            }

            String role = getFieldValue(nextRow, TEACHERS_HEADERS, "Phân quyền");
            if (TEACHER_ROLE.equals(role)) {
                teacherBranches.add(getFieldValue(nextRow, TEACHERS_HEADERS, "Trung tâm"));
            }

            String email = getFieldValue(nextRow, TEACHERS_HEADERS, "Liên hệ");
            if (email != null) {
                teacherMap.put("email", email);
                continue;
            }

            String birthday = null;
            try {
                birthday = toDateString(getFieldValue(nextRow, TEACHERS_HEADERS, "Giáo viên"));
            } catch (IllegalArgumentException ignore) {
            }
            if (birthday != null) {
                teacherMap.put("birthday", birthday);
            }
        }
        return teacherDTOList;
    }

    private TeacherDTO persistNewTeacher(String branchName, Map<String, String> teacherMap,
                                         Set<String> addedUsernames) {
        // ignore unknown branch
        BranchDTO branchDTO = adminAdapter.findBranchByName(branchName);
        if (branchDTO == null) {
            return null;
        }
        TeacherDTO teacherDTO = new TeacherDTO();
        teacherDTO.setBranchUuids(Collections.singletonList(branchDTO.getUuid()));
        addedUsernames.add(teacherMap.get("username"));
        teacherDTO.setUsername(teacherMap.get("username"));
        teacherDTO.setDisplayName(teacherMap.get("displayName"));
        teacherDTO.setStatus(UserStatusEnum.of(teacherMap.get("status")));
        teacherDTO.setCountry(teacherMap.get("country"));
        teacherDTO.setMobile(teacherMap.get("mobile"));
        teacherDTO.setPassword(DEFAULT_PASSWORD);
        return teacherDTO;
    }

    private List<UserDTO> importParentsFromCSV(MultipartFile csvFile) throws IOException {
        List<UserDTO> userDTOList = CSVUtil.readCSV(csvFile.getInputStream(), TEACHERS_HEADERS,
                this::buildParentDTOs);
        return adminAdapter.saveUsers(userDTOList);
    }

    private List<UserDTO> buildParentDTOs(Iterable<CSVRecord> records) {
        List<UserDTO> parentDTOList = new ArrayList<>();
        Set<String> addedUsernames = new HashSet<>();
        CSVRecord parentRecord = null;
        for (CSVRecord nextRow : records) {
            if (StringUtils.isNotEmpty(getFieldValue(nextRow, PARENTS_HEADERS, "STT"))) {
                parentRecord = nextRow;
                continue;
            }
            if (parentRecord == null) {
                continue;
            }
            // username is placed in next row of parent record
            String username = getFieldValue(nextRow, PARENTS_HEADERS, "Phụ huynh");
            String mobileNumber = trailingFirstZero(getFieldValue(parentRecord, PARENTS_HEADERS, "Liên hệ"));
            // username & phone number are required
            if (username == null || mobileNumber == null
                    // ignore duplicated username
                    || addedUsernames.contains(username)) {
                continue;
            }
            // ignore unknown branch
            BranchDTO branchDTO = adminAdapter.findBranchByName(getFieldValue(parentRecord, PARENTS_HEADERS, "Trung tâm"));
            if (branchDTO == null) {
                continue;
            }

            UserDTO parentDTO = new UserDTO();
            parentDTO.setBranchUuids(Collections.singletonList(branchDTO.getUuid()));
            parentDTO.setUsername(username);
            parentDTO.setCountryCode(DefaultConstant.DEFAULT_COUNTRY_CODE);
            parentDTO.setCountry(DefaultConstant.DEFAULT_COUNTRY);
            parentDTO.setPassword(DEFAULT_PASSWORD);
            parentDTO.setMobile(mobileNumber);
            parentDTO.setFirstName(getFieldValue(parentRecord, PARENTS_HEADERS, "Phụ huynh"));
            parentDTO.setRoles(Collections.singletonList(UserRoleEnum.valueOf(PrincipalRole.PARENT)));
            parentDTO.setStatus(UserStatusEnum.of(getFieldValue(parentRecord, PARENTS_HEADERS, "Trạng thái")));
            parentDTOList.add(parentDTO);
            addedUsernames.add(username);
        }
        return parentDTOList;
    }

    private List<StudentDTO> importStudentsFromCSV(MultipartFile csvFile) throws IOException {
        List<StudentDTO> studentDTOList = CSVUtil.readCSV(csvFile.getInputStream(), STUDENTS_HEADERS, this::buildStudentDTOs);
        return adminAdapter.saveStudents(studentDTOList);
    }

    private List<StudentDTO> buildStudentDTOs(Iterable<CSVRecord> records) {
        List<StudentDTO> studentDTOList = new ArrayList<>();
        Set<String> addedUsernames = new HashSet<>();
        for (CSVRecord record : records) {
            String username = getFieldValue(record, STUDENTS_HEADERS, "Mã học viên");
            String mobileNumber = trailingFirstZero(getFieldValue(record, STUDENTS_HEADERS, "Số điện thoại PH1"));
            // STT, username & phone number are required
            if (StringUtils.isEmpty(getFieldValue(record, STUDENTS_HEADERS, "STT"))
                    || username == null || mobileNumber == null
                    // ignore duplicated username
                    || addedUsernames.contains(username)) {
                continue;
            }
            // ignore unknown branch
            BranchDTO branchDTO = adminAdapter.findBranchByName(getFieldValue(record, STUDENTS_HEADERS, "Chi nhánh"));
            if (branchDTO == null) {
                continue;
            }

            UserDTO parent =
                    ((Optional<UserDTO>) authenticationAdapter.findByUserMobile(DefaultConstant.DEFAULT_COUNTRY_CODE,
                            mobileNumber, Collections.singletonList(UserRoleEnum.U_PARENT))).orElse(null);
            StudentDTO studentDTO = new StudentDTO();
            studentDTO.setBranchUuids(Collections.singletonList(branchDTO.getUuid()));
            studentDTO.setParentUuid(parent != null ? parent.getUuid() : null);
            studentDTO.setUsername(username);
            studentDTO.setCountryCode(DefaultConstant.DEFAULT_COUNTRY_CODE);
            studentDTO.setCountry(DefaultConstant.DEFAULT_COUNTRY);
            studentDTO.setPassword(DEFAULT_PASSWORD);
            studentDTO.setDisplayName(getFieldValue(record, STUDENTS_HEADERS, "Tên tiếng anh"));
            studentDTO.setLastName(getFieldValue(record, STUDENTS_HEADERS, "Học viên"));
            String birthDay = toDateString(getFieldValue(record, STUDENTS_HEADERS, "Ngày sinh"));
            if (birthDay != null) {
                try {
                    studentDTO.setBirthday(DATE_FORMATTER.parse(birthDay));
                } catch (ParseException e) {
                    log.warn("Cannot parse birthday value {} of username {}", birthDay, username);
                    studentDTO.setBirthday(null);
                }
            }
            studentDTO.setGender(GenderEnum.of(getFieldValue(record, STUDENTS_HEADERS, "Giới tính")));
            studentDTO.setStatus(StudentStatusEnum.of(getFieldValue(record, STUDENTS_HEADERS, "Trạng thái")));
            studentDTO.setMobile(getFieldValue(record, STUDENTS_HEADERS, "Số điện thoại PH1"));
            studentDTO.setEmail(getFieldValue(record, STUDENTS_HEADERS, "Email PH 1"));
            studentDTO.setAddress1(getFieldValue(record, STUDENTS_HEADERS, "tỉnh"));
            studentDTO.setAddress2(getFieldValue(record, STUDENTS_HEADERS, "Huyện/Thành phố"));
            studentDTO.setAddress3(getFieldValue(record, STUDENTS_HEADERS, "địa chỉ"));
            studentDTO.setStatusUpdatedAt(LocalDateTime.now());
            studentDTOList.add(studentDTO);
            addedUsernames.add(username);
        }
        return studentDTOList;
    }

    private List<ClassDTO> importClassesFromCSV(MultipartFile csvFile) throws IOException {
        List<ClassDTO> classDTOList = CSVUtil.readCSV(csvFile.getInputStream(), CLASSES_HEADERS,
                this::buildClassesDTOs);
//        return adminAdapter.saveClasses(classDTOList);
        return classDTOList;
    }

    private List<ClassDTO> buildClassesDTOs(Iterable<CSVRecord> records) {
        List<ClassDTO> classDTOList = new ArrayList<>();
        Set<String> addedClasses = new HashSet<>();
        for (CSVRecord record : records) {
            // ignore unknown branch
            BranchDTO branchDTO = adminAdapter.findBranchByName(getFieldValue(record, TEACHERS_HEADERS, "Trung tâm"));
            if (branchDTO == null) {
                continue;
            }

            ClassDTO classDTO = new ClassDTO();
            classDTOList.add(classDTO);
        }
        return classDTOList;
    }

    private List<PackageDTO> importCoursesFromCSV(MultipartFile csvFile) throws IOException {
        List<PackageDTO> courseDTOList = CSVUtil.readCSV(csvFile.getInputStream(), COURSES_HEADERS,
                this::buildCoursesDTOs);
        return adminAdapter.savePackages(courseDTOList);
    }

    private List<PackageDTO> buildCoursesDTOs(Iterable<CSVRecord> records) {
        List<PackageDTO> packageDTOList = new ArrayList<>();
        Set<String> addedPackages = new HashSet<>();
        for (CSVRecord record : records) {
            String packageName = getFieldValue(record, COURSES_HEADERS, "Gói khóa học");
            String price = getFieldValue(record, COURSES_HEADERS, "Giá/Thực thu");
            // STT, username & phone number are required
            if (StringUtils.isEmpty(getFieldValue(record, COURSES_HEADERS, "STT"))
                    || packageName == null
                    || price == null
                    // ignore duplicated packageName
                    || addedPackages.contains(packageName)) {
                continue;
            }

            PackageDTO packageDTO = new PackageDTO();
            addedPackages.add(packageName);
            packageDTO.setPackageName(packageName);
            packageDTO.setPackageType(PackageTypeEnum.COURSE);
            packageDTO.setQuantity(1);
            String[] pricingParts = price.replaceAll(",", "").split(" ");
            packageDTO.setSinglePrice(new BigDecimal(pricingParts[0]));
            packageDTO.setCurrency(pricingParts[1].toUpperCase());
            packageDTO.setStatus(PackageStatusEnum.of(getFieldValue(record, COURSES_HEADERS, "Trạng thái")));
            packageDTOList.add(packageDTO);
        }
        return packageDTOList;
    }

    private List<PackageDTO> importItemsFromCSV(MultipartFile csvFile) throws IOException {
        List<PackageDTO> courseDTOList = CSVUtil.readCSV(csvFile.getInputStream(), ITEMS_HEADERS,
                this::buildItemsDTOs);
        return adminAdapter.savePackages(courseDTOList);
    }

    private List<PackageDTO> buildItemsDTOs(Iterable<CSVRecord> records) {
        List<PackageDTO> packageDTOList = new ArrayList<>();
        Set<String> addedPackages = new HashSet<>();
        for (CSVRecord record : records) {
            String packageName = getFieldValue(record, ITEMS_HEADERS, "Tên vật phẩm");
            String price = getFieldValue(record, ITEMS_HEADERS, "Giá bán");
            // STT, username & phone number are required
            if (StringUtils.isEmpty(getFieldValue(record, ITEMS_HEADERS, "STT"))
                    || packageName == null
                    || price == null
                    // ignore duplicated packageName
                    || addedPackages.contains(packageName)) {
                continue;
            }

            PackageDTO packageDTO = new PackageDTO();
            addedPackages.add(packageName);
            packageDTO.setPackageName(packageName);
            packageDTO.setPackageType(PackageTypeEnum.ITEM);
            packageDTO.setQuantity(1);
            String[] pricingParts = price.replaceAll(",", "").split(" ");
            packageDTO.setSinglePrice(new BigDecimal(pricingParts[0]));
            packageDTO.setCurrency(pricingParts[1].toUpperCase());
            packageDTO.setStatus(PackageStatusEnum.of(getFieldValue(record, ITEMS_HEADERS, "Trạng thái")));
            packageDTOList.add(packageDTO);
        }
        return packageDTOList;
    }

    private static String toDateString(String rawValue) {
        if (rawValue == null) {
            return null;
        }
        String[] dateParts = rawValue.split(DATE_DELIMITER);
        if (dateParts.length < 3) {
            throw new IllegalArgumentException("Invalid date format. => " + rawValue);
        }
        String day = dateParts[0];
        if (day.length() < 2) {
            day = "0".concat(day);
        }
        String month = dateParts[1];
        if (month.length() < 2) {
            month = "0".concat(month);
        }
        String year = dateParts[2];
        return day + DATE_DELIMITER + month + DATE_DELIMITER + year;
    }

    private static String trailingFirstZero(String number) {
        if (StringUtils.isBlank(number)) {
            return null;
        }
        return StringUtils.deleteWhitespace(number).replaceFirst("^0+(?!$)", "");
    }

    private static String getFieldValue(CSVRecord record, List<String> headers, String headerName) {
        String value = record.get(headers.indexOf(headerName));
        return StringUtils.trimToNull(value);
    }

    public BranchDTO createOrUpdateBranch(BranchDTO branchDTO) {
        return adminAdapter.createOrUpdateBranch(branchDTO);
    }

    public BranchDTO getBranchInformation(UUID branchUuid) {
        BranchDTO branchDTO = adminAdapter.getBranchInformation(branchUuid);
        if (branchDTO == null) {
            log.error("No branch found with UUID: {}", branchUuid);
            throw new BusinessException("serviceError.branchNotFound");
        }
        return branchDTO;
    }

    public List<BranchDTO> getAllBranches() {
        return adminAdapter.getAllBranches();
    }

    public List<ClassroomDTO> getAllClassrooms(UUID branchUuid, ClassroomStatusEnum status) {
        return adminAdapter.getAllClassrooms(branchUuid, status);
    }

    public UUID createNewClassroom(ClassroomDTO classroomDTO) {
        return adminAdapter.createNewClassroom(classroomDTO);
    }

    public ClassroomDTO updateClassroom(UUID classroomUuid, ClassroomDTO classroomDTO) {
        return adminAdapter.updateClassroom(classroomUuid, classroomDTO);
    }

    public List<CourseDTO> getAllCourses(UUID branchUuid) {
        return adminAdapter.getAllCourses(branchUuid);
    }

    public BaseSearchResponse<HolidayDTO> findHolidaysByCriteria(BaseSearchCriteria criteria) {
        return adminAdapter.findHolidaysBy(criteria);
    }

    public List<HolidayDTO> findAllHolidaysByRange(Long fromTimestamp, Long toTimestamp) {
        return adminAdapter.findAllHolidaysByRange(new Date(fromTimestamp), new Date(toTimestamp));
    }

    public UUID addHoliday(HolidayDTO holidayRequest) {
        return adminAdapter.addHoliday(holidayRequest);
    }

    public void updateHoliday(UUID holidayUuid, HolidayUpdateRequest holidayUpdateRequest) {
        adminAdapter.updateHoliday(holidayUuid, holidayUpdateRequest);
    }

    public List<ClassScheduleDTO> findScheduleByCriteria(ScheduleSearchCriteria criteria) {
        return adminAdapter.findScheduleBy(criteria);
    }

    @Async
    @SneakyThrows
    public void updateClassHistories() {
        Future<List<UUID>> future = classScheduleHistoryAdapter.updateClassHistoriesAsync(false);
        List<UUID> updatedStudentUuids = future.get();
        this.recalculateEndDateAsync(updatedStudentUuids);
        log.info("Timetable updated successfully!");
    }

    @Async
    @SneakyThrows
    public void updateAllClassHistories() {
        Future<List<UUID>> future = classScheduleHistoryAdapter.updateClassHistoriesAsync(true);
        List<UUID> updatedStudentUuids = future.get();
        this.recalculateEndDateAsync(updatedStudentUuids);
        log.info("Timetable updated successfully!");
    }

    public void recalculateEndDate(UUID studentUuid) {
        this.recalculateEndDateAsync(studentUuid == null ? null : Collections.singletonList(studentUuid));
    }

    public void recalculateStudentsEndDateOfClass(UUID classUuid) {
        List<UUID> studentUuids =
                studentScheduleAdapter.findStudentsByClassUuid(classUuid).stream()
                        .map(StudentScheduleDTO::getStudentUuid)
                        .distinct()
                        .toList();
        this.recalculateEndDateAsync(studentUuids);
    }

    private void recalculateEndDateAsync(List<UUID> studentUuids) {
        this.getStudentUuidsInChunk(studentUuids).forEach(adminAdapter::recalculateEndDateAsync);
    }

    public void updateLOAHistories() {
        this.getStudentUuidsInChunk(null).forEach(adminAdapter::updateLOAHistoriesAsync);
    }

    private List<List<UUID>> getStudentUuidsInChunk(List<UUID> studentUuids) {
        List<UUID> uuids = studentUuids != null ? studentUuids : adminAdapter.findAllActiveStudentUuids();
        log.info("Count all students: {}", uuids.size());
        List<List<UUID>> studentUuidsInChunk = new ArrayList<>();
        for (int i = 0; i < uuids.size(); i += CHUNK_SIZE) {
            studentUuidsInChunk.add(uuids.subList(i, Math.min(i + CHUNK_SIZE, uuids.size())));
        }
        return studentUuidsInChunk;
    }

    public List<PackageDTO> getAllPackages(UUID branchUuid, PackageStatusEnum status, List<PackageTypeEnum> types) {
        return adminAdapter.getAllPackagesBy(branchUuid, status, types);
    }

    public void addPackage(PackageDTO packageDTO) {
        PackageDTO createdPackage = adminAdapter.addPackage(packageDTO);
        adminAdapter.addItemToStore(createdPackage);
    }

    public void updatePackage(UUID packageUuid, PackageDTO packageDTO) {
        adminAdapter.updatePackage(packageUuid, packageDTO);
    }

    public InvoiceInformation findInvoiceDetails(UUID invoiceUuid) {
        return adminAdapter.findInvoiceDetailsByUuid(invoiceUuid);
    }

    public BaseSearchResponse<InvoiceDTO> findInvoices(InvoiceSearchCriteria invoiceSearchCriteria, boolean extraInfo) {
        return adminAdapter.findInvoicesBy(invoiceSearchCriteria, extraInfo);
    }

    public UUID addNewPaymentContract(InvoiceRequest invoiceRequest) {
        InvoiceDTO newInvoice = adminAdapter.addNewPaymentContract(invoiceRequest);
        if (newInvoice.getContractType() != PaymentContractTypeEnum.ITEM
                && newInvoice.getStatus() == InvoiceStatusEnum.IN_PROGRESS || newInvoice.getStatus() == InvoiceStatusEnum.COMPLETED) {
            this.addPaidSessionsToStudentSchedule(newInvoice.getUuid(), 0, invoiceRequest, true);
        }

        return newInvoice.getUuid();
    }

    public String updatePaymentContract(UUID invoiceUuid, InvoiceRequest invoiceRequest) {
        InvoiceDTO updatedInvoice = adminAdapter.updatePaymentContract(invoiceUuid, invoiceRequest);
        List<PackageDTO> packageDTOList = adminAdapter.findCoursePackagesByInvoiceUuid(invoiceUuid);
        int oldSessions = packageDTOList.stream()
                .map(PackageDTO::getQuantity)
                .reduce(0, Integer::sum);
        if (updatedInvoice.getStatus() == InvoiceStatusEnum.IN_PROGRESS || updatedInvoice.getStatus() == InvoiceStatusEnum.COMPLETED) {
            this.addPaidSessionsToStudentSchedule(updatedInvoice.getUuid(), oldSessions, invoiceRequest, false);
        }

        return !invoiceRequest.isSaveAsDraft() ? this.buildInvoiceContentBase64String(invoiceUuid) : null;
    }

    public void updateInvoiceNote(UUID invoiceUuid, InvoiceNoteRequest noteRequest) {
        adminAdapter.updateInvoiceNote(invoiceUuid, noteRequest.getNote());
    }

    private void addPaidSessionsToStudentSchedule(UUID invoiceUuid, int oldSessions, InvoiceRequest request,
                                                  boolean newInvoice) {
        int newSessions = 0;
        for (OrderInformation orderInformation : request.getOrders().stream()
                .filter(o -> o.getClassUuid() != null && o.getPackageValue().getPackageType() == PackageTypeEnum.COURSE)
                .toList()) {
            ClassDTO classDTO = orderInformation.getClassValue();
            boolean isVirtualContract = request.getContractType() == PaymentContractTypeEnum.VIRTUAL_CONTRACT;

            // NEW/RENEW contracts need to add registered sessions into schedule
            if (!isVirtualContract) {
                List<ClassScheduleDTO> classSchedule =
                        classScheduleAdapter.findClassScheduleByClassUuid(orderInformation.getClassUuid());
                List<UUID> classScheduleUuids = classSchedule.stream().map(ClassScheduleDTO::getUuid).toList();
                if (!classScheduleUuids.isEmpty()) {
                    newSessions += orderInformation.getRegisteredSessions();
                    StudentClassRequest studentClassRequest = new StudentClassRequest();
                    studentClassRequest.setStudentUuid(request.getStudentUuid());
                    studentClassRequest.setStartDate(orderInformation.getStartDate());
                    studentClassRequest.setClassScheduleUuids(classScheduleUuids);
                    studentClassRequest.setNumberOfSessions(newSessions - oldSessions);
                    studentClassRequest.setStatus(StudentScheduleStatusEnum.STUDENT_LEARNING);
                    studentScheduleAdapter.addOrUpdateStudentSchedule(orderInformation.getClassUuid(),
                            studentClassRequest, true);
                }
            } else if (request.getSessionsAddedUuids() != null && !request.getSessionsAddedUuids().isEmpty()) {
                studentClassHistoryAdapter.updateInvoiceReferenceOfAllAddedSessionHistories(request.getSessionsAddedUuids(), invoiceUuid);
            }

            // save students class history
            StudentClassHistoryDTO studentClassHistoryDTO = StudentClassHistoryDTO.builder()
                    .classUuid(classDTO.getUuid())
                    .refUuid(invoiceUuid)
                    .studentUuid(request.getStudentUuid())
                    .updateQuantity(newSessions)
                    .status(StudentClassHistoryStatusEnum.ACTIVE)
                    .startDate(orderInformation.getStartDate())
                    .endDate(orderInformation.getEndDate())
                    .updateType(ScheduleUpdateTypeEnum.PAYMENT_CONTRACT)
                    .build();
            if (newInvoice) {
                studentClassHistoryAdapter.addStudentClassHistory(studentClassHistoryDTO, invoiceUuid);
            } else {
                studentClassHistoryAdapter.updateStudentInvoiceHistory(studentClassHistoryDTO, invoiceUuid);
            }
        }
    }

    public String exportInvoiceByUuid(UUID invoiceUuid) {
        return this.buildInvoiceContentBase64String(invoiceUuid);
    }

    private String buildInvoiceContentBase64String(UUID invoiceUuid) {
        InvoiceInformation invoice = this.findInvoiceDetails(invoiceUuid);
        StudentDTO student = Optional.ofNullable(invoice.getStudentValue())
                .orElse(studentAdapter.findStudentByUuid(invoice.getStudentUuid()));

        StudentClassHistoryDTO studentClassHistory =
                Optional.ofNullable(studentClassHistoryAdapter.findStudentClassHistoryBy(student.getUuid(),
                        invoiceUuid)).orElse(new StudentClassHistoryDTO());

        UserDTO parent = student.getParent();

        DecimalFormat decimalFormat = new DecimalFormat(DefaultConstant.DEFAULT_AMOUNT_FORMAT);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DefaultConstant.DEFAULT_DATE_FORMAT);
        try {
            XWPFDocument xwpfDocument = DocxUtil.getDocxTemplateFromResource("brisky_invoice.docx");

            // Primary data
            BigDecimal totalAmount = invoice.getTotalAmount();
            BigDecimal paidAmount = invoice.getPaidAmount();
            BigDecimal discountAmount = invoice.getDiscount();
            LocalDate birthday = DateTimeUtil.toICTLocalDate(student.getBirthday());
            LocalDate creationDate = DateTimeUtil.toICTLocalDate(invoice.getCreationDate());
            LocalDate startDate = DateTimeUtil.toICTLocalDate(studentClassHistory.getStartDate());
            LocalDate endDate = DateTimeUtil.toICTLocalDate(studentClassHistory.getEndDate());
            BigDecimal debtAmount = totalAmount.subtract(paidAmount.add(discountAmount))
                    .setScale(0, RoundingMode.HALF_UP);
            DocxUtil.replaceText(xwpfDocument, "{{invoiceId}}", invoice.getContractId());
            DocxUtil.replaceText(xwpfDocument, "{{creationDate}}", creationDate.format(dtf));
            DocxUtil.replaceText(xwpfDocument, "{{studentName}}", student.getNiceName());
            DocxUtil.replaceText(xwpfDocument, "{{parentName}}", parent != null ? parent.getNiceName() : "");
            DocxUtil.replaceText(xwpfDocument, "{{studentId}}", student.getUsername());
            DocxUtil.replaceText(xwpfDocument, "{{phoneNumber}}", getPhoneNumber(parent, student));
            DocxUtil.replaceText(xwpfDocument, "{{birthday}}", student.getBirthday() != null ?
                    birthday.format(dtf) : "");
            DocxUtil.replaceText(xwpfDocument, "{{totalPayAmount}}",
                    decimalFormat.format(totalAmount.subtract(discountAmount)));
            DocxUtil.replaceText(xwpfDocument, "{{invoiceStatus}}",
                    invoice.getStatus() == InvoiceStatusEnum.COMPLETED ? "Toàn phần" :
                            (invoice.getStatus() == InvoiceStatusEnum.IN_PROGRESS ?
                                    "Một phần" :
                                    "Chưa thanh toán"));
            DocxUtil.replaceText(xwpfDocument, "{{paidAmount}}", decimalFormat.format(paidAmount));
            DocxUtil.replaceText(xwpfDocument, "{{debtAmount}}", decimalFormat.format(debtAmount.abs()));
            DocxUtil.replaceText(xwpfDocument, "{{amountByLetters}}",
                    debtAmount.compareTo(new BigDecimal(0)) <= 0 ? "(0 đồng)" :
                            CurrencyUtil.readMoneyAsVND(debtAmount.toString().replace(".00", "")));

            DocxUtil.addTableData(xwpfDocument, INVOICE_HEADERS, (tbl) -> {
                for (OrderInformation order : invoice.getOrders()) {
                    PackageDTO packageDTO = adminAdapter.findPackageDetailsByUuid(order.getPackageUuid());
                    if (packageDTO != null && List.of(PackageTypeEnum.COURSE, PackageTypeEnum.ITEM).contains(packageDTO.getPackageType())) {
                        ClassDTO classDTO = null;
                        if (packageDTO.getPackageType() == PackageTypeEnum.COURSE && order.getClassUuid() != null) {
                            classDTO = classAdapter.findClassByUuid(order.getClassUuid());
                        }
                        XWPFTableRow row = tbl.createRow();
                        int quantity =
                                Optional.ofNullable(order.getRegisteredSessions()).orElse(packageDTO.getQuantity());
                        BigDecimal totalPayAmount =
                                packageDTO.getSinglePrice().multiply(new BigDecimal(quantity));
                        BigDecimal orderDiscountAmount =
                                Optional.ofNullable(order.getDiscount()).orElse(new BigDecimal(0));
                        row.getCell(INVOICE_HEADERS.indexOf("Khoá học/ Sản phẩm")).setText(packageDTO.getPackageName());
                        if (packageDTO.getPackageType() == PackageTypeEnum.COURSE) {
                            row.getCell(INVOICE_HEADERS.indexOf("Lớp học")).setText(classDTO != null ?
                                    classDTO.getClassName() : "");
                            row.getCell(INVOICE_HEADERS.indexOf("Số buổi")).setText(String.valueOf(quantity));
                            row.getCell(INVOICE_HEADERS.indexOf("Bắt đầu")).setText(startDate != null ?
                                    startDate.format(dtf) : "");
                            row.getCell(INVOICE_HEADERS.indexOf("Kết thúc")).setText(endDate != null ?
                                    endDate.format(dtf) : "");
                        }
                        row.getCell(INVOICE_HEADERS.indexOf("Giá trị")).setText(decimalFormat.format(totalPayAmount));
                        row.getCell(INVOICE_HEADERS.indexOf("ƯĐHĐ")).setText(decimalFormat.format(orderDiscountAmount));
                        row.getCell(INVOICE_HEADERS.indexOf("Thành tiền")).setText(decimalFormat.format(totalPayAmount.subtract(orderDiscountAmount)));
                    }
                }
            });

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            xwpfDocument.write(byteArrayOutputStream);
            byteArrayOutputStream.close();
            xwpfDocument.close();
            return Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
        } catch (IOException e) {
            throw new BusinessException("Cannot export invoice! " + e);
        }
    }

    private String getPhoneNumber(UserDTO parent, StudentDTO children) {
        if (parent != null && !parent.getMobile().isBlank() && !parent.getMobile().equals("-")) {
            return "0".concat(parent.getMobile());
        }
        if (!children.getMobile().isBlank() && !children.getMobile().equals("-")) {
            return "0".concat(children.getMobile());
        }
        return "-";
    }

    public void deleteInvoiceByUuid(UUID invoiceUuid) {
        adminAdapter.deleteInvoiceByUuid(invoiceUuid);
    }

    public void updateStudentClassHistory(StudentClassHistoryDTO studentClassHistoryDTO) {
        studentClassHistoryAdapter.updateStudentClassHistory(studentClassHistoryDTO);
    }

    public List<StaffInformation> getAllStaffsOfBranch(UUID branchUuid) {
        return adminAdapter.getAllStaffsOfBranch(branchUuid);
    }

    public UUID createNewStaff(StaffInformation staffInformation) {
        return adminAdapter.createNewStaff(staffInformation);
    }

    public void updateStaffWithUuid(UUID staffUuid, StaffInformation staffInformation) {
        adminAdapter.updateStaffWithUuid(staffUuid, staffInformation);
    }

    public BaseSearchResponse<UserDTO> findParentsByCriteria(ParentSearchCriteria criteria) {
        return adminAdapter.findParentsBy(criteria);
    }

    public UUID createNewParent(UserDTO parentRequest) {
        return adminAdapter.createNewParent(parentRequest);
    }

    public void updateParentWithUuid(UUID parentUuid, UserDTO parentRequest) {
        adminAdapter.updateParentWithUuid(parentUuid, parentRequest);
    }

    public void addNewClassHistoryOfStudent(UUID studentUuid, AdminClassHistoryRequest adminClassHistoryRequest) {
        List<StudentScheduleDTO> studentSchedule =
                studentScheduleAdapter.findStudentsByClassUuid(adminClassHistoryRequest.getClassUuid()).stream()
                        .filter(ss -> ss.getStudentUuid().equals(studentUuid)
                                && StudentScheduleStatusEnum.belongsToClass.contains(ss.getStatus()))
                        .toList();
        studentSchedule.forEach(ss -> {
            StudentScheduleDTO createHistoryRequest = StudentScheduleDTO.builder()
                    .uuid(ss.getUuid())
                    .weekDay(ss.getWeekDay())
                    .studentUuid(studentUuid)
                    .startDate(adminClassHistoryRequest.getStartDate())
                    .build();
            classScheduleHistoryAdapter.createClassHistoriesAsync(ss.getClassScheduleUuid(),
                    createHistoryRequest, adminClassHistoryRequest.getNumberOfWeeks());
        });
    }

    public List<StoreDTO> getAllStoredItems(String strBranchUuid) {
        return adminAdapter.getAllStoresByBranchUuid(UUID.fromString(strBranchUuid));
    }

    public void updateStoredItem(UUID storeUuid, StoreHistoryDTO storeHistoryDTO) {
        adminAdapter.updateStore(storeUuid, storeHistoryDTO);
    }

    public void transferStoreItem(UUID storeUuid, StoreTransferRequest storeTransferRequest) {
        List<UUID> transferableList = this.getStoreTransferableList(storeTransferRequest.getFromBranchUuid());
        if (!transferableList.contains(storeUuid)) {
            PackageDTO packageDTO = adminAdapter.findStoreByUuid(storeUuid).getPackageValue();
            PackageDTO.PackageDTOBuilder packageBuilder = PackageDTO.builder()
                    .branchUuid(storeTransferRequest.getToBranchUuid())
                    .packageName(packageDTO.getPackageName())
                    .packageType(packageDTO.getPackageType())
                    .quantity(0)
                    .totalPrice(packageDTO.getTotalPrice())
                    .singlePrice(packageDTO.getSinglePrice())
                    .status(packageDTO.getStatus());
            UUID newPackageUuid = adminAdapter.addPackage(packageBuilder.build()).getUuid();
            adminAdapter.addItemToStore(packageBuilder.uuid(newPackageUuid).build());
        }
        adminAdapter.transferStore(storeUuid, storeTransferRequest);
    }

    private List<UUID> getStoreTransferableList(UUID branchUuid) {
        List<StoreDTO> storesOfTargetBranch = adminAdapter.getAllStoresByBranchUuid(branchUuid);
        List<String> itemNameOfTargetBranch = storesOfTargetBranch.stream()
                .map(s -> s.getPackageValue().getPackageName())
                .toList();

        List<String> transferableList = new ArrayList<>();
        adminAdapter.getAllBranches().stream()
                .filter(branchDTO -> !branchDTO.getUuid().equals(branchUuid))
                .forEach(branch -> {
                    List<String> itemNameList = adminAdapter.getAllStoresByBranchUuid(branch.getUuid()).stream()
                            .map(s -> s.getPackageValue().getPackageName())
                            .toList();
                    transferableList.addAll(CollectionUtils.intersection(itemNameOfTargetBranch, itemNameList));
                });
        return storesOfTargetBranch.stream()
                .filter(s -> transferableList.contains(s.getPackageValue().getPackageName()))
                .map(StoreDTO::getUuid)
                .toList();
    }

    public void renewAllInDebtStudentSchedule() {
        scheduleService.renewAllInDebtSchedule();
    }

    public void renewScheduleOfStudent(UUID classUuid, UUID studentUuid) {
        scheduleService.renewStudentSchedule(classUuid, studentUuid);
    }
}
