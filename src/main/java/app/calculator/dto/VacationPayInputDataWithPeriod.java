package app.calculator.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


public class VacationPayInputDataWithPeriod {

    @NotNull(message = "AverageMonthlySalary is required")
    @Positive(message = "AverageMonthlySalary must be positive")
    private Double AverageMonthlySalary;

    @NotNull(message = "VacationDays is required")
    @Min(value = 1, message = "VacationDays must be at least 1")
    private Integer VacationDays;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate StartPeriod = null;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate EndPeriod = null;

    @AssertTrue(message = "VacationDays cannot be longer than 28 days and have to match the period (borders are included)")
    public boolean isVacationDurationValid() {
        if (StartPeriod != null && EndPeriod != null) {
            long days = ChronoUnit.DAYS.between(StartPeriod, EndPeriod) + 1;
            return days <= 28 && VacationDays == days;
        }

        return true;
    }

    @AssertTrue(message = "End date must be after start date")
    public boolean isEndDateAfterStartDate() {
        if (StartPeriod != null && EndPeriod != null) {
            return EndPeriod.isAfter(StartPeriod);
        }

        return true;
    }

    public VacationPayInputDataWithPeriod() {
        AverageMonthlySalary = 0.0;
        VacationDays = 0;
    }

    public Double getAverageMonthlySalary() {
        return AverageMonthlySalary;
    }

    public void setAverageMonthlySalary(Double AverageMonthlySalary) {
        this.AverageMonthlySalary = AverageMonthlySalary;
    }

    public Integer getVacationDays() {
        return VacationDays;
    }

    public void setVacationDays(Integer VacationDays) {
        this.VacationDays = VacationDays;
    }

    public LocalDate getStartPeriod() {
        return StartPeriod;
    }

    public void setStartPeriod(LocalDate StartPeriod) {
        this.StartPeriod = StartPeriod;
    }

    public LocalDate getEndPeriod() {
        return EndPeriod;
    }

    public void setEndPeriod(LocalDate EndPeriod) {
        this.EndPeriod = EndPeriod;
    }

}
