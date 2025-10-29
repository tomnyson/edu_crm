package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.dto.ClassScheduleDTO;

import java.util.List;
import java.util.UUID;

public interface ClassScheduleAdapter {

    List<ClassScheduleDTO> findClassScheduleByClassUuid(UUID classUuid);

    List<UUID> findOnHoldClassScheduleUuids();

    List<ClassScheduleDTO> findClassScheduleList(UUID classUuid, List<UUID> classScheduleUuids);
}
