package service;

import java.time.LocalDate;
import model.SaleForm;
import model.SimSale;
import model.SaleEntry;
import model.Tariff;
import repository.SaleRepository;
import static validation.Validators.*;
import static model.DateFormats.DATE;

public final class SaleRegistrationService {
    private final SaleRepository journal;

    public SaleRegistrationService(SaleRepository journal) {
        this.journal = journal;
    }

    public String tryAdd(SaleForm form, Tariff plan) {
        try {
            register(form, plan);
            return null;
        } catch (IllegalArgumentException invalid) {
            return invalid.getMessage();
        }
    }

    public SaleEntry register(SaleForm form, Tariff plan) {
        if (form == null || !isValidFullName(form.fullName())) {
            throw new IllegalArgumentException("ФИО — минимум два слова, только буквы и дефис");
        }
        if (!isValidPassportSeries(form.passportSeries())) {
            throw new IllegalArgumentException("Серия паспорта — нужны 4 цифры");
        }
        if (!isValidPassportNumber(form.passportNumber())) {
            throw new IllegalArgumentException("Номер паспорта — нужны 6 цифр");
        }
        if (!isValidDepartmentCode(form.departmentCode())) {
            throw new IllegalArgumentException("Код подразделения — формат 000-000");
        }
        String phone = normalizePhone(form.phone());
        if (phone == null) {
            throw new IllegalArgumentException("Телефон — укажите международный номер из 7–15 цифр с + или 00 или российский номер из 10 цифр, с 8 или +7. Допустимы пробелы, дефисы и парные скобки вокруг цифр");
        }
        if (journal.containsPhone(phone)) {
            throw new IllegalArgumentException("Телефон уже оформлен");
        }
        if (!isValidDate(form.dateText())) {
            throw new IllegalArgumentException("Дата — укажите существующую дату в формате ДД.ММ.ГГГГ");
        }
        if (plan == null) {
            throw new IllegalArgumentException("Тариф — выберите из списка");
        }
        SimSale sale = new SimSale(LocalDate.parse(form.dateText(), DATE), form.fullName(),
                form.passportSeries(), form.passportNumber(), form.departmentCode(), phone,
                plan.toString(), plan.price());
        return journal.add(sale).orElseThrow(() -> new IllegalArgumentException("Телефон уже оформлен"));
    }
}
