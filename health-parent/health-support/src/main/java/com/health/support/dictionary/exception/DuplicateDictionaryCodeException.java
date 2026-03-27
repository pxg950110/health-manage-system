package com.health.support.dictionary.exception;

/**
 * 字典代码重复异常
 */
public class DuplicateDictionaryCodeException extends DictionaryException {

    public DuplicateDictionaryCodeException(String code) {
        super("DUPLICATE_DICTIONARY_CODE", "字典代码已存在: " + code);
    }
}
