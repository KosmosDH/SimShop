package test;

import data.InitialSalesTest;
import model.ModelEntitiesTest;
import presenter.SimShopPresenterTest;
import repository.SaleRepositoryTest;
import service.ServicesTest;
import validation.ValidatorsTest;
import view.ShopViewTest;

public final class RunAllTests {
    public static void main(String[] args) throws Exception {
        ValidatorsTest.runAll();
        ModelEntitiesTest.runAll();
        SaleRepositoryTest.runAll();
        InitialSalesTest.runAll();
        ServicesTest.runAll();
        SimShopPresenterTest.runAll();
        ShopViewTest.runAll();
        System.out.println("=== ВСЕ ТЕСТЫ ПРОЙДЕНЫ! Проверок: " + TestAssert.passedCount() + " ===");
    }
}
