package com.health.support.metadata.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Exception thrown when a metadata table is not found
 */
public class TableNotFoundException extends MetadataException {

    public TableNotFoundException(Long id) {
        super(
            ErrorCode.TABLE_NOT_FOUND,
            "Table not found: " + id,
            HttpStatus.NOT_FOUND,
            Map.of("tableId", id)
        );
    }

    public TableNotFoundException(String tableCode) {
        super(
            ErrorCode.TABLE_NOT_FOUND,
            "Table not found: " + tableCode,
            HttpStatus.NOT_FOUND,
            Map.of("tableCode", tableCode)
        );
    }
}
