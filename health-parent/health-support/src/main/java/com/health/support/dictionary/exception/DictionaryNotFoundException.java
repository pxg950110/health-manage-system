package com.health.support.dictionary.exception;

/**
 * 字典未找到异常
 */
public class DictionaryNotFoundException extends DictionaryException {

    public DictionaryNotFoundException(String code) {
        super("DICTIONARY_NOT_FOUND", "字典不存在: " + code);
    }

    public DictionaryNotFoundException(Long id) {
        super("DICTIONARY_NOT_FOUND", "字典不存在，ID: " + id);
    }
}
