package view;
import java.util.Objects;
import javax.swing.*;
import model.*;

public class Acceptance {
    private final Shop ui = new Shop();
    private int total = 12;
    private int checks;

    void eq(Object expected,Object actual) {
        if (!Objects.equals(expected,actual)) throw new AssertionError(expected+" != "+actual);
        checks++;
    }

    void row(String plan,String query,int n,int revenue,String avg,int... counts) {
        ui.filter.setSelectedItem(plan);
        ui.query.setText(query);
        eq(n,ui.table.getRowCount());
        eq("Показано "+n+" из "+total+"     Выручка: "+revenue+" ₽     Средний чек: "
                +avg+(n==0?"":" ₽"),ui.status.getText());
        for (int i=0;i<4;i++) {
            ui.period.setSelectedIndex(i);
            eq(""+counts[i],ui.count.getText());
        }
    }

    void reject(int i,String bad,String field) {
        var input = ui.fields[i];
        String good = input.getText();
        input.setText(bad);
        ui.submit.doClick(0);
        eq(true,ui.message.getText().contains(field));
        eq(0xbb2337,ui.message.getForeground().getRGB() & 0xffffff);
        eq(total,ui.table.getRowCount());
        input.setText(good);
        eq(" ",ui.message.getText());
    }

    void run() {
        row("Все","",12,9000,"750.00",4,8,6,11);
        eq("Уникальных клиентов: 9",ui.unique.getText());
        eq("Безлим — 4",ui.ranks[0].getText());
        eq("Оптимум — 3",ui.ranks[1].getText());
        eq("Старт — 3",ui.ranks[2].getText());
        for (int i=0;i<7;i++) eq(false,ui.table.isCellEditable(0,i));
        int[] sums = {900,1500,3600,3000};
        for(int i=0;i<4;i++){
            ui.target.setSelectedIndex(i);
            eq(sums[i]+" ₽",ui.amount.getText());
        }
        row("Безлим","",4,3600,"900.00",2,3,2,4);
        row("Все","анна",2,2400,"1200.00",1,1,1,2);
        eq(9,ui.table.getValueAt(1,0));
        eq("Уникальных клиентов: 1",ui.unique.getText());
        eq("Безлим — 1",ui.ranks[0].getText());
        eq("Премиум — 1",ui.ranks[1].getText());
        eq(" ",ui.ranks[2].getText());
        eq("1500 ₽",ui.amount.getText());
        row("Старт","",3,900,"300.00",1,2,1,2);
        row("Безлим","АННА",1,900,"900.00",1,1,1,1);
        row("Все","яяяя",0,0,"—",0,0,0,0);
        eq("0 ₽",ui.amount.getText());
        eq("Уникальных клиентов: 0",ui.unique.getText());
        for(var rank:ui.ranks) eq(" ",rank.getText());
        ui.query.setText("");
        String[] values = {"Егор Орлов","4517","012345","450-010","+79812223344","03.12.2026"};
        for(int i=0;i<6;i++) ui.fields[i].setText(values[i]);
        reject(0,"Анна1","ФИО");
        reject(1,"451","Серия паспорта");
        reject(2,"12345","Номер паспорта");
        reject(3,"450001","Код подразделения");
        reject(4,"89121234567","Телефон");
        reject(4,"+7912123456","Телефон");
        reject(5,"2026-12-03","Дата");
        reject(5,"32.12.2026","Дата");
        ui.plan.setSelectedItem("Оптимум");
        ui.submit.doClick(0);
        total++;
        eq(13,ui.table.getRowCount());
        eq("4517 012345",ui.table.getValueAt(12,6));
        row("Все","",13,9500,"730.77",5,9,7,12);
        reject(4,"+79121234567","Телефон");
        eq(true,Validators.isValidFullName("Анна-Мария Орлова"));
        eq(false,Validators.isValidDate("29.02.2026"));
        eq(true,Validators.isValidDate("29.02.2024"));
        System.out.println("PASS "+checks);
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> new Acceptance().run());
    }
}

// TODO полностью переделать