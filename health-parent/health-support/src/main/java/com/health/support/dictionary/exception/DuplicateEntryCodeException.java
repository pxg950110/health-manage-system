package com.health.support.dictionary.exception;

/**
 * 字典条目代码重复异常
 */
public class DuplicateEntryCodeException extends DictionaryException {

    public DuplicateEntryCodeException(String dictionaryCode, String entryCode) {
        super("DUPLICATE_ENTRY_CODE", "字典条目代码已存在: " + dictionaryCode + "/" + entryCode);
    }
}
