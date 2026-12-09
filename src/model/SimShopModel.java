package model;

import java.time.*;
import java.util.*;
import static model.Validators.*;

public class SimShopModel {
    public static final LocalDate TODAY = LocalDate.of(2026, 12, 3);
    private static final Map<String,Integer> PRICES = Map.of(
        "Старт",300, "Оптимум",500, "Безлим",900, "Премиум",1500);
    public static final List<String> TARIFFS = PRICES.keySet().stream()
            .sorted(Comparator.comparingInt(PRICES::get)).toList();
    private final Map<String,SimSale> journal = new LinkedHashMap<>();
    private final Map<String,Integer> ids = new HashMap<>();

    public SimShopModel() {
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
            String[] f = line.split("; ");
            String error = tryAdd(f[1], f[2], f[3], f[4], f[5], f[0], f[6]);
            if (error != null) throw new IllegalStateException(error);
        }
    }

    public int size() { return journal.size(); }
    public int id(SimSale sale) { return ids.get(sale.phone()); }

    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        if (!isValidFullName(fullName)) return "ФИО — минимум два слова, только буквы и дефис";
        if (!isValidPassportSeries(series)) return "Серия паспорта — нужны 4 цифры";
        if (!isValidPassportNumber(number)) return "Номер паспорта — нужны 6 цифр";
        if (!isValidDepartmentCode(code)) return "Код подразделения — формат 000-000";
        if (!isValidPhone(phone)) return "Телефон — +7 и 10 цифр без пробелов";
        if (journal.containsKey(phone)) return "Телефон уже оформлен";
        if (!isValidDate(dateText)) return "Дата — укажите существующую дату в формате ДД.ММ.ГГГГ";
        if (tariff == null || !PRICES.containsKey(tariff)) return "Тариф — выберите из списка";
        journal.put(phone, new SimSale(LocalDate.parse(dateText, DATE), fullName,
                series, number, code, phone, tariff, PRICES.get(tariff)));
        ids.put(phone, size());
        return null;
    }

    public List<SimSale> filtered(String tariff, String nameQuery) {
        String query = Objects.toString(nameQuery,"").toLowerCase(Locale.ROOT);
        return journal.values().stream()
                .filter(s -> "Все".equals(tariff) || s.tariff().equals(tariff))
                .filter(s -> s.fullName().toLowerCase(Locale.ROOT).contains(query)).toList();
    }

    public int countPeriod(List<SimSale> list, String period) {
        return (int) list.stream().map(SimSale::date).filter(d -> switch(period) {
            case "День" -> d.equals(TODAY);
            case "Неделя" -> !d.isBefore(TODAY.minusDays(6)) && !d.isAfter(TODAY);
            case "Месяц" -> YearMonth.from(d).equals(YearMonth.from(TODAY));
            case "Год" -> d.getYear() == TODAY.getYear();
            default -> false;
        }).count();
    }

    public int revenue(List<SimSale> list) {
        return list.stream().mapToInt(SimSale::price).sum();
    }

    public String average(List<SimSale> list) {
        return list.isEmpty() ? "—" : String.format(Locale.ROOT,"%.2f",(double) revenue(list)/list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        return list.stream().filter(s -> s.tariff().equals(tariff)).mapToInt(SimSale::price).sum();
    }

    public List<String> top3(List<SimSale> list) {
        Map<String,Integer> counts = new HashMap<>();
        for (SimSale s : list) counts.merge(s.tariff(),1,Integer::sum);
        return counts.keySet().stream()
                .sorted(Comparator.<String>comparingInt(counts::get).reversed()
                        .thenComparing(Comparator.naturalOrder()))
                .limit(3).map(t -> t + " — " + counts.get(t)).toList();
    }

    public int uniqueClients(List<SimSale> list) {
        return (int) list.stream().map(s -> s.passportSeries()+" "+s.passportNumber()).distinct().count();
    }
}
