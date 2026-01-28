package app.calculator.controller;

import app.calculator.response.BaseResponse;
import app.calculator.response.CalculationResponse;
import app.calculator.dto.VacationPayInputDataWithPeriod;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;


@RestController
@RequestMapping("/")
public class CalculatorController {

    private static final String SUCCESS_STATUS = "success";
    private static final int CODE_SUCCESS = 200;

    private static final List<LocalDate> OfficialHolidays = new ArrayList<>();

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @PostConstruct
    public void initializeArray() {
        for (int i = 1; i <= 8; i++) {
            OfficialHolidays.add(LocalDate.of(2026, 1, i));
        }
        OfficialHolidays.add(LocalDate.of(2026, 2, 23));
        OfficialHolidays.add(LocalDate.of(2026, 3, 8));
        OfficialHolidays.add(LocalDate.of(2026, 5, 1));
        OfficialHolidays.add(LocalDate.of(2026, 5, 9));
        OfficialHolidays.add(LocalDate.of(2026, 6, 12));
        OfficialHolidays.add(LocalDate.of(2026, 11, 4));
    }

    public int checkHolidaysOnPeriod(VacationPayInputDataWithPeriod VPID) {
        int unusedDays = 0;
        LocalDate startPeriod = VPID.getStartPeriod();
        LocalDate endPeriod = VPID.getEndPeriod();
        for (LocalDate d : OfficialHolidays) {
            d = d.withYear(endPeriod.getYear());
            if ((d.isAfter(startPeriod) && d.isBefore(endPeriod)) ||
                d.isEqual(startPeriod) || d.isEqual(endPeriod)) {
                unusedDays++;
            }
        }
        return unusedDays;
    }

    @PostMapping("/calculate")
    public BaseResponse calculateWithPeriod(@Valid @RequestBody VacationPayInputDataWithPeriod VPID) {
        double CalculatedVacationPay;
        int vacationDays = VPID.getVacationDays();
        int holidaysInPeriod = 0;

        // Проверяем на наличие праздничных дней в периоде (если указаны точные даты)
        if (VPID.getStartPeriod() != null && VPID.getEndPeriod() != null) {
            holidaysInPeriod = checkHolidaysOnPeriod(VPID);
            vacationDays -= holidaysInPeriod;
        }

        if (vacationDays == 0) {
            return new CalculationResponse(SUCCESS_STATUS, CODE_SUCCESS,
                    "All vacation days fall on holidays", vacationDays, holidaysInPeriod, 0.0);
        }

        // Расчитываем среднедневную зарплату
        Double AverageDailySalary = VPID.getAverageMonthlySalary() / 29.3;

        // Зарплата на весь период отпуска
        CalculatedVacationPay = AverageDailySalary * VPID.getVacationDays();

        return new CalculationResponse(SUCCESS_STATUS, CODE_SUCCESS,
                "Calculated vacation pay", vacationDays, holidaysInPeriod, CalculatedVacationPay);
    }

    // Обработка ошибок диапазона значений для принимаемых аргументов
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return errors;
    }

    // Обработка всех остальных исключений
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public Map<String, String> handleAllUncaughtException(
            Exception ex,
            HttpServletRequest request) {

        System.out.println("Internal server error for " + request.getMethod() + " " + request.getRequestURI() + ": " + ex);

        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Internal server error");
        errorResponse.put("message", ex.getMessage() != null ? ex.getMessage() : "Unknown error occurred");
        errorResponse.put("path", request.getRequestURI());

        return errorResponse;
    }
}
