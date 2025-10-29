package omnibox.springframework.restinterface;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ErrorResponse {
    private int httpStatus;
    private String message;
    private String messageKey;
    private String reason;
}
