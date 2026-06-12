package com.ssemi.sampleorder.exception;

/**
 * 존재하지 않는 시료 ID 조회 시 발생하는 예외.
 */
public class SampleNotFoundException extends RuntimeException {
    public SampleNotFoundException(String sampleId) {
        super("등록되지 않은 시료 ID입니다: " + sampleId);
    }
}
