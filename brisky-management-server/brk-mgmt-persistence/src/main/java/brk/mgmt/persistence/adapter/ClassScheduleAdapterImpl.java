package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.ClassScheduleAdapter;
import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.repository.ClassScheduleRepository;
import brk.mgmt.persistence.mapper.ClassScheduleMapper;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Log4j2
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClassScheduleAdapterImpl implements ClassScheduleAdapter {
    ClassScheduleRepository classScheduleRepository;
    ClassScheduleMapper classScheduleMapper;

    @Override
    public List<ClassScheduleDTO> findClassScheduleByClassUuid(UUID classUuid) {
        List<ClassSchedule> classScheduleList = classScheduleRepository.findAllByClassUuidAndStatus(classUuid, ClassStatusEnum.ACTIVE);
        return classScheduleMapper.toAllActiveClassScheduleDTOList(classScheduleList);
    }

    @Override
    public List<UUID> findOnHoldClassScheduleUuids() {
        return classScheduleRepository.findAllOnHoldScheduleUuids();
    }

    @Override
    public List<ClassScheduleDTO> findClassScheduleList(UUID classUuid, List<UUID> classScheduleUuids) {
        List<ClassSchedule> classScheduleList = classScheduleRepository.findAllByClassUuidAndUuidIn(classUuid,
                classScheduleUuids);
        return classScheduleMapper.toAllActiveClassScheduleDTOList(classScheduleList);
    }
}
