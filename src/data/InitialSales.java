package data;

import model.SaleForm;
import model.Tariff;
import service.SaleRegistrationService;

public final class InitialSales {
    private InitialSales() {}

    public static void loadInto(SaleRegistrationService registration) {
        String seed = """
            03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим
            03.12.2026; Иван Петров; 4512; 234567; 450-002; +79121234568; Старт
            03.12.2026; Ольга Иванова; 4513; 345678; 450-003; +79031112233; Оптимум
            01.12.2026; Пётр Соколов; 4513; 456789; 450-004; +79031112234; Премиум
            28.11.2026; Мария Лебедева; 4514; 567890; 450-005; +79129998877; Безлим
            27.11.2026; Дмитрий Ким; 4514; 678901; 450-006; +79035556677; Старт
            20.11.2026; Сергей Волков; 4515; 789012; 450-007; +79261112233; Оптимум
            15.10.2026; Елена Морозова; 4515; 890123; 450-008; +79261112234; Безлим
            05.03.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234569; Премиум
            12.12.2025; Иван Петров; 4512; 234567; 450-002; +79121234570; Старт
            02.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112233; Оптимум
            03.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112234; Безлим
            """;
        for (String line : seed.lines().toList()) {
            String[] fields = line.split("; ");
            String error = registration.tryAdd(new SaleForm(fields[1], fields[2], fields[3], fields[4], fields[5], fields[0]), Tariff.fromLabel(fields[6]));
            if (error != null) throw new IllegalStateException(error);
        }
    }
}
