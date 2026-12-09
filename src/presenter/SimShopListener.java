package presenter;

public interface SimShopListener {
    void onAdd();
    void onFilterChanged();
    void onPeriodChanged();
    void onStatTariffChanged();
}

// TODO разделить на несколько интерфейсов