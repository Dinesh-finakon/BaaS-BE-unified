package com.bankaudit.constants;

public final class BankAuditConstant {

    private BankAuditConstant() {
        // prevent instantiation
    }

    // Regex patterns
    public static final String REGEX_PASSWORD = "((?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%]).{6,20})";
    public static final String REGEX_EMAIL = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

    // Pagination defaults
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 10;

    // Status codes
    public static final String STATUS_DRAFT = "DF";
    public static final String STATUS_UNAUTHORIZED = "U";
    public static final String STATUS_AUTHORIZED = "A";
    public static final String STATUS_REJECTED = "R";
    public static final String STATUS_MODIFIED = "M";
    public static final String STATUS_INACTIVE = "I";
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_INACTIVE_ENTITY = "Inactive";
    public static final String STATUS_LOCKED = "Locked";
    public static final String STATUS_CLOSED = "Closed";
    public static final String STATUS_DELETED = "Deleted";

    // Common values
    public static final String YES = "Y";
    public static final String NO = "N";
    public static final String SUCCESS = "Success";
    public static final String FAILURE = "Failure";

    // Directory paths
    public static final String DIR_DOC_UPLOAD = "docUpload";
    public static final String DIR_TEMPLATE_UPLOAD = "templateUpload";
    public static final String DIR_DOC_UPLOAD_JASPER = "jasperReports";
    public static final String DIR_DOC_UPLOAD_LETTERS = "letters";
    public static final String DIR_DOC_UPLOAD_REPORTS = "reports";

    // Document types
    public static final String[] DOCUMENT_TYPES_IMAGE = {"jpg", "jpeg", "png", "gif", "bmp"};
    public static final String[] DOCUMENT_TYPES_DOC = {"pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv"};
    public static final String[] DOCUMENT_TYPES_ALL = {"jpg", "jpeg", "png", "gif", "bmp", "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv"};
}
