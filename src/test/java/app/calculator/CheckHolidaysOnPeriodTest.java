package app.calculator;

import app.calculator.controller.CalculatorController;
import app.calculator.dto.VacationPayInputDataWithPeriod;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class CheckHolidaysOnPeriodTest {

    @Autowired
    private CalculatorController calculatorController;

    @Test
    void contextLoads() {
        assertNotNull(calculatorController);
    }

    // Тесты для метода checkHolidaysOnPeriod

    @Test
    void WithHolidaysInMiddleOfPeriod() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        input.setEndPeriod(LocalDate.of(2026, 1, 10));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(8, holidays); // 1-8 января - праздничные дни
    }

    @Test
    void WithoutHolidays() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 1, 20));
        input.setEndPeriod(LocalDate.of(2026, 1, 25));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(0, holidays);
    }

    @Test
    void WithHolidayOnStartDate() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        input.setEndPeriod(LocalDate.of(2026, 1, 3));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(3, holidays); // 1 января - праздник
    }

    @Test
    void WithHolidayOnEndDate() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 12, 31));
        input.setEndPeriod(LocalDate.of(2027, 1, 1));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(1, holidays); // 1 января - праздник
    }

    @Test
    void WithMultipleHolidaysScattered() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        input.setEndPeriod(LocalDate.of(2026, 5, 15));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        // 1-8 января, 23 февраля, 8 марта, 1 мая, 9 мая
        assertEquals(8 + 1 + 1 + 1 + 1, holidays);
    }

    @Test
    void WithFebruary23Holiday() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 2, 23));
        input.setEndPeriod(LocalDate.of(2026, 2, 23));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(1, holidays); // 23 февраля - праздник
    }

    @Test
    void WithMarch8Holiday() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 3, 8));
        input.setEndPeriod(LocalDate.of(2026, 3, 8));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(1, holidays); // 8 марта - праздник
    }

    @Test
    void WithMay1Holiday() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 5, 1));
        input.setEndPeriod(LocalDate.of(2026, 5, 1));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(1, holidays); // 1 мая - праздник
    }

    @Test
    void WithMay9Holiday() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 5, 9));
        input.setEndPeriod(LocalDate.of(2026, 5, 9));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(1, holidays); // 9 мая - праздник
    }

    @Test
    void WithJune12Holiday() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 6, 12));
        input.setEndPeriod(LocalDate.of(2026, 6, 12));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(1, holidays); // 12 июня - праздник
    }

    @Test
    void WithNovember4Holiday() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2026, 11, 4));
        input.setEndPeriod(LocalDate.of(2026, 11, 4));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(1, holidays); // 4 ноября - праздник
    }

    @Test
    void WithPeriodSpanningMultipleYears() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(LocalDate.of(2025, 12, 30));
        input.setEndPeriod(LocalDate.of(2026, 1, 5));

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        // Только 1-5 января 2026 года (5 дней)
        assertEquals(5, holidays);
    }
}
