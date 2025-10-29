package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.dto.ClassDTO;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassInformation {
    ClassDTO classDetails;
    Long totalStudents;
    Long trialStudents;
    Long learningStudents;
    Long inDebtStudents;
    Long loaStudents;
    List<CurriculumInformation> curriculums;
    List<ClassProcessInformation> classProcesses;
}
