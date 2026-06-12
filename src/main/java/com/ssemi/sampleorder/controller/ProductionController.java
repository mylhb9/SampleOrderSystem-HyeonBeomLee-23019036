package com.ssemi.sampleorder.controller;

import com.ssemi.sampleorder.service.ProductionService;
import com.ssemi.sampleorder.view.ProductionView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 생산 관련 사용자 요청을 처리하는 컨트롤러.
 * View로부터 입력을 위임받아 ProductionService에 전달하고 결과를 View에 반환한다.
 */
@Component
@RequiredArgsConstructor
public class ProductionController {

    private final ProductionService productionService;
    private final ProductionView productionView;

    /**
     * 생산 라인 현황을 출력하고 완료 처리 여부를 확인한다.
     * 완료 처리를 선택하면 현재 최선두 항목을 생산 완료 처리한다.
     * 예외 발생 시 View의 에러 출력 메서드로 위임한다.
     */
    public void showProductionLine() {
        productionView.showQueue(productionService.getQueue(), productionService.getCurrentItem());
        if (productionView.askCompleteProduction()) {
            try {
                productionService.completeCurrentProduction();
                productionView.showCompleted();
            } catch (Exception e) {
                productionView.showError(e.getMessage());
            }
        }
    }
}
