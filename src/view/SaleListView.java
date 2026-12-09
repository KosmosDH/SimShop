package view;

import java.util.List;
import model.Period;
import model.SaleEntry;

import model.SaleStatistics;
import model.Tariff;

/** Журнал оформлений с фильтрами и статистикой. */
public interface SaleListView {
    String getTariffFilter();
    String getFullNameQuery();
    Period getPeriod();
    Tariff getRevenueTariff();

    void showEntries(List<SaleEntry> entries);
    void showStatistics(SaleStatistics statistics, int totalSales);
}
