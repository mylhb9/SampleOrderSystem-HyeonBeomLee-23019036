package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.exception.DuplicateSampleIdException;
import com.ssemi.sampleorder.model.Sample;
import com.ssemi.sampleorder.service.SampleService;
import com.ssemi.sampleorder.view.SampleView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

@DisplayName("SampleController 단위 테스트")
class SampleControllerTest {

    @Mock
    private SampleService sampleService;

    @Mock
    private SampleView sampleView;

    @InjectMocks
    private SampleController sampleController;

    /** 테스트 전체에서 공유하는 시료 픽스처 — 동일 인스턴스로 Mockito 인자 매칭 */
    private Sample sample;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sample = Sample.builder()
                .sampleId("S-001")
                .name("웨이퍼")
                .avgProdTime(0.5)
                .yield(0.9)
                .stock(0)
                .build();
    }

    @Test
    @DisplayName("register: View 입력 → Service 전달 → 성공 메시지 출력")
    void register_success_delegatesToService() {
        // given
        given(sampleView.inputSample()).willReturn(sample);

        // when
        sampleController.register();

        // then
        then(sampleService).should().register(sample);
        then(sampleView).should().showRegisterSuccess(sample);
    }

    @Test
    @DisplayName("register: Service 예외 발생 시 View에 에러 출력")
    void register_serviceThrows_showsError() {
        // given
        given(sampleView.inputSample()).willReturn(sample);
        willThrow(new DuplicateSampleIdException("S-001")).given(sampleService).register(any(Sample.class));

        // when
        sampleController.register();

        // then
        then(sampleView).should().showError(anyString());
    }

    @Test
    @DisplayName("listAll: 전체 시료 목록 조회 후 View에 전달")
    void listAll_callsShowList() {
        // given
        given(sampleService.findAll()).willReturn(List.of(sample));

        // when
        sampleController.listAll();

        // then
        then(sampleView).should().showSampleList(anyList());
    }
}
