package com.base.constant;

public class BaseConstant {
    public static final String DATE_FORMAT = "dd/MM/yyyy";
    public static final String DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm:ss";

    public static final String X_CLIENT_WEB = "WEB";

    public static final Integer USER_KIND_ADMIN = 1;
    public static final Integer USER_KIND_STAFF = 2;
    public static final Integer USER_KIND_OWNER = 3;
    public static final Integer USER_KIND_RENTER = 4;

    public static final Integer STATUS_ACTIVE = 1;
    public static final Integer STATUS_PENDING = 0;
    public static final Integer STATUS_LOCK = -1;
    public static final Integer STATUS_DELETE = -2;

    public static final String SETTING_GROUP_NAME_RENTAL = "rental_config";
    public static final String SETTING_GROUP_NAME_VNPAY = "vnpay_config";

    public static final Integer CATEGORY_KIND_SUPPORT_TICKET = 4;
    public static final Integer CATEGORY_KIND_HANDOVER_FEE = 5;

    public static final int ADMINISTRATIVE_AREA_KIND_PROVINCE = 1; // Tỉnh / Thành phố
    public static final int ADMINISTRATIVE_AREA_KIND_WARD = 3;

    public static final Integer ROLE_KIND_ADMIN = 1;
    public static final Integer ROLE_KIND_STAFF = 2;
    public static final Integer ROLE_KIND_OWNER = 3;
    public static final Integer ROLE_KIND_RENTER = 4;

    public static final Integer MAX_ATTEMPT_FORGET_PWD = 5;
    public static final int MAX_TIME_FORGET_PWD = 5 * 60 * 1000; //5 minutes
    public static final Integer MAX_ATTEMPT_LOGIN = 5;

    public static final String SETTING_DATA_TYPE_INT = "int";
    public static final String SETTING_DATA_TYPE_STRING = "string";
    public static final String SETTING_DATA_TYPE_BOOLEAN = "boolean";
    public static final String SETTING_DATA_TYPE_DOUBLE = "double";
    public static final String SETTING_DATA_TYPE_RICH_TEXT = "richText";
    public static final String SETTING_DATA_TYPE_JSON = "json";
    public static final String SETTING_DATA_TYPE_FILE = "file";

    public static final Integer CAR_DOCUMENT_TYPE_REGISTRATION = 1;
    public static final Integer CAR_DOCUMENT_TYPE_INSPECTION = 2;

    public static final Integer CAR_FUEL_TYPE_GASOLINE = 1;
    public static final Integer CAR_FUEL_TYPE_DIESEL = 2;
    public static final Integer CAR_FUEL_TYPE_ELECTRIC = 3;
    public static final Integer CAR_FUEL_TYPE_HYBRID = 4;

    public static final Integer CAR_TRANSMISSION_TYPE_MANUAL = 1;
    public static final Integer CAR_TRANSMISSION_TYPE_AUTOMATIC = 2;

    public static final Integer CAR_STATE_PENDING = 1;
    public static final Integer CAR_STATE_VERIFIED = 2;
    public static final Integer CAR_STATE_REJECTED = 3;

    public static final Integer USER_IDENTIFICATION_STATE_PENDING = 1;
    public static final Integer USER_IDENTIFICATION_STATE_VERIFIED = 2;
    public static final Integer USER_IDENTIFICATION_STATE_REJECTED = 3;

    public static final Integer USER_IDENTIFICATION_TYPE_CCCD = 1;
    public static final Integer USER_IDENTIFICATION_TYPE_GPLX = 2;

    public static final Integer BOOKING_STATE_PENDING = 1;
    public static final Integer BOOKING_STATE_CONFIRMED = 2;
    public static final Integer BOOKING_STATE_PICKED_UP = 3;
    public static final Integer BOOKING_STATE_RETURNED = 4;
    public static final Integer BOOKING_STATE_COMPLETED = 5;
    public static final Integer BOOKING_STATE_CANCELLED = 6;

    public static final Integer BOOKING_PAYMENT_STATUS_UNPAID = 1;
    public static final Integer BOOKING_PAYMENT_STATUS_DEPOSIT_PAID = 2;
    public static final Integer BOOKING_PAYMENT_STATUS_FULLY_PAID = 3;
    public static final Integer BOOKING_PAYMENT_STATUS_REFUND_PENDING = 4;
    public static final Integer BOOKING_PAYMENT_STATUS_REFUNDED = 5;
    public static final Integer BOOKING_PAYMENT_STATUS_REFUND_REJECTED = 6;

    public static final Integer BOOKING_HISTORY_STATUS_PENDING = 1;
    public static final Integer BOOKING_HISTORY_STATUS_CONFIRMED = 2;
    public static final Integer BOOKING_HISTORY_STATUS_PICKED_UP = 3;
    public static final Integer BOOKING_HISTORY_STATUS_RETURNED = 4;
    public static final Integer BOOKING_HISTORY_STATUS_CANCELLED = 5;
    public static final Integer BOOKING_HISTORY_STATUS_COMPLETED = 6;

    public static final Integer SUPPORT_TICKET_STATE_OPEN = 1;
    public static final Integer SUPPORT_TICKET_STATE_IN_PROGRESS = 2;
    public static final Integer SUPPORT_TICKET_STATE_CLOSED = 3;

    public static final Integer REPORT_TYPE_PICKUP = 1;
    public static final Integer REPORT_TYPE_RETURN = 2;

    public static final Integer HANDOVER_REPORT_STATE_PENDING = 0;
    public static final Integer HANDOVER_REPORT_STATE_CONFIRMED = 1;

    public static final Integer PROMOTION_TYPE_FIXED = 1;
    public static final Integer PROMOTION_TYPE_PERCENTAGE = 2;

    public static final Integer PROMOTION_STATE_PENDING = 1;
    public static final Integer PROMOTION_STATE_ACTIVE = 2;
    public static final Integer PROMOTION_STATE_PAUSED = 3;
    public static final Integer PROMOTION_STATE_OUT_OF_STOCK = 4;
    public static final Integer PROMOTION_STATE_FINISHED = 5;

    // Transaction type codes
    public static final Integer TRANSACTION_TYPE_DEPOSIT   = 1;
    public static final Integer TRANSACTION_TYPE_REMAINING = 2;
    public static final Integer TRANSACTION_TYPE_FULL      = 3;
    public static final Integer TRANSACTION_TYPE_REFUND    = 4;

    // Transaction direction codes
    public static final Integer TRANSACTION_DIRECTION_INBOUND  = 1;
    public static final Integer TRANSACTION_DIRECTION_OUTBOUND = 2;

    // Transaction gateway codes
    public static final Integer TRANSACTION_GATEWAY_VNPAY = 1;
    public static final Integer TRANSACTION_GATEWAY_MOMO = 2;

    // Transaction state codes
    public static final Integer TRANSACTION_STATE_PENDING = 1;
    public static final Integer TRANSACTION_STATE_SUCCESS = 2;
    public static final Integer TRANSACTION_STATE_FAILED = 3;
    public static final Integer TRANSACTION_STATE_CANCELLED = 4;
    public static final Integer TRANSACTION_STATE_REFUNDED = 5;
    public static final Integer TRANSACTION_STATE_REJECTED = 6;

    public static final String MSG_HISTORY_CREATE = "Đặt xe. %s";
    public static final String MSG_HISTORY_CANCEL = "Hủy đơn. Lý do: %s";
    public static final String MSG_HISTORY_CONFIRM = "Đã xác nhận đơn";
    public static final String MSG_HISTORY_HANDOVER = "Bàn giao: %s km, %s%% xăng %s";
    public static final String MSG_HISTORY_RETURN = "Thu hồi: %s km, %s%% xăng %s";
    public static final String MSG_HISTORY_COMPLETE = "Hoàn tất. Phí phát sinh: %s. %s";

    public static final String MSG_HISTORY_PICKED_UP = "Đã bàn giao xe cho người thuê";
    public static final String MSG_HISTORY_RETURNED  = "Chủ xe đã nhận lại xe. Chờ thanh toán phần còn lại";
    public static final String MSG_HISTORY_COMPLETED = "Chuyến đi đã hoàn thành";

    public static final String MSG_HISTORY_REFUND_REQUEST = "Yêu cầu hoàn tiền đã được tạo. Lý do: %s";
    public static final String MSG_HISTORY_REFUND_APPROVED = "Yêu cầu hoàn tiền đã được duyệt.";
    public static final String MSG_HISTORY_REFUND_REJECTED = "Yêu cầu hoàn tiền bị từ chối. Lý do: %s";
    public static final String MSG_HISTORY_REFUND_COMPLETED = "Hoàn tiền thành công. Mã giao dịch: %s";

    public static final String UNAVAILABLE_TYPE_BOOKING = "BOOKING";
    public static final String UNAVAILABLE_TYPE_EXCEPTION = "EXCEPTION";

    // Setting keys for rental_config group
    public static final String SETTING_KEY_CANCEL_DEADLINE_HOURS = "booking_cancel_deadline_hours";
}
