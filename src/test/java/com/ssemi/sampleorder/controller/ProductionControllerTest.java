package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.model.ProductionQueueItem;
import com.ssemi.sampleorder.service.ProductionService;
import com.ssemi.sampleorder.view.ProductionView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;

@DisplayName("ProductionController 단위 테스트")
class ProductionControllerTest {

    @Mock
    private ProductionService productionService;

    @Mock
    private ProductionView productionView;

    @InjectMocks
    private ProductionController productionController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private ProductionQueueItem givenQueueItem() {
        return ProductionQueueItem.builder()
                .orderId("ORD-001")
                .sampleId("S-001")
                .deficitQty(40)
                .actualProdQty(50)
                .estimatedMinutes(50.0)
                .queuedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("showProductionLine: View에 큐 현황 출력 후 완료 처리 선택 안 하면 completeCurrentProduction 미호출")
    void showProductionLine_noComplete_doesNotCallComplete() {
        // given
        given(productionService.getQueue()).willReturn(List.of());
        given(productionService.getCurrentItem()).willReturn(Optional.empty());
        given(productionView.askCompleteProduction()).willReturn(false);

        // when
        productionController.showProductionLine();

        // then
        then(productionService).should(org.mockito.Mockito.never()).completeCurrentProduction();
    }

    @Test
    @DisplayName("showProductionLine: 완료 처리 선택 시 completeCurrentProduction 호출 + 완료 메시지")
    void showProductionLine_complete_callsCompleteAndShowsResult() {
        // given
        given(productionService.getQueue()).willReturn(List.of(givenQueueItem()));
        given(productionService.getCurrentItem()).willReturn(Optional.of(givenQueueItem()));
        given(productionView.askCompleteProduction()).willReturn(true);

        // when
        productionController.showProductionLine();

        // then
        then(productionService).should().completeCurrentProduction();
        then(productionView).should().showCompleted();
    }

    @Test
    @DisplayName("showProductionLine: 완료 처리 중 예외 발생 시 View에 에러 출력")
    void showProductionLine_exceptionOnComplete_showsError() {
        // given
        given(productionService.getQueue()).willReturn(List.of());
        given(productionService.getCurrentItem()).willReturn(Optional.empty());
        given(productionView.askCompleteProduction()).willReturn(true);
        willThrow(new RuntimeException("생산 처리 오류")).given(productionService).completeCurrentProduction();

        // when
        productionController.showProductionLine();

        // then
        then(productionView).should().showError("생산 처리 오류");
    }
}
