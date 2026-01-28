package app.calculator;

import app.calculator.controller.CalculatorController;
import app.calculator.dto.VacationPayInputDataWithPeriod;
import app.calculator.response.CalculationResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CalculatorControllerTest {

    @Autowired
    private CalculatorController calculatorController;

    @Test
    void contextLoads() {
        assertNotNull(calculatorController);
    }

    // Тесты для метода calculateWithPeriod

    @Test
    void testWithoutDates() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(14);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(14, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3 * 14, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testWithDatesAndHolidays() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(10);
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        input.setEndPeriod(LocalDate.of(2026, 1, 10));

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(2, response.getVacationDays()); // 10 - 8 праздников
        assertEquals(8, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3 * 10, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testAllDaysAreHolidays() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(5);
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        input.setEndPeriod(LocalDate.of(2026, 1, 5));

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals("All vacation days fall on holidays", response.getMessage());
        assertEquals(0, response.getVacationDays());
        assertEquals(5, response.getHolidaysInPeriod());
        assertEquals(0.0, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testWithDatesButNoHolidays() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(14);
        input.setStartPeriod(LocalDate.of(2026, 1, 20));
        input.setEndPeriod(LocalDate.of(2026, 2, 2));

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(14, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3 * 14, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testZeroSalary() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(0.0);
        input.setVacationDays(14);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(14, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(0.0, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testMinimalSalary() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(0.01);
        input.setVacationDays(1);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(1, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(0.01 / 29.3, response.getCalculatedAverageSalary(), 0.0001);
    }

    @Test
    void testMaximumVacationDaysWithoutHolidays() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(28);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(28, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3 * 28, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testMaximumVacationDaysWithHolidays() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(28);
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        input.setEndPeriod(LocalDate.of(2026, 1, 28));

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(20, response.getVacationDays()); // 28 - 8 праздников
        assertEquals(8, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3 * 28, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testSingleDayVacation() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(1);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(1, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testSingleDayVacationOnHoliday() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(1);
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        input.setEndPeriod(LocalDate.of(2026, 1, 1));

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals("All vacation days fall on holidays", response.getMessage());
        assertEquals(0, response.getVacationDays());
        assertEquals(1, response.getHolidaysInPeriod());
        assertEquals(0.0, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testOnlyStartDateProvided() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(14);
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        // EndPeriod не установлен

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(14, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3 * 14, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testOnlyEndDateProvided() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(14);
        input.setEndPeriod(LocalDate.of(2026, 1, 10));
        // StartPeriod не установлен

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(14, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3 * 14, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testNextYearHolidays() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(10);
        input.setStartPeriod(LocalDate.of(2027, 1, 1));
        input.setEndPeriod(LocalDate.of(2027, 1, 10));

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(2, response.getVacationDays()); // 10 - 8 праздников
        assertEquals(8, response.getHolidaysInPeriod());
        assertEquals(30000.0 / 29.3 * 10, response.getCalculatedAverageSalary(), 0.01);
    }

    @Test
    void testHighSalary() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(1000000.0);
        input.setVacationDays(28);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
        assertEquals(28, response.getVacationDays());
        assertEquals(0, response.getHolidaysInPeriod());
        assertEquals(1000000.0 / 29.3 * 28, response.getCalculatedAverageSalary(), 0.01);
    }

    // Параметризованные тесты (случайные значения из допустимых)

    @ParameterizedTest
    @CsvSource({
            "30000, 14, 14334.47",
            "50000, 7, 11945.39",
            "100000, 28, 95563.14",
            "0, 14, 0",
            "1, 1, 0.03413"
    })
    void testParameterized(double salary, int days, double expected) {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(salary);
        input.setVacationDays(days);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response);
        assertEquals(expected, response.getCalculatedAverageSalary(), 0.01);
    }

    @ParameterizedTest
    @MethodSource("provideHolidayTestCases")
    void testRandomParameterizedCalculationEndpoint(LocalDate start, LocalDate end, int expectedHolidays) {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setStartPeriod(start);
        input.setEndPeriod(end);

        int holidays = calculatorController.checkHolidaysOnPeriod(input);
        assertEquals(expectedHolidays, holidays);
    }

    private static Stream<Arguments> provideHolidayTestCases() {
        return Stream.of(
                Arguments.of(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8), 8),
                Arguments.of(LocalDate.of(2026, 1, 20), LocalDate.of(2026, 1, 25), 0),
                Arguments.of(LocalDate.of(2026, 2, 23), LocalDate.of(2026, 2, 23), 1),
                Arguments.of(LocalDate.of(2026, 3, 8), LocalDate.of(2026, 3, 8), 1),
                Arguments.of(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 9), 2), // 1 мая и 9 мая
                Arguments.of(LocalDate.of(2026, 6, 12), LocalDate.of(2026, 6, 12), 1),
                Arguments.of(LocalDate.of(2026, 11, 4), LocalDate.of(2026, 11, 4), 1)
        );
    }

    // Тесты для структуры ответа

    @Test
    void testResponseStructure() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(14);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);

        assertNotNull(response.getStatus());
        assertNotNull(response.getMessage());
        assertNotNull(response.getVacationDays());
        assertNotNull(response.getHolidaysInPeriod());
        assertNotNull(response.getCalculatedAverageSalary());

        assertEquals("success", response.getStatus());
        assertEquals(200, response.getCode());
    }

    @Test
    void testResponseMessage_ForNormalCase() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(14);

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);
        assertEquals("Calculated vacation pay", response.getMessage());
    }

    @Test
    void testResponseMessage_ForAllHolidaysCase() {
        VacationPayInputDataWithPeriod input = new VacationPayInputDataWithPeriod();
        input.setAverageMonthlySalary(30000.0);
        input.setVacationDays(5);
        input.setStartPeriod(LocalDate.of(2026, 1, 1));
        input.setEndPeriod(LocalDate.of(2026, 1, 5));

        CalculationResponse response = (CalculationResponse) calculatorController.calculateWithPeriod(input);
        assertEquals("All vacation days fall on holidays", response.getMessage());
    }
}