package brk.mgmt.common.intf.enums.students;

import java.util.Arrays;
import java.util.Set;

public enum StudentStatusEnum {
    STD_NEW("Chưa học"),
    STD_ACTIVE("Đang học", "Đã xong", "Chuyển lớp"),
    STD_TRIAL("Học thử"),
    STD_IN_DEBT("Nợ phí"),
    STD_TRIAL_IN_DEBT("Học thử nợ phí"),
    STD_LOA("Bảo lưu"), // Leave of absence
    STD_LIM("Tạm khoá"), // Leave in month
    STD_INACTIVE("Nghỉ học");

    public static final Set<StudentStatusEnum> studentStatuses = Set.of(STD_NEW, STD_ACTIVE, STD_TRIAL,
            STD_IN_DEBT, STD_TRIAL_IN_DEBT, STD_LOA, STD_LIM, STD_INACTIVE);

    private final String[] values;

    StudentStatusEnum(String... values) {
        this.values = values;
    }

    public String[] getValues() {
        if (values == null) {
            return new String[]{};
        }
        return values;
    }

    public static StudentStatusEnum of(String status) {
        if (status == null || status.isEmpty()) {
            return StudentStatusEnum.STD_NEW;
        }
        for (StudentStatusEnum stdStatus : StudentStatusEnum.studentStatuses) {
            if (Arrays.asList(stdStatus.getValues()).contains(status)) {
                return stdStatus;
            }
        }
        return StudentStatusEnum.STD_INACTIVE;
    }
}
