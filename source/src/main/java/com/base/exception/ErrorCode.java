package com.base.exception;

public class ErrorCode {
    /**
     * General error code
     * */
    public static final String GENERAL_ERROR_REQUIRE_PARAMS = "ERROR-GENERAL-0000";
    public static final String GENERAL_ERROR_NOT_HAS_PERMISSION = "ERROR-GENERAL-0001";

     /**
      * Starting error code Promotion
      * */
    public static final String PROMOTION_ERROR_NOT_FOUND = "ERROR-PROMOTION-0000";
    public static final String PROMOTION_ERROR_ALREADY_EXIST = "ERROR-PROMOTION-0001";
    public static final String PROMOTION_ERROR_INACTIVE = "ERROR-PROMOTION-0002";
    public static final String PROMOTION_ERROR_EXPIRED = "ERROR-PROMOTION-0003";
    public static final String PROMOTION_ERROR_NOT_STARTED = "ERROR-PROMOTION-0004";
    public static final String PROMOTION_ERROR_OUT_OF_STOCK = "ERROR-PROMOTION-0005";
    public static final String PROMOTION_ERROR_INVALID_DATE_RANGE = "ERROR-PROMOTION-0006";
    public static final String PROMOTION_ERROR_NEGATIVE_VALUE = "ERROR-PROMOTION-0007";
    public static final String PROMOTION_ERROR_DISCOUNT_EXCEEDS_LIMIT = "ERROR-PROMOTION-0008";
    public static final String PROMOTION_ERROR_CANNOT_MODIFY_ACTIVE = "ERROR-PROMOTION-0009";
    public static final String PROMOTION_ERROR_INVALID_STATE_TRANSITION = "ERROR-PROMOTION-0010";

    /**
     * Starting error code Coupon
     * */
    public static final String COUPON_ERROR_NOT_FOUND = "ERROR-COUPON-0000";
    public static final String COUPON_ERROR_ALREADY_COLLECTED = "ERROR-COUPON-0001";
    public static final String COUPON_ERROR_ALREADY_USED = "ERROR-COUPON-0002";
    public static final String COUPON_ERROR_NOT_OWNED_BY_USER = "ERROR-COUPON-0003";
    public static final String COUPON_ERROR_OUT_OF_STOCK = "ERROR-COUPON-0004";

    /**
     * Starting error code Account
     * */
    public static final String ACCOUNT_ERROR_UNKNOWN = "ERROR-ACCOUNT-0000";
    public static final String ACCOUNT_ERROR_USERNAME_EXIST = "ERROR-ACCOUNT-0001";
    public static final String ACCOUNT_ERROR_NOT_FOUND = "ERROR-ACCOUNT-0002";
    public static final String ACCOUNT_ERROR_EMAIL_EXISTS = "ERROR-ACCOUNT-0003";
    public static final String ACCOUNT_ERROR_WRONG_HASH_RESET_PASS = "ERROR-ACCOUNT-0004";
    public static final String ACCOUNT_ERROR_LOCKED = "ERROR-ACCOUNT-0005";
    public static final String ACCOUNT_ERROR_OPT_INVALID = "ERROR-ACCOUNT-0006";
    public static final String ACCOUNT_ERROR_LOGIN = "ERROR-ACCOUNT-0007";
    public static final String ACCOUNT_ERROR_MERCHANT_LOGIN_ERROR_DEVICE = "ERROR-ACCOUNT-0008";
    public static final String ACCOUNT_ERROR_MERCHANT_LOGIN_ERROR_STORE = "ERROR-ACCOUNT-0009";
    public static final String ACCOUNT_ERROR_MERCHANT_LOGIN_WRONG_STORE = "ERROR-ACCOUNT-0010";
    public static final String ACCOUNT_ERROR_MERCHANT_SERVICE_NOT_REGISTER = "ERROR-ACCOUNT-0011";
    public static final String ACCOUNT_ERROR_NOT_ALLOW_DELETE_SUPPER_ADMIN = "ERROR-ACCOUNT-0012";

    /**
     * Starting error code role
     * */
    public static final String ROLE_ERROR_NOT_FOUND = "ERROR-ROLE-0000";
    public static final String ROLE_ERROR_EXIST = "ERROR-ROLE-0001";
    public static final String ROLE_ERROR_NOT_ALLOW_DELETE_SYSTEM_ROLE = "ERROR-ROLE-0002";
    public static final String ROLE_ERROR_EXISTED_ACCOUNT = "ERROR-ROLE-0003";

    /**
     * Starting error code category
     * */
    public static final String CATEGORY_ERROR_NOT_FOUND = "ERROR-CATEGORY-0000";
    public static final String CATEGORY_ERROR_INVALID_PARENT = "ERROR-CATEGORY-0001";
    public static final String CATEGORY_ERROR_KIND_INVALID = "ERROR-CATEGORY-0003";
    public static final String CATEGORY_ERROR_HAS_CHILDREN = "ERROR-CATEGORY-0004";

    /**
     * Starting error code user
     * */
    public static final String USER_ERROR_NOT_FOUND = "ERROR-USER-0000";
    public static final String USER_ERROR_CANNOT_DELETE_SUPER_ADMIN = "ERROR-USER-0003";

    /**
     * Starting error code location
     * */
    public static final String ADMINISTRATIVE_AREA_ERROR_NOT_FOUND = "ERROR-LOCATION-0000";
    public static final String ADMINISTRATIVE_AREA_ERROR_EXISTED = "ERROR-LOCATION-0001";
    public static final String ADMINISTRATIVE_AREA_ERROR_INVALID = "ERROR-LOCATION-0002";
    public static final String ADMINISTRATIVE_AREA_ERROR_HAS_CHILDREN = "ERROR-LOCATION-0003";

    /**
     * Authentication error code
     */
    public static final String AUTH_ERROR_PASSWORD_INVALID = "ERROR-AUTH-0000";
    public static final String AUTH_ERROR_NEW_PASSWORD_SAME_AS_OLD = "ERROR-AUTH-0001";
    public static final String AUTH_ERROR_INVALID_OTP = "ERROR-AUTH-0002";
    public static final String AUTH_ERROR_OTP_EXPIRED = "ERROR-AUTH-0005";
    public static final String AUTH_GRANT_TYPE_PASSWORD_ERROR_USERNAME_BLANK = "ERROR-AUTH-0003";
    public static final String AUTH_GRANT_TYPE_PASSWORD_ERROR_PASSWORD_BLANK = "ERROR-AUTH-0004";
    /**
     * Starting error code DATABASE_ERROR
     *
     */
    public static final String ERROR_DB_QUERY = "ERROR-DB-QUERY-0000";
    /**
     * Starting error code AUTH
     *
     */
    public static final String ERROR_FORBIDDEN = "ERROR-AUTH-0000";
    public static final String ERROR_INVALID_TOKEN = "ERROR-AUTH-0001";
    public static final String ERROR_UNAUTHORIZED = "ERROR-AUTH-0002";
    /**
     * Starting error code INTERNAL
     */
    public static final String ERROR_INTERNAL_SERVER = "ERROR_INTERNAL_SERVER";
    /**
     * Starting error code INTERNAL
     */
    public static final String ERROR_NOT_FOUND = "ERROR_NOT_FOUND";
    public static final String ERROR_VALIDATION = "ERROR_VALIDATION";
    public static final String ERROR_BAD_REQUEST = "ERROR_BAD_REQUEST";
    /**
     * Starting error code FILE
     */
    public static final String FILE_ERROR_UPLOAD_TYPE_INVALID = "ERROR-FILE_0000";
    /**
     * Starting error code UNVALID FORM
     *
     */
    public static final String FORM_ERROR_UNVALID = "ERROR-FORM-0000";
    public static final String SETTING_ERROR_NOT_FOUND = "ERROR-SETTING-0000";
    public static final String SETTING_ERROR_CANNOT_DELETE_SYSTEM = "ERROR-SETTING-0001";
    public static final String SETTING_ERROR_EXISTED_ROLE_NAME_AND_KEY_NAME = "ERROR-SETTING-0004";

    public static final String FEATURE_ERROR_NOT_FOUND = "ERROR-FEATURE-0000";

    public static final String CAR_NOT_FOUND = "ERROR-CAR-0000";
    public static final String CAR_MODEL_NOT_FOUND = "ERROR-CAR-MODEL-0000";
    public static final String CAR_PRICING_NOT_FOUND = "ERROR-CAR-PRICING-0000";
    public static final String CAR_PRICING_CANNOT_DELETE_DEFAULT = "ERROR-CAR-PRICING-0001";
    public static final String CAR_CALENDAR_EXCEPTION_NOT_FOUND = "ERROR-CAR-CALENDAR-EXCEPTION-0000";
    public static final String CAR_CALENDAR_EXCEPTION_ERROR_TIME_CONFLICT = "ERROR-CAR-CALENDAR-EXCEPTION-0001";
    public static final String CAR_PLATE_NUMBER_EXISTED = "ERROR-CAR-0001";

    public static final String BOOKING_ERROR_NOT_FOUND = "ERROR-BOOKING-0000";
    public static final String BOOKING_ERROR_INVALID_STATE = "ERROR-BOOKING-0001";
    public static final String BOOKING_ERROR_PERMISSION_DENIED = "ERROR-BOOKING-0002";
    public static final String BOOKING_ERROR_TIME_CONFLICT = "ERROR-BOOKING-0003";
    public static final String BOOKING_ERROR_DATE_INVALID = "ERROR-BOOKING-0004";
    public static final String BOOKING_ERROR_AMOUNT_TOO_LOW = "ERROR-BOOKING-0005";
    public static final String BOOKING_ERROR_NOT_PAID_FULLY = "ERROR-BOOKING-0006";

    public static final String REVIEW_ERROR_NOT_FOUND = "ERROR-REVIEW-0000";

    public static final String USER_IDENTIFICATION_ERROR_NOT_FOUND = "ERROR-USER-IDENTIFICATION-0000";
    public static final String USER_IDENTIFICATION_ERROR_USER_ALREADY_LINKED = "ERROR-USER-IDENTIFICATION-0001";
    public static final String USER_IDENTIFICATION_ERROR_ALREADY_EXISTS = "ERROR-USER-IDENTIFICATION-0002";
    public static final String USER_IDENTIFICATION_ERROR_INVALID_STATE = "ERROR-USER-IDENTIFICATION-0003";
    public static final String USER_IDENTIFICATION_ERROR_PERMISSION_DENIED = "ERROR-USER-IDENTIFICATION-0004";

     public static final String USER_IDENTIFICATION_LOG_ERROR_NOT_FOUND = "ERROR-USER-IDENTIFICATION-LOG-0000";

      /**
       * Starting error code SUPPORT REF TYPE CATEGORY
       */
     public static final String SUPPORT_REF_TYPE_CATEGORY_ERROR_NOT_FOUND = "ERROR-SUPPORT-REF-TYPE-CATEGORY-0000";
     public static final String SUPPORT_REF_TYPE_CATEGORY_ERROR_ALREADY_EXIST = "ERROR-SUPPORT-REF-TYPE-CATEGORY-0001";
     public static final String SUPPORT_REF_TYPE_CATEGORY_ERROR_INVALID_CATEGORY_KIND = "ERROR-SUPPORT-REF-TYPE-CATEGORY-0002";

     /**
      * Starting error code SUPPORT REF TYPE
      */
     public static final String SUPPORT_REF_TYPE_ERROR_NOT_FOUND = "ERROR-SUPPORT-REF-TYPE-0000";
     public static final String SUPPORT_REF_TYPE_ERROR_ALREADY_EXIST = "ERROR-SUPPORT-REF-TYPE-0001";

     /**
      * Starting error code SUPPORT TICKET
      */
     public static final String SUPPORT_TICKET_ERROR_NOT_FOUND = "ERROR-SUPPORT-TICKET-0000";
     public static final String SUPPORT_TICKET_ERROR_INVALID_STATE = "ERROR-SUPPORT-TICKET-0001";
     public static final String SUPPORT_TICKET_ERROR_PERMISSION_DENIED = "ERROR-SUPPORT-TICKET-0002";
     public static final String SUPPORT_TICKET_ERROR_ALREADY_CLOSED = "ERROR-SUPPORT-TICKET-0003";
     public static final String SUPPORT_TICKET_ERROR_NOT_OPEN = "ERROR-SUPPORT-TICKET-0004";
     public static final String SUPPORT_TICKET_ERROR_INVALID_CATEGORY_REF_TYPE = "ERROR-SUPPORT-TICKET-0005";
     public static final String SUPPORT_TICKET_ERROR_REF_ID_NOT_FOUND = "ERROR-SUPPORT-TICKET-0006";

      /**
       * Starting error code PAYMENT
       */
     public static final String PAYMENT_ERROR_DUPLICATE_PENDING = "ERROR-PAYMENT-0000";
     public static final String PAYMENT_ERROR_INVALID_SIGNATURE = "ERROR-PAYMENT-0001";
     public static final String PAYMENT_ERROR_NOT_FOUND = "ERROR-PAYMENT-0002";
     public static final String PAYMENT_ERROR_INVALID_STATE = "ERROR-PAYMENT-0003";
     public static final String PAYMENT_ERROR_NOTHING_TO_REFUND = "ERROR-PAYMENT-0004";
     public static final String PAYMENT_ERROR_ALREADY_PAID = "ERROR-PAYMENT-0005";
      public static final String PAYMENT_ERROR_INVALID_TYPE = "ERROR-PAYMENT-0006";
      public static final String PAYMENT_ERROR_REFUND_NOT_PENDING = "ERROR-PAYMENT-0007";
      public static final String PAYMENT_ERROR_REFUND_ALREADY_PROCESSED = "ERROR-PAYMENT-0008";
      public static final String PAYMENT_ERROR_REFUND_NOT_FOUND = "ERROR-PAYMENT-0009";

     /**
      * Starting error code HANDOVER REPORT
      */
     public static final String HANDOVER_REPORT_ERROR_NOT_FOUND = "ERROR-HANDOVER-REPORT-0000";
     public static final String HANDOVER_REPORT_ERROR_CANNOT_UPDATE_CONFIRMED = "ERROR-HANDOVER-REPORT-0001";
     public static final String HANDOVER_REPORT_ERROR_CANNOT_DELETE_CONFIRMED = "ERROR-HANDOVER-REPORT-0002";

     /**
      * Starting error code USER FAVORITE CAR
      */
     public static final String USER_FAVORITE_CAR_ERROR_NOT_FOUND = "ERROR-USER-FAVORITE-CAR-0000";
     public static final String USER_FAVORITE_CAR_ERROR_ALREADY_FAVORITED = "ERROR-USER-FAVORITE-CAR-0001";
     public static final String USER_FAVORITE_CAR_ERROR_ONLY_RENTER = "ERROR-USER-FAVORITE-CAR-0002";
}
