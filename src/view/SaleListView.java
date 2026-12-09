package view;

import model.*;

import java.util.List;

/** Журнал оформлений с фильтрами и статистикой. */
public interface SaleListView {

    SaleFilter getTariffFilter();
    String getFullNameQuery();
    Period getPeriod();
    Tariff getRevenueTariff();

    void showEntries(List<SaleEntry> entries);
    void showStatistics(SaleStatistics statistics, int totalSales);
}
