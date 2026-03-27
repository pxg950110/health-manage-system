package com.health.support.dictionary.exception;

/**
 * 字典条目未找到异常
 */
public class DictionaryEntryNotFoundException extends DictionaryException {

    public DictionaryEntryNotFoundException(String dictionaryCode, String entryCode) {
        super("ENTRY_NOT_FOUND", "字典条目不存在: " + dictionaryCode + "/" + entryCode);
    }

    public DictionaryEntryNotFoundException(Long id) {
        super("ENTRY_NOT_FOUND", "字典条目不存在，ID: " + id);
    }
}
