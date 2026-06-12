package com.ssemi.sampleorder.exception;

/**
 * 이미 등록된 시료 ID로 중복 등록 시도 시 발생하는 예외.
 */
public class DuplicateSampleIdException extends RuntimeException {
    public DuplicateSampleIdException(String sampleId) {
        super("이미 등록된 시료 ID입니다: " + sampleId);
    }
}
