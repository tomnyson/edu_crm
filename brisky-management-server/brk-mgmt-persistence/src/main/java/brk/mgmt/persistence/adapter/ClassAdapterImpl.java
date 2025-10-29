package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.ClassAdapter;
import brk.mgmt.common.intf.adapter.ClassScheduleHistoryAdapter;
import brk.mgmt.common.intf.adapter.TeacherAdapter;
import brk.mgmt.common.intf.dto.ClassAuditTrailDTO;
import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.dto.ClassScheduleHistoryDTO;
import brk.mgmt.common.intf.enums.HolidayStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassAuditTypeEnum;
import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.ClassScheduleHistorySearchCriteria;
import brk.mgmt.common.intf.model.ClassSearchCriteria;
import brk.mgmt.common.intf.model.admin.ClassProcessInformation;
import brk.mgmt.common.intf.model.admin.ClassTeacherHistory;
import brk.mgmt.common.intf.model.admin.ClassTimelineInformation;
import brk.mgmt.common.intf.model.admin.CurriculumInformation;
import brk.mgmt.common.intf.model.admin.MakeupClassHistory;
import brk.mgmt.common.intf.model.admin.MakeupClassSearchCriteria;
import brk.mgmt.common.intf.model.admin.ScheduleWeekInformation;
import brk.mgmt.common.intf.model.admin.StaffInformation;
import brk.mgmt.common.intf.model.student.StudentClassRequest;
import brk.mgmt.common.util.CommonUtil;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.ClassAuditTrail;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.ClassScheduleHistory;
import brk.mgmt.persistence.jpa.entity.Holiday;
import brk.mgmt.persistence.jpa.entity.StudentClassHistory;
import brk.mgmt.persistence.jpa.entity.StudentSchedule;
import brk.mgmt.persistence.jpa.repository.ClassAuditTrailRepository;
import brk.mgmt.persistence.jpa.repository.ClassRepository;
import brk.mgmt.persistence.jpa.repository.ClassScheduleHistoryRepository;
import brk.mgmt.persistence.jpa.repository.ClassScheduleRepository;
import brk.mgmt.persistence.jpa.repository.HolidayRepository;
import brk.mgmt.persistence.jpa.repository.JPACriteriaUtil;
import brk.mgmt.persistence.jpa.repository.StudentClassHistoryRepository;
import brk.mgmt.persistence.jpa.repository.StudentScheduleRepository;
import brk.mgmt.persistence.mapper.ClassAuditTrailMapper;
import brk.mgmt.persistence.mapper.ClassMapper;
import brk.mgmt.persistence.mapper.ClassScheduleHistoryMapper;
import brk.mgmt.persistence.mapper.ClassScheduleMapper;
import brk.mgmt.persistence.mapper.HolidayMapper;
import brk.mgmt.persistence.mapper.StudentScheduleMapper;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.security.AppSecurityContext;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

@Log4j2
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClassAdapterImpl implements ClassAdapter {
    ClassScheduleHistoryAdapter classScheduleHistoryAdapter;

    ClassRepository classRepository;
    ClassMapper classMapper;

    ClassScheduleRepository classScheduleRepository;
    ClassScheduleMapper classScheduleMapper;

    ClassScheduleHistoryRepository classScheduleHistoryRepository;
    ClassScheduleHistoryMapper classScheduleHistoryMapper;

    StudentScheduleRepository studentScheduleRepository;
    StudentScheduleMapper studentScheduleMapper;

    HolidayRepository holidayRepository;
    HolidayMapper holidayMapper;

    StudentClassHistoryRepository studentClassHistoryRepository;

    ClassAuditTrailRepository classAuditTrailRepository;
    ClassAuditTrailMapper classAuditTrailMapper;

    TeacherAdapter teacherAdapter;

    private Class findClassBy(UUID classUuid, String classId) {
        Class classEntity = null;
        if (classUuid != null) {
            classEntity = classRepository.findById(classUuid).orElse(null);
        } else if (StringUtils.isNotBlank(classId)) {
            classEntity = classRepository.findFirstByClassId(classId);
        }
        return classEntity;
    }

    @Override
    public ClassDTO findClassByUuid(UUID classUuid) {
        Class classEntity = this.findClassEntityByUuid(classUuid);
        return classMapper.toClassDTO(classEntity);
    }

    @Override
    public ClassDTO findClassByUuidIncludeInActiveSchedule(UUID classUuid) {
        Class classEntity = this.findClassEntityByUuid(classUuid);
        return classMapper.toClassDTOWithScheduleStatuses(classEntity, List.of(ClassStatusEnum.ACTIVE,
                ClassStatusEnum.INACTIVE));
    }

    private Class findClassEntityByUuid(UUID classUuid) {
        Class classEntity = findClassBy(classUuid, null);
        if (classEntity == null) {
            log.error("Cannot find class with UUID: {}", classUuid);
            throw new NoResultException();
        }
        return classEntity;
    }

    @Override
    public ClassDTO createClass(ClassDTO classDTORequest) {
        Class newClassEntity = findClassBy(null, classDTORequest.getClassId());
        if (newClassEntity != null) {
            log.error("Class with id {} is already existed!", newClassEntity.getClassId());
            throw new NonUniqueResultException("serviceError.classExisted");
        }
        if (classDTORequest.getClassStatus() != ClassStatusEnum.ACTIVE) {
            throw new IllegalStateException("serviceError.invalidClassCreationStatus");
        }
        newClassEntity = classRepository.save(classMapper.toClassEntity(classDTORequest));
        classDTORequest.getSchedule().forEach(schedule -> schedule.setStatus(ClassStatusEnum.ACTIVE));
        classScheduleRepository.saveAll(classScheduleMapper.toClassScheduleEntities(classDTORequest.getSchedule(),
                newClassEntity));
        this.updateClassAuditTrails(newClassEntity.getUuid(), classDTORequest);
        return classMapper.toClassDTO(newClassEntity);
    }

    @Override
    public ClassDTO updateClass(UUID classUuid, ClassDTO classDTORequest) {
        Class classEntity = findClassBy(classUuid, null);
        if (classEntity == null) {
            log.error("Cannot find class with UUID: {}", classUuid);
            throw new NoResultException();
        }
        classEntity.setClassName(classDTORequest.getClassName());
        classEntity.setClassAgeLevel(classDTORequest.getClassAgeLevel());
        classEntity.setStartDate(classDTORequest.getStartDate());
        classEntity.setCourseUuid(classDTORequest.getCourseUuid());

        if (classDTORequest.getClassStatus() != classEntity.getClassStatus()) {
            classEntity.setClassStatus(classDTORequest.getClassStatus());
            // cancel creation of new schedule from inactive class
            if (classDTORequest.getClassStatus() == ClassStatusEnum.INACTIVE) {
                List<UUID> classScheduleUuids = classEntity.getSchedule().stream()
                        .map(ClassSchedule::getUuid)
                        .toList();
                classScheduleHistoryRepository.deleteAllByClassScheduleUuidInAndScheduleDateGreaterThanEqual(classScheduleUuids,
                        new Date());
            }
        }

        classEntity = classRepository.save(classEntity);
        List<ClassScheduleDTO> requestedSchedule = new ArrayList<>(classDTORequest.getSchedule());
        List<ClassScheduleDTO> existedSchedule = new ArrayList<>();
        classEntity.getSchedule().forEach(schedule -> {
            Optional<ClassScheduleDTO> optSchedule = requestedSchedule.stream()
                    .filter(x -> schedule.getUuid().equals(x.getUuid())
                            || (schedule.getStatus() == ClassStatusEnum.ACTIVE
                            && x.getClassroomUuid().equals(schedule.getClassroomUuid())
                            && x.getTeacherUuid().equals(schedule.getTeacherUuid())
                            && x.getDayOfWeek().getValue() == schedule.getWeekDay()
                            && x.getTimeSlot().equals(schedule.getTimeSlot())))
                    .findFirst();
            if (optSchedule.isEmpty()) {
                schedule.setStatus(ClassStatusEnum.INACTIVE);
                // Find all histories since today  to delete (no need to keep future information of INACTIVE class)
                List<ClassScheduleHistory> openedHistories =
                        classScheduleHistoryRepository.findAllByClassScheduleUuidAndScheduleDateGreaterThanEqual(schedule.getUuid(),
                                new Date()
                        );
                classScheduleHistoryRepository.deleteAll(openedHistories);
            } else {
                ClassScheduleDTO scheduleToUpdate = optSchedule.get();
                schedule.setTeacherTimeSlot(scheduleToUpdate.getTeacherTimeSlot());
                schedule.setTeacherEffectiveDate(scheduleToUpdate.getTeacherStartDate());
                if (scheduleToUpdate.getForeignTeacherUuid() != null && scheduleToUpdate.getForeignTeacherStartDate() != null
                        && StringUtils.isNotBlank(scheduleToUpdate.getForeignTeacherTimeSlot())) {
                    schedule.setForeignTeacherUuid(scheduleToUpdate.getForeignTeacherUuid());
                    schedule.setForeignTeacherEffectiveDate(scheduleToUpdate.getForeignTeacherStartDate());
                    schedule.setForeignTeacherTimeSlot(scheduleToUpdate.getForeignTeacherTimeSlot());
                }
                if (scheduleToUpdate.getTeachingAssistantUuid() != null && scheduleToUpdate.getTeachingAssistantStartDate() != null
                        && StringUtils.isNotBlank(scheduleToUpdate.getTeachingAssistantTimeSlot())) {
                    schedule.setTeachingAssistantUuid(scheduleToUpdate.getTeachingAssistantUuid());
                    schedule.setTeachingAssistantEffectiveDate(scheduleToUpdate.getTeachingAssistantStartDate());
                    schedule.setTeachingAssistantTimeSlot(scheduleToUpdate.getTeachingAssistantTimeSlot());
                }
                if (scheduleToUpdate.getReviewerUuid() != null && scheduleToUpdate.getReviewerStartDate() != null) {
                    schedule.setReviewerUuid(scheduleToUpdate.getReviewerUuid());
                    schedule.setReviewerEffectiveDate(scheduleToUpdate.getReviewerStartDate());
                }
                existedSchedule.add(optSchedule.get());
            }
            classScheduleRepository.save(schedule);
        });
        // updated details of existed schedule (if have)
        classScheduleRepository.saveAll(classScheduleMapper.toClassScheduleEntities(existedSchedule, classEntity));
        requestedSchedule.removeAll(existedSchedule);
        if (!requestedSchedule.isEmpty()) {
            // Add new class schedule
            requestedSchedule.forEach(schedule -> schedule.setStatus(ClassStatusEnum.ACTIVE));
            List<ClassSchedule> newClassSchedule = IterableUtils.toList(
                    classScheduleRepository.saveAll(classScheduleMapper.toClassScheduleEntities(requestedSchedule,
                            classEntity))
            );
            // Add ALL active students in current class into new class schedule
            Map<UUID, List<StudentSchedule>> activeSchedule =
                    studentScheduleRepository.findAllByClassUuidAndStatusIn(classUuid,
                                    StudentScheduleStatusEnum.belongsToClass).stream()
                            .collect(Collectors.groupingBy(StudentSchedule::getStudentUuid, Collectors.mapping(x -> x,
                                    Collectors.toList())));
            activeSchedule.forEach((studentUuid, scheduleList) -> {
                StudentSchedule schedule = scheduleList.get(0);
                // cannot add all new class schedule because of different start date
                // so just adding 1 by 1
                newClassSchedule.forEach(classSchedule -> {
                    StudentClassRequest studentClassRequest = getStudentClassRequest(studentUuid, classSchedule, schedule);
                    Date potentialEndDate = this.getPotentialEndDate(classUuid, studentClassRequest.getStartDate(),
                            studentClassRequest.getNumberOfSessions());
                    // start enrolling to class
                    StudentSchedule newStudentSchedule = studentScheduleMapper.toNewStudentScheduleEntity(studentClassRequest,
                            classScheduleMapper.toClassScheduleDTOMinimalData(classSchedule), potentialEndDate);
                    newStudentSchedule.setCompletedQuantity(schedule.getCompletedQuantity());
                    newStudentSchedule.setLoaQuantity(schedule.getLoaQuantity());
                    newStudentSchedule.setTransferQuantity(schedule.getTransferQuantity());
                    newStudentSchedule.setLoaEffectiveDate(schedule.getLoaEffectiveDate());
                    studentScheduleRepository.save(newStudentSchedule);
                    // create class histories
                    classScheduleHistoryAdapter.createClassHistoriesAsync(classSchedule.getUuid(),
                            studentScheduleMapper.toStudentScheduleDTO(newStudentSchedule));
                });
            });
        }
        this.updateClassAuditTrails(classEntity.getUuid(), classDTORequest);
        return classMapper.toClassDTO(classEntity);
    }

    private void updateClassAuditTrails(UUID classUuid, ClassDTO classDTORequest) {
        List<ClassAuditTrail> classAuditTrails = new ArrayList<>();

        CurriculumInformation curriculum = classDTORequest.getCurriculum();
        if (curriculum != null) {
            ClassAuditTrail currentActiveCurriculum =
                    classAuditTrailRepository.findFirstByClassUuidAndObjectTypeAndToDateIsNull(classUuid,
                            ClassAuditTypeEnum.CURRICULUM_ADD);
            if (currentActiveCurriculum != null) {
                currentActiveCurriculum.setToDate(curriculum.getCurriculumStartDate());
                classAuditTrails.add(currentActiveCurriculum);
            }
            ClassAuditTrail curriculumAuditTrail = new ClassAuditTrail();
            curriculumAuditTrail.setClassUuid(classUuid);
            curriculumAuditTrail.setObjectType(ClassAuditTypeEnum.CURRICULUM_ADD);
            curriculumAuditTrail.setObjectUuid(curriculum.getCurriculumUuid());
            curriculumAuditTrail.setObjectId(curriculum.getCurriculumName());
            curriculumAuditTrail.setFromDate(curriculum.getCurriculumStartDate());
            classAuditTrails.add(curriculumAuditTrail);
        }

        ClassProcessInformation classProcess = classDTORequest.getClassProcess();
        if (classProcess != null) {
            ClassAuditTrail processAuditTrail = new ClassAuditTrail();
            processAuditTrail.setClassUuid(classUuid);
            processAuditTrail.setObjectType(ClassAuditTypeEnum.CLASS_PROCESS_ADD);
            processAuditTrail.setObjectId(classProcess.getClassProcessId());
            processAuditTrail.setFromDate(classProcess.getClassProcessStartDate());
            classAuditTrails.add(processAuditTrail);
        }

        List<ClassScheduleDTO> classScheduleList = classDTORequest.getSchedule();
        classScheduleList.forEach(schedule -> {
            if (schedule.getTeacherUuid() != null && schedule.getTeacherStartDate() != null
                    && StringUtils.isNotBlank(schedule.getTeacherTimeSlot())) {
                ClassAuditTrail teacherAuditTrail = new ClassAuditTrail();
                teacherAuditTrail.setClassUuid(classUuid);
                teacherAuditTrail.setObjectType(ClassAuditTypeEnum.TEACHER_UPDATE);
                teacherAuditTrail.setObjectUuid(schedule.getTeacherUuid());
                // optional objectId: get teacher timeslot + classroom
                teacherAuditTrail.setObjectId(schedule.getTeacherTimeSlot().concat(" | ").concat(schedule.getClassroomName()));
                // warn: classScheduleUuid might be NULL in case of creating
                teacherAuditTrail.setEntityRefUuid(schedule.getUuid());
                teacherAuditTrail.setEntityRefClazz(ClassSchedule.class);
                teacherAuditTrail.setFromDate(schedule.getTeacherStartDate());
                classAuditTrails.add(teacherAuditTrail);
            }
            if (schedule.getForeignTeacherUuid() != null && schedule.getForeignTeacherStartDate() != null
                    && StringUtils.isNotBlank(schedule.getForeignTeacherTimeSlot())) {
                ClassAuditTrail foreignTeacherAuditTrail = new ClassAuditTrail();
                foreignTeacherAuditTrail.setClassUuid(classUuid);
                foreignTeacherAuditTrail.setObjectType(ClassAuditTypeEnum.FOREIGN_TEACHER_UPDATE);
                foreignTeacherAuditTrail.setObjectUuid(schedule.getForeignTeacherUuid());
                // optional objectId: get foreign teacher timeslot + classroom
                foreignTeacherAuditTrail.setObjectId(schedule.getForeignTeacherTimeSlot().concat("-").concat(schedule.getClassroomName()));
                // warn: classScheduleUuid might be NULL in case of creating
                foreignTeacherAuditTrail.setEntityRefUuid(schedule.getUuid());
                foreignTeacherAuditTrail.setEntityRefClazz(ClassSchedule.class);
                foreignTeacherAuditTrail.setFromDate(schedule.getForeignTeacherStartDate());
                classAuditTrails.add(foreignTeacherAuditTrail);
            }
            if (schedule.getTeachingAssistantUuid() != null && schedule.getTeachingAssistantStartDate() != null
                    && StringUtils.isNotBlank(schedule.getTeachingAssistantTimeSlot())) {
                ClassAuditTrail taAuditTrail = new ClassAuditTrail();
                taAuditTrail.setClassUuid(classUuid);
                taAuditTrail.setObjectType(ClassAuditTypeEnum.TEACHING_ASSISTANT_UPDATE);
                taAuditTrail.setObjectUuid(schedule.getTeachingAssistantUuid());
                // optional objectId: get teaching assistant timeslot + classroom
                taAuditTrail.setObjectId(schedule.getTeachingAssistantTimeSlot().concat("-").concat(schedule.getClassroomName()));
                // warn: classScheduleUuid might be NULL in case of creating
                taAuditTrail.setEntityRefUuid(schedule.getUuid());
                taAuditTrail.setEntityRefClazz(ClassSchedule.class);
                taAuditTrail.setFromDate(schedule.getTeachingAssistantStartDate());
                classAuditTrails.add(taAuditTrail);
            }
            if (schedule.getReviewerUuid() != null && schedule.getReviewerStartDate() != null) {
                ClassAuditTrail reviewerAuditTrail = new ClassAuditTrail();
                reviewerAuditTrail.setClassUuid(classUuid);
                reviewerAuditTrail.setObjectType(ClassAuditTypeEnum.REVIEWER_UPDATE);
                reviewerAuditTrail.setObjectUuid(schedule.getReviewerUuid());
                // optional objectId: get classroom
                reviewerAuditTrail.setObjectId(schedule.getClassroomName());
                // warn: classScheduleUuid might be NULL in case of creating
                reviewerAuditTrail.setEntityRefUuid(schedule.getUuid());
                reviewerAuditTrail.setEntityRefClazz(ClassSchedule.class);
                reviewerAuditTrail.setFromDate(schedule.getReviewerStartDate());
                classAuditTrails.add(reviewerAuditTrail);
            }
        });

        classAuditTrailRepository.saveAll(classAuditTrails);
    }

    private static StudentClassRequest getStudentClassRequest(UUID studentUuid, ClassSchedule classSchedule, StudentSchedule schedule) {
        StudentClassRequest studentClassRequest = new StudentClassRequest();
        studentClassRequest.setStudentUuid(studentUuid);
        studentClassRequest.setStartDate(classSchedule.getStartDate());
        studentClassRequest.setClassScheduleUuids(List.of(classSchedule.getUuid()));
        studentClassRequest.setNumberOfSessions(schedule.getRegisteredQuantity());
        studentClassRequest.setStatus(StudentScheduleStatusEnum.STUDENT_LEARNING);
        return studentClassRequest;
    }

    @Override
    public void deleteClass(UUID classUuid) {
        classRepository.deleteById(classUuid);
    }

    @Override
    public BaseSearchResponse<ClassDTO> findClassesBy(ClassSearchCriteria criteria) {
        UUID teacherUuid = criteria.getTeacherUuid();
        if (CommonUtil.isTeacher(AppSecurityContext.getAuthentication())
                // temporary force teachers search by their own uuid
                && !AppSecurityContext.getUserUuid().equals(teacherUuid)) {
            teacherUuid = AppSecurityContext.getUserUuid();
        }
        Specification<Class> specs = Specification.where(ClassRepository.withBranchUuid(criteria.getBranchUuid()))
                .and(ClassRepository.withClassStatus(criteria.getClassStatus()))
                .and(ClassRepository.withTeacherUuid(teacherUuid))
                .and(ClassRepository.withAny(criteria.getAny()));
        Page<Class> classPaging = classRepository.findAll(specs, JPACriteriaUtil.buildPageRequest(criteria));
        return BaseSearchResponse.<ClassDTO>builder()
                .total(classPaging.getTotalElements())
                .currentPage(classPaging.getNumber())
                .results(criteria.isIncludeInactiveSchedule() ?
                        classMapper.toClassDTOListWithScheduleStatuses(classPaging.getContent(),
                                List.of(ClassStatusEnum.ACTIVE, ClassStatusEnum.INACTIVE))
                        : classMapper.toClassDTOList(classPaging.getContent()))
                .build();
    }

    @Override
    public BaseSearchResponse<MakeupClassHistory> findMakeUpClassHistoryBy(MakeupClassSearchCriteria criteria) {
        UUID teacherUuid = null;
        if (CommonUtil.isTeacher(AppSecurityContext.getAuthentication())) {
            teacherUuid = AppSecurityContext.getUserUuid();
        }
        List<ClassScheduleHistoryStatusEnum> makeupStatuses = criteria.getHistoryStatus() != null ?
                Collections.singletonList(criteria.getHistoryStatus()) : ClassScheduleHistoryStatusEnum.makeUpAndAbsenceStates;
        Specification<ClassScheduleHistory> specs =
                Specification.where(ClassScheduleHistoryRepository.withBranchUuid(criteria.getBranchUuid()))
                        .and(ClassScheduleHistoryRepository.withTeacherUuid(teacherUuid))
                        .and(ClassScheduleHistoryRepository.withActiveClass())
                        .and(ClassScheduleHistoryRepository.withActiveSchedule())
                        .and(ClassScheduleHistoryRepository.withActiveStudents())
                        .and(ClassScheduleHistoryRepository.withStudentUuid(criteria.getStudentUuid()))
                        .and(ClassScheduleHistoryRepository.withStatuses(makeupStatuses))
                        .and(ClassScheduleHistoryRepository.withinDateRange(criteria.getFrom(),
                                criteria.getTo()));
        Page<ClassScheduleHistory> historyPaging = classScheduleHistoryRepository.findAll(specs, JPACriteriaUtil.buildPageRequest(criteria));
        List<MakeupClassHistory> results = historyPaging.getContent().stream().map(classHistory -> MakeupClassHistory.builder()
                .uuid(classHistory.getUuid())
                .classScheduleUuid(classHistory.getClassScheduleUuid())
                .className(classHistory.getClassSchedule().getClassEntity().getClassName())
                .teacherName(classHistory.getTeacher() != null ? classHistory.getTeacher().getNiceName() : null)
                .absenceDate(classHistory.getAbsenceDate())
                .makeupDate(classHistory.getMakeupDate())
                .studentUuid(classHistory.getStudentUuid())
                .studentName(classHistory.getStudent().getNiceName())
                .note(classHistory.getDescription())
                .historyStatus(classHistory.getHistoryStatus())
                .build()).collect(Collectors.toList());
        return BaseSearchResponse.<MakeupClassHistory>builder()
                .total(historyPaging.getTotalElements())
                .currentPage(historyPaging.getNumber())
                .results(results)
                .build();
    }

    @Override
    public BaseSearchResponse<ClassScheduleHistoryDTO> findClassHistoriesBy(ClassScheduleHistorySearchCriteria criteria) {
        Specification<ClassScheduleHistory> specs = this.buildClassHistoriesSearchCriteria(criteria);
        Page<ClassScheduleHistory> historyPaging = classScheduleHistoryRepository.findAll(specs,
                JPACriteriaUtil.buildPageRequest(criteria));
        return BaseSearchResponse.<ClassScheduleHistoryDTO>builder()
                .total(historyPaging.getTotalElements())
                .currentPage(historyPaging.getNumber())
                .results(classScheduleHistoryMapper.toClassHistories(historyPaging.getContent()))
                .build();
    }

    private Specification<ClassScheduleHistory> buildClassHistoriesSearchCriteria(ClassScheduleHistorySearchCriteria criteria) {
        LocalDateTime startOfDay = null;
        LocalDateTime endOfDay = null;
        if (criteria.getScheduleDate() != null) {
            LocalDate localDate = DateTimeUtil.toICTLocalDate(criteria.getScheduleDate());
            startOfDay = localDate.atStartOfDay();
            endOfDay = localDate.atTime(LocalTime.MAX);
        }
        UUID teacherUuid = null;
        if (CommonUtil.isTeacher(AppSecurityContext.getAuthentication())) {
            teacherUuid = AppSecurityContext.getUserUuid();
        }
        return Specification.where(ClassScheduleHistoryRepository.withBranchUuid(criteria.getBranchUuid()))
                .and(ClassScheduleHistoryRepository.withActiveClass())
                .and(ClassScheduleHistoryRepository.withTeacherUuid(teacherUuid))
                .and(ClassScheduleHistoryRepository.withActiveSchedule())
                .and(ClassScheduleHistoryRepository.withActiveStudents())
                .and(ClassScheduleHistoryRepository.withClassUuid(criteria.getClassUuid()))
                .and(ClassScheduleHistoryRepository.withinDays(startOfDay, endOfDay))
                .and(ClassScheduleHistoryRepository.withClassSearchType(criteria.getClassSearchType()))
                .and(ClassScheduleHistoryRepository.withClassScheduleUuid(criteria.getClassScheduleUuid()));
    }

    @Override
    public List<ClassTimelineInformation> getPotentialTimelineOfStudent(UUID classUuid,
                                                                        UUID studentUuid,
                                                                        int registeredSessions,
                                                                        PaymentContractTypeEnum contractType) {
        Set<DayOfWeek> dayOfWeekSet = classScheduleRepository.findAllByClassUuidAndStatus(classUuid, ClassStatusEnum.ACTIVE).stream()
                .map(ClassSchedule::getWeekDay)
                .sorted()
                .map(DayOfWeek::of)
                .collect(Collectors.toCollection(TreeSet::new));
        if (contractType != PaymentContractTypeEnum.VIRTUAL_CONTRACT) {
            List<StudentSchedule> schedule =
                    studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(classUuid,
                            studentUuid, StudentScheduleStatusEnum.belongsToClass);
            Date startDate;
            if (schedule.isEmpty()) {
                startDate = new Date();
            } else {
                StudentSchedule studentSchedule = schedule.get(0);
                startDate = studentSchedule.getStartDate();
                if (studentSchedule.getStatus() == StudentScheduleStatusEnum.STUDENT_IN_DEBT) {
                    // get in debt quantity, it is negate
                    int inDebtQuantity = studentSchedule.getRegisteredQuantity() - studentSchedule.getCompletedQuantity();
                    // recalculate startDate -> start from the first in debt schedule
                    startDate = DateTimeUtil.getPotentialEndDateFrom(studentSchedule.getEndDate(), inDebtQuantity, dayOfWeekSet);
                }
            }
            Date endDate = this.getPotentialEndDate(classUuid, startDate, registeredSessions);
            return List.of(ClassTimelineInformation.builder()
                    .startDate(startDate)
                    .endDate(endDate)
                    .build());
        } else {
            List<StudentClassHistory> addedSessionsHistories = studentClassHistoryRepository.findAllByStudentUuidAndClassUuid(studentUuid, classUuid)
                    .stream()
                    .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.ADDITION)
                    .toList();
            return addedSessionsHistories.stream()
                    .map(sch -> {
                        Date startDate = sch.getStartDate();
                        Date endDate = this.getPotentialEndDate(classUuid, startDate, registeredSessions);
                        return ClassTimelineInformation.builder()
                                .uuid(sch.getUuid())
                                .addedSessions(sch.getUpdateQuantity())
                                .creationDate(Date.from(sch.getCreatedAt().atZone(DefaultConstant.DEFAULT_ICT_ZONE).toInstant()))
                                .startDate(startDate)
                                .endDate(endDate)
                                .build();
                    })
                    .toList();
        }
    }

    @Override
    public List<ClassTeacherHistory> getClassTeacherHistories(UUID classUuid) {
        List<ClassAuditTrail> auditTrails = classAuditTrailRepository.findAllByClassUuidAndObjectTypeOrderByFromDateAsc(classUuid, ClassAuditTypeEnum.TEACHER_UPDATE);
        List<StaffInformation> teachers = teacherAdapter.getAllTeachersByUuids(auditTrails.stream()
                .map(ClassAuditTrail::getObjectUuid)
                .toList());
        return auditTrails.stream()
                .filter(at -> teachers.stream().anyMatch(t -> t.getUuid().equals(at.getObjectUuid())))
                .sorted(Comparator.comparing(ClassAuditTrail::getFromDate).reversed())
                .map(at -> {
                    StaffInformation teacher =
                            teachers.stream().filter(t -> t.getUuid().equals(at.getObjectUuid())).findFirst().get();
                    return ClassTeacherHistory.builder()
                            .teacherUuid(teacher.getUuid())
                            .teacherName(teacher.getNiceName())
                            .teacherActiveDate(at.getFromDate())
                            .additionalInfo(at.getObjectId())
                            .description(at.getDescription())
                            .build();
                })
                .distinct()
                .toList();
    }

    @Override
    public List<ScheduleWeekInformation> getScheduleWeeks(UUID classUuid, int limitWeeks) {
        Class classEntity = findClassBy(classUuid, null);
        LocalDate startWeek = LocalDate.now().plusWeeks(1);
        ClassScheduleHistorySearchCriteria criteria = new ClassScheduleHistorySearchCriteria();
        criteria.setBranchUuid(classEntity.getBranchUuid());
        criteria.setClassUuid(classEntity.getUuid());

        List<ScheduleWeekInformation> scheduleWeekInformationList = new ArrayList<>();
        classEntity.getSchedule().stream()
                .collect(Collectors.groupingBy(ClassSchedule::getWeekDay,
                        Collectors.mapping(cs -> cs, Collectors.toList())))
                .forEach((weekDay, scheduleList) -> {
                    ClassSchedule schedule = scheduleList.stream()
                            .filter(cs -> cs.getStatus() != null)
                            // Get schedule by status priority: ACTIVE -> ON_HOLD -> INACTIVE
                            .min(Comparator.comparingInt(cs -> cs.getStatus().ordinal()))
                            .get();
                    DayOfWeek dayOfWeek = DayOfWeek.of(weekDay);
                    LocalDate startDate = startWeek.with(TemporalAdjusters.nextOrSame(dayOfWeek));
                    criteria.setClassScheduleUuid(schedule.getUuid());
                    for (int i = 0; i < limitWeeks; i++) {
                        Date scheduleDate = DateTimeUtil.fromICTLocalDate(startDate.minusWeeks(i));
                        if (schedule.getStatus() == ClassStatusEnum.INACTIVE
                                && scheduleDate.after(DateTimeUtil.fromICTLocalDate(schedule.getUpdatedAt().toLocalDate()))) {
                            continue;
                        }
                        if (scheduleDate.before(classEntity.getStartDate())) {
                            break;
                        }
                        criteria.setScheduleDate(scheduleDate);
                        List<ClassScheduleHistory> histories =
                                classScheduleHistoryRepository.findAll(this.buildClassHistoriesSearchCriteria(criteria));
                        scheduleWeekInformationList.add(ScheduleWeekInformation.builder()
                                .scheduleUuid(schedule.getUuid())
                                .scheduleDate(scheduleDate)
                                .dayOfWeek(dayOfWeek)
                                .active(schedule.getStatus() == ClassStatusEnum.ACTIVE)
                                .timeSlot(schedule.getTimeSlot())
                                .teacherName(schedule.getTeacher().getNiceName())
                                .fullyCheckedIn(histories.stream().noneMatch(h -> h.getHistoryStatus() == ClassScheduleHistoryStatusEnum.ACTIVE))
                                .notCheckedIn(histories.stream().allMatch(h -> h.getHistoryStatus() == ClassScheduleHistoryStatusEnum.ACTIVE))
                                .build());
                    }
                });

        return scheduleWeekInformationList;
    }

    @Override
    public Date getPotentialEndDate(UUID classUuid, Date startDate, int sessionsCount) {
        log.info("[PotentialEndDate] classUuid: {}", classUuid);
        Set<DayOfWeek> dayOfWeekSet = classScheduleRepository.findAllByClassUuidAndStatus(classUuid, ClassStatusEnum.ACTIVE).stream()
                .map(ClassSchedule::getWeekDay)
                .map(DayOfWeek::of)
                .collect(Collectors.toCollection(TreeSet::new));
        LocalDate localStartDate = DateTimeUtil.toICTLocalDate(startDate);
        List<Holiday> holidayList = holidayRepository.findAllByEndDateGreaterThanEqualAndStatusAndExcludedClassUuidsNotContains(
                startDate,
                HolidayStatusEnum.ACTIVE,
                classUuid.toString());
        List<LocalDateTime> holidays = DateTimeUtil.getDistinctDateTimeList(holidayMapper.toHolidayDTOList(holidayList));

        SimpleDateFormat dateFormatter = new SimpleDateFormat(DefaultConstant.DEFAULT_DATE_FORMAT);
        log.info("[PotentialEndDate] total sessions count: {} / date before update: {}",
                sessionsCount, dateFormatter.format(startDate));
        int totalDaysOff = 0;
        List<DayOfWeek> sortedDayOfWeeks =
                DateTimeUtil.rotateDayOfWeeksToGetStartAsFirstDate(dayOfWeekSet, localStartDate);
        LocalDate scheduleDate = localStartDate;
        int totalWeeksCount = (sessionsCount / dayOfWeekSet.size()) + 1;
        for (int i = 0; i < totalWeeksCount; i++) {
            for (DayOfWeek dayOfWeek : sortedDayOfWeeks) {
                scheduleDate = scheduleDate.with(TemporalAdjusters.nextOrSame(dayOfWeek));
                final LocalDateTime scheduleDateTime = scheduleDate.atStartOfDay();
                if (holidays.stream().anyMatch(holiday -> holiday.isEqual(scheduleDateTime))) {
                    totalDaysOff++;
                }
            }
        }

        Date potentialendDate = DateTimeUtil.getPotentialEndDateFrom(startDate, sessionsCount + totalDaysOff, dayOfWeekSet);
        log.info("[PotentialEndDate] total day-offs count: {} / date after updated: {}",
                totalDaysOff, dateFormatter.format(potentialendDate));
        return potentialendDate;
    }

    @Override
    public List<ClassAuditTrailDTO> findClassAdditionalInformation(UUID classUuid, ClassAuditTypeEnum auditType) {
        return classAuditTrailMapper.toClassAuditTrailDTOList(classAuditTrailRepository.findAllByClassUuidAndObjectTypeOrderByFromDateAsc(classUuid, auditType));
    }
}
