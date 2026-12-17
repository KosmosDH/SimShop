package service;

import java.time.LocalDate;
import model.SaleEntry;
import model.SaleForm;
import model.SimSale;
import model.Tariff;
import repository.SaleRepository;
import static validation.Validators.*;

public final class SaleRegistrationService {

    private static final String PHONE_TAKEN = "Телефон уже оформлен";

    private final SaleRepository journal;

    public SaleRegistrationService(SaleRepository journal) {
        this.journal = journal;
    }

    /** @throws IllegalArgumentException с текстом для пользователя, если данные некорректны */
    public SaleEntry register(SaleForm form, Tariff plan) {
        require(form != null && isValidFullName(form.fullName()), "ФИО — минимум два слова, только буквы и дефис");
        require(isValidPassportSeries(form.passportSeries()), "Серия паспорта — нужны 4 цифры");
        require(isValidPassportNumber(form.passportNumber()), "Номер паспорта — нужны 6 цифр");
        require(isValidDepartmentCode(form.departmentCode()), "Код подразделения — формат 000-000");
        LocalDate date = parseDate(form.dateText());
        require(date != null, "Дата — укажите существующую дату в формате ДД.ММ.ГГГГ");
        require(plan != null, "Тариф — выберите из списка");
        SimSale sale = new SimSale(date, form.fullName(), form.passportSeries(), form.passportNumber(),
                form.departmentCode(), form.phone(), plan.toString(), plan.price());
        return journal.add(sale).orElseThrow(() -> new IllegalArgumentException(PHONE_TAKEN));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
