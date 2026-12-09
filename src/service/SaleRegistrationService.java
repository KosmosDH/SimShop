package service;

import java.time.LocalDate;
import model.SaleEntry;
import model.SaleForm;
import model.SimSale;
import model.Tariff;
import repository.SaleRepository;
import static validation.Validators.*;
import static model.DateFormats.DATE;

public final class SaleRegistrationService {

    private static final String PHONE_TAKEN = "Телефон уже оформлен";

    private final SaleRepository journal;

    public SaleRegistrationService(SaleRepository journal) {
        this.journal = journal;
    }

    /** @throws IllegalArgumentException с текстом для пользователя, если данные некорректны */
    public SaleEntry register(SaleForm form, Tariff plan) {
        validate(form, plan);
        SimSale sale = new SimSale(LocalDate.parse(form.dateText(), DATE), form.fullName(),
                form.passportSeries(), form.passportNumber(), form.departmentCode(), form.phone(),
                plan, plan.price());
        return journal.add(sale).orElseThrow(() -> new IllegalArgumentException(PHONE_TAKEN));
    }

    private void validate(SaleForm form, Tariff plan) {
        require(form != null && isValidFullName(form.fullName()), "ФИО — минимум два слова, только буквы и дефис");
        require(isValidPassportSeries(form.passportSeries()), "Серия паспорта — нужны 4 цифры");
        require(isValidPassportNumber(form.passportNumber()), "Номер паспорта — нужны 6 цифр");
        require(isValidDepartmentCode(form.departmentCode()), "Код подразделения — формат 000-000");
        require(isValidPhone(form.phone()),
                "Телефон — + и от 2 до 15 цифр, первая от 1 до 9; для +7 нужны ещё 10 цифр. Без пробелов и скобок");
        require(!journal.containsPhone(form.phone()), PHONE_TAKEN);
        require(isValidDate(form.dateText()), "Дата — укажите существующую дату в формате ДД.ММ.ГГГГ");
        require(plan != null, "Тариф — выберите из списка");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
