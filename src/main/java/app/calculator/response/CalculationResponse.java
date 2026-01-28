package app.calculator.response;


public class CalculationResponse extends BaseResponse {

    private final Integer vacationDays;
    private final Integer holidaysInPeriod;
    private final Double CalculatedAverageSalary;

    public CalculationResponse(String status, int code, String message, Integer vacationDays,
                        Integer holidaysInPeriod, Double CalculatedAverageSalary) {
        super(status, code, message);
        this.CalculatedAverageSalary = CalculatedAverageSalary;
        this.vacationDays = vacationDays;
        this.holidaysInPeriod = holidaysInPeriod;
    }

    public Double getCalculatedAverageSalary() {
        return CalculatedAverageSalary;
    }

    public Integer getVacationDays() {
        return vacationDays;
    }

    public Integer getHolidaysInPeriod() {
        return holidaysInPeriod;
    }
}
