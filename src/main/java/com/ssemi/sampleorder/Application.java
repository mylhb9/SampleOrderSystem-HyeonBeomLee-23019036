package com.ssemi.sampleorder;

import com.ssemi.sampleorder.controller.MonitorController;
import com.ssemi.sampleorder.controller.OrderController;
import com.ssemi.sampleorder.controller.ProductionController;
import com.ssemi.sampleorder.controller.ReleaseController;
import com.ssemi.sampleorder.controller.SampleController;
import com.ssemi.sampleorder.repository.OrderRepository;
import com.ssemi.sampleorder.repository.ProductionQueueRepository;
import com.ssemi.sampleorder.repository.SampleRepository;
import com.ssemi.sampleorder.util.AnsiColors;
import com.ssemi.sampleorder.view.MainView;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * S-Semi 반도체 시료 생산주문관리 시스템 진입점.
 * CommandLineRunner를 구현하여 Spring 컨텍스트 초기화 후 CLI 메인 루프를 실행한다.
 */
@SpringBootApplication
@EnableScheduling
@RequiredArgsConstructor
public class Application implements CommandLineRunner {

    private final MainView mainView;
    private final SampleController sampleController;
    private final OrderController orderController;
    private final ProductionController productionController;
    private final MonitorController monitorController;
    private final ReleaseController releaseController;
    private final SampleRepository sampleRepository;
    private final OrderRepository orderRepository;
    private final ProductionQueueRepository queueRepository;

    public static void main(String[] args) {
        try {
            SpringApplication.run(Application.class, args);
        } catch (Exception e) {
            System.err.println(AnsiColors.BOLD_RED + "============================================" + AnsiColors.RESET);
            System.err.println("  [오류] 데이터 디렉터리 초기화에 실패했습니다.");
            System.err.println("  application.properties의 app.data.dir 설정을 확인하세요.");
            System.err.println(AnsiColors.BOLD_RED + "============================================" + AnsiColors.RESET);
            System.exit(1);
        }
    }

    /**
     * Spring 컨텍스트 초기화 완료 후 CLI 메인 루프를 실행한다.
     * 사용자가 0을 입력할 때까지 반복하며 메뉴 선택에 따라 각 컨트롤러로 분기한다.
     *
     * @param args 커맨드라인 인수 (미사용)
     */
    @Override
    public void run(String... args) {
        boolean running = true;
        while (running) {
            mainView.showHeader(
                sampleRepository.countAll(),
                sampleRepository.sumAllStock(),
                orderRepository.countAll(),
                queueRepository.countAll()
            );
            int choice = mainView.readMenuChoice();
            switch (choice) {
                case 1 -> sampleController.showMenu();
                case 2 -> orderController.placeOrder();
                case 3 -> orderController.approveOrRejectMenu();
                case 4 -> monitorController.showMonitor();
                case 5 -> productionController.showProductionLine();
                case 6 -> releaseController.processRelease();
                case 0 -> running = false;
                default -> System.out.println(AnsiColors.warn("잘못된 입력입니다. 다시 선택해주세요."));
            }
        }
        System.out.println("시스템을 종료합니다.");
    }
}
