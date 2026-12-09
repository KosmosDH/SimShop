package service;

import java.time.LocalDate;
import model.SaleForm;
import model.SimSale;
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
        if (form == null || !isValidFullName(form.fullName())) return "ФИО — минимум два слова, только буквы и дефис";
        if (!isValidPassportSeries(form.passportSeries())) return "Серия паспорта — нужны 4 цифры";
        if (!isValidPassportNumber(form.passportNumber())) return "Номер паспорта — нужны 6 цифр";
        if (!isValidDepartmentCode(form.departmentCode())) return "Код подразделения — формат 000-000";
        String phone = normalizePhone(form.phone());
        if (phone == null) return "Телефон — укажите международный номер с + или российский номер из 10 цифр, с 8 или +7. Допустимы пробелы, дефисы и парные скобки вокруг цифр";
        if (journal.containsPhone(phone)) return "Телефон уже оформлен";
        if (!isValidDate(form.dateText())) return "Дата — укажите существующую дату в формате ДД.ММ.ГГГГ";
        if (plan == null) return "Тариф — выберите из списка";
        SimSale sale = new SimSale(LocalDate.parse(form.dateText(), DATE), form.fullName(),
                form.passportSeries(), form.passportNumber(), form.departmentCode(), phone,
                plan.toString(), plan.price());
        return journal.add(sale) ? null : "Телефон уже оформлен";
    }
}
