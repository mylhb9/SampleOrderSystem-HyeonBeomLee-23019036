package com.ssemi.sampleorder.view;

import com.ssemi.sampleorder.model.Sample;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

/**
 * 시료 관련 콘솔 입출력 뷰 스텁.
 * 실제 구현 전까지 기본값을 반환한다.
 */
@Component
@RequiredArgsConstructor
public class SampleView {

    private final Scanner scanner;

    /** 시료 등록 정보를 입력받는다 */
    public Sample inputSample() {
        return null;
    }

    /** 검색 키워드를 입력받는다 */
    public String inputSearchKeyword() {
        return "";
    }

    /** 서브 메뉴 선택값을 입력받는다 */
    public int readSubMenuChoice() {
        return -1;
    }

    /** 시료 목록을 출력한다 */
    public void showSampleList(List<Sample> samples) {
    }

    /** 등록 성공 메시지를 출력한다 */
    public void showRegisterSuccess(Sample sample) {
    }

    /** 검색 결과를 출력한다 */
    public void showSearchResult(List<Sample> results) {
    }

    /** 에러 메시지를 출력한다 */
    public void showError(String message) {
    }
}
