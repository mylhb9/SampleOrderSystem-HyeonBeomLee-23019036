package com.ssemi.sampleorder.view;

import org.junit.jupiter.api.*;

import java.io.*;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MainView 단위 테스트")
class MainViewTest {

    private MainView mainView;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    @AfterEach
    void restore() { System.setOut(System.out); }

    @Test
    @DisplayName("숫자가 아닌 입력 시 readMenuChoice는 -1을 반환한다")
    void readMenuChoice_nonNumeric_returnsMinusOne() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("abc\n".getBytes()));
        mainView = new MainView(scanner);
        assertThat(mainView.readMenuChoice()).isEqualTo(-1);
    }

    @Test
    @DisplayName("유효한 숫자 입력 시 readMenuChoice는 해당 값을 반환한다")
    void readMenuChoice_validNumber_returnsNumber() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("3\n".getBytes()));
        mainView = new MainView(scanner);
        assertThat(mainView.readMenuChoice()).isEqualTo(3);
    }

    @Test
    @DisplayName("showHeader는 예외 없이 화면을 출력한다")
    void showHeader_printsWithoutException() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("".getBytes()));
        mainView = new MainView(scanner);
        System.setOut(new PrintStream(outContent));
        mainView.showHeader(12, 4200, 35, 3);
        assertThat(outContent.toString()).contains("S-SEMI");
    }
}
