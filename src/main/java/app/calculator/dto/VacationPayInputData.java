package app.calculator.dto;

import jakarta.validation.constraints.*;


public class VacationPayInputData {

    @NotNull(message = "AverageMonthlySalary is mandatory")
    @Positive(message = "AverageMonthlySalary must be positive")
    private Double AverageMonthlySalary;

    @NotNull(message = "VacationDays is required")
    @Min(value = 1, message = "VacationDays must be at least 1")
    private Integer VacationDays;

    public VacationPayInputData() {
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

}
