package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassTypeEnum;
import brk.mgmt.common.intf.model.admin.ClassProcessInformation;
import brk.mgmt.common.intf.model.admin.CurriculumInformation;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassDTO {
    UUID uuid;
    UUID branchUuid;
    UUID courseUuid;
    String courseName;
    String branchName;
    String classId;
    String className;
    String classAgeLevel;
    Date startDate;
    Date endDate;
    ClassTypeEnum classType;
    ClassStatusEnum classStatus;
    List<ClassScheduleDTO> schedule;
    CurriculumInformation curriculum;
    ClassProcessInformation classProcess;
}
