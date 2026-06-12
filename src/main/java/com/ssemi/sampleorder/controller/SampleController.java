package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.service.SampleService;
import com.ssemi.sampleorder.view.SampleView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 시료 관련 사용자 요청을 처리하는 컨트롤러.
 * View로부터 입력을 위임받아 SampleService에 전달하고 결과를 View에 반환한다.
 */
@Component
@RequiredArgsConstructor
public class SampleController {

    private final SampleService sampleService;
    private final SampleView sampleView;

    /**
     * 시료 서브 메뉴를 출력하고 사용자 선택에 따라 분기한다.
     * 1: 등록, 2: 전체 목록, 3: 검색
     */
    public void showMenu() {
        int choice = sampleView.readSubMenuChoice();
        switch (choice) {
            case 1 -> register();
            case 2 -> listAll();
            case 3 -> search();
            default -> sampleView.showError("잘못된 입력입니다. (1~3 중 선택)");
        }
    }

    /**
     * 시료를 등록한다.
     * 예외 발생 시 View의 에러 출력 메서드로 위임한다.
     */
    public void register() {
        try {
            Sample sample = sampleView.inputSample();
            sampleService.register(sample);
            sampleView.showRegisterSuccess(sample);
        } catch (Exception e) {
            sampleView.showError(e.getMessage());
        }
    }

    /** 전체 시료 목록을 조회하여 출력한다 */
    public void listAll() {
        List<Sample> samples = sampleService.findAll();
        sampleView.showSampleList(samples);
    }

    /** 키워드로 시료를 검색하여 결과를 출력한다 */
    public void search() {
        String keyword = sampleView.inputSearchKeyword();
        List<Sample> results = sampleService.search(keyword);
        sampleView.showSearchResult(results);
    }
}
