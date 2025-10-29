package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.StudentClassHistoryDTO;
import brk.mgmt.persistence.jpa.entity.StudentClassHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface StudentClassHistoryMapper {
    @Mapping(target = "studentName", source = "studentClassHistory.student.niceName")
    @Mapping(target = "className", source = "studentClassHistory.classEntity.className")
    StudentClassHistoryDTO toStudentClassHistoryDTO(StudentClassHistory studentClassHistory);

    List<StudentClassHistoryDTO> toStudentClassHistoryDTOList(List<StudentClassHistory> studentClassHistories);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "classEntity", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "student", ignore = true)
    StudentClassHistory toStudentClassHistory(StudentClassHistoryDTO studentClassHistoryDTO);
}
