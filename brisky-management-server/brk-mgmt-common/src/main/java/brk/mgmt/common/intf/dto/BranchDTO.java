package brk.mgmt.common.intf.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BranchDTO {
    UUID uuid;
    String branchId;
    String branchName;
    String countryCode;
    Integer zipCode;
    String state;
    String city;
    String address1;
    String address2;
    String address3;
}
