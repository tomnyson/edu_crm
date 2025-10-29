package omnibox.springframework.restinterface.constants;

import lombok.experimental.UtilityClass;

import java.time.ZoneId;

@UtilityClass
public class DefaultConstant {
    public static final int BCRYPT_STRENGTH = 12;

    // Patterns
    public static final String EMAIL_PATTERN = "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@"
            + "[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";
    public static final String DEFAULT_PASSWORD = "123456";
    public static final ZoneId DEFAULT_ICT_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    public static final String DEFAULT_COUNTRY_CODE = "VN";
    public static final String DEFAULT_COUNTRY = "Vietnam";
    public static final String DEFAULT_CURRENCY = "VND";
    public static final String DEFAULT_AMOUNT_FORMAT = "#,###";
    public static final String DEFAULT_DATE_FORMAT = "dd/MM/yyyy";

    // JWT
    public static final String REFRESH_COOKIE = "OmniF5";
    public static final String PRIMARY_CREDENTIALS = "OmniPCred";
    public static final long ACCESS_TOKEN_VALIDITY = 28800; // 8 hours
    public static final long REFRESH_TOKEN_VALIDITY = 86400; // 1 day

    // Claims
    public static final String DEFAULT_ROLE_PREFIX = "ROLE_";
    public static final String AUTHORITIES = "authorities";
    public static final String EMAIL_OR_USERNAME = "emailOrUsername";
    public static final String MOBILE = "mobile";
    public static final String COUNTRY_CODE = "countryCode";
}
