package com.health.support.metadata.exception;

/**
 * Error Code Enumeration
 * Standardized error codes for the metadata service
 */
public enum ErrorCode {

    // Authentication & Authorization (2xxx)
    UNAUTHORIZED(2001, "Unauthorized access"),
    TOKEN_EXPIRED(2002, "Authentication token has expired"),
    INSUFFICIENT_PERMISSIONS(3001, "User lacks required permissions"),

    // Resource Not Found (4xxx)
    TABLE_NOT_FOUND(4001, "Metadata table not found"),
    FIELD_NOT_FOUND(4002, "Metadata field not found"),
    RELATION_NOT_FOUND(4003, "Metadata relation not found"),
    RESOURCE_NOT_FOUND(4004, "Requested resource does not exist"),

    // Validation Errors (5xxx)
    VALIDATION_ERROR(5001, "Input validation failed"),
    INVALID_INPUT(5002, "Invalid input provided"),
    DUPLICATE_TABLE_CODE(5003, "Table code already exists"),
    DUPLICATE_FIELD_CODE(5004, "Field code already exists in table"),
    CONSTRAINT_VIOLATION(5005, "Database constraint violated"),
    INVALID_TABLE_CODE_FORMAT(5006, "Table code format is invalid"),
    INVALID_FIELD_TYPE(5007, "Invalid field type specified"),

    // Business Logic Errors (6xxx)
    INVALID_OPERATION(6001, "Operation not allowed"),
    CONCURRENT_MODIFICATION(6002, "Resource was modified by another user"),
    VERSION_CONFLICT(6003, "Version conflict detected"),
    CANNOT_DELETE_SYSTEM_FIELD(6004, "Cannot delete system field"),
    CANNOT_MODIFY_PUBLISHED_TABLE(6005, "Cannot modify published table"),
    TABLE_HAS_RELATIONS(6006, "Table has existing relations"),
    FIELD_HAS_RELATIONS(6007, "Field has existing relations"),

    // Database Errors (7xxx)
    DATABASE_ERROR(7001, "Database operation failed"),
    QUERY_EXECUTION_ERROR(7002, "Query execution failed"),

    // Server Errors (8xxx)
    INTERNAL_SERVER_ERROR(8000, "Internal server error"),
    SERVICE_UNAVAILABLE(8001, "Service temporarily unavailable");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
