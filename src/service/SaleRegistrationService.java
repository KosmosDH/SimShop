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
        if (!isValidPhone(form.phone())) return "Телефон — + и от 2 до 15 цифр, первая от 1 до 9; для +7 нужны ещё 10 цифр. Без пробелов и скобок";
        if (journal.containsPhone(form.phone())) return "Телефон уже оформлен";
        if (!isValidDate(form.dateText())) return "Дата — укажите существующую дату в формате ДД.ММ.ГГГГ";
        if (plan == null) return "Тариф — выберите из списка";
        SimSale sale = new SimSale(LocalDate.parse(form.dateText(), DATE), form.fullName(),
                form.passportSeries(), form.passportNumber(), form.departmentCode(), form.phone(),
                plan.toString(), plan.price());
        return journal.add(sale) ? null : "Телефон уже оформлен";
    }
}
