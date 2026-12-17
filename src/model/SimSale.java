package model;
import java.time.LocalDate;

public record SimSale(
        LocalDate date,
        String fullName,
        String passportSeries,
        String passportNumber,
        String departmentCode,
        String phone,
        String tariff,
        int price
) {
    public SimSale {
        phone = PhoneNumbers.normalize(phone);
        if (phone == null) {
            throw new IllegalArgumentException("Телефон — для России начните с 8 или +7, для других стран с + или 00 и кода страны");
        }
    }
}
