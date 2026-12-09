package model;
import java.time.LocalDate;

public record SimSale(
        LocalDate date,
        String fullName,
        String passportSeries,
        String passportNumber,
        String departmentCode,
        String phone,
        Tariff tariff,
        int price
) { }
