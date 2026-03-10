package com.health.support.metadata.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when attempting to create a table with a duplicate code
 */
public class DuplicateTableCodeException extends MetadataException {

    public DuplicateTableCodeException(String tableCode) {
        super(
            ErrorCode.DUPLICATE_TABLE_CODE,
            "Table code already exists: " + tableCode,
            HttpStatus.CONFLICT,
            java.util.Map.of("tableCode", tableCode)
        );
    }
}
