package model;

public record SaleForm(
        String fullName,
        String passportSeries,
        String passportNumber,
        String departmentCode,
        String phone,
        String dateText
) { }
