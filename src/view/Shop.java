package view;
import model.DateFormats;

import java.awt.*;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableCellRenderer;
import static javax.swing.BorderFactory.*;
import model.*;
import presenter.*;

public final class Shop extends JPanel implements SaleFormView, SaleListView {
    private static final Color BLUE = new Color(0x2465ac), PALE = new Color(0xe6edf7),
            LINE = new Color(0xcbd5e2), INK = new Color(0x182e48);
    private static final Font BODY = new Font("Dialog",Font.PLAIN,14);
    private final JTextField fullName = new JTextField(), passportSeries = new JTextField(),
            passportNumber = new JTextField(), departmentCode = new JTextField(),
            phone = new JTextField(), date = new JTextField();
    final List<JTextField> formFields =
            List.of(fullName, passportSeries, passportNumber, departmentCode, phone, date);
    final JTextField query = new JTextField();
    final JComboBox<Tariff> plan = new JComboBox<>(Tariff.values());
    final JComboBox<Tariff> target = new JComboBox<>(Tariff.values());
    final JComboBox<String> filter = new JComboBox<>(SimShopModel.TARIFFS.toArray(String[]::new));
    final JComboBox<Period> period = new JComboBox<>(Period.values());
    final JButton submit = new JButton("Оформить");
    final JLabel message = label(" "), status = label(""), shown = label(""), unique = label("");
    final JLabel count = label(""), amount = label("");
    final JLabel[] ranks = {label(""),label(""),label("")};
    private final Journal journal = new Journal();
    final JTable table = new JTable(journal);
    private SaleFormPresenter formPresenter;
    private SaleListPresenter listPresenter;

    public Shop() {
        super(new BorderLayout(0,8));
        setBackground(new Color(0xf2f5fa));
        setBorder(createEmptyBorder(10,12,10,12));
        filter.insertItemAt("Все", 0);
        filter.setSelectedIndex(0);
        target.setSelectedItem(Tariff.UNLIMITED);
        plan.setSelectedItem(Tariff.OPTIMUM);
        add(formAndFilters(),BorderLayout.NORTH);
        add(log());
        add(statistics(),BorderLayout.SOUTH);
    }

    public void connect(SaleFormPresenter formPresenter, SaleListPresenter listPresenter) {
        if (this.formPresenter != null) throw new IllegalStateException("Представление уже подключено");
        this.formPresenter = java.util.Objects.requireNonNull(formPresenter);
        this.listPresenter = java.util.Objects.requireNonNull(listPresenter);
        bind();
        listPresenter.start();
    }

    private static JLabel label(String text) {
        var result = new JLabel(text);
        result.setFont(BODY);
        result.setForeground(INK);
        return result;
    }

    private static JPanel panel(LayoutManager layout) {
        var p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JPanel card(String title) {
        var p = new JPanel(new BorderLayout(10,6));
        p.setBackground(Color.WHITE);
        p.setBorder(createCompoundBorder(createLineBorder(LINE),createEmptyBorder(8,12,8,12)));
        if (!title.isEmpty()) {
            var heading = label(title);
            heading.setFont(BODY.deriveFont(Font.BOLD,16f));
            p.add(heading,BorderLayout.NORTH);
        }
        return p;
    }

    private static JPanel input(String caption,JComponent control) {
        var p = panel(new BorderLayout(0,3));
        var name = label(caption);
        name.setLabelFor(control);
        name.setForeground(new Color(0x52657b));
        control.setFont(BODY);
        control.setPreferredSize(new Dimension(160,28));
        if (control instanceof JTextField) {
            control.setBorder(createCompoundBorder(createLineBorder(LINE),createEmptyBorder(0,7,0,7)));
        }
        p.add(name,BorderLayout.NORTH);
        p.add(control);
        return p;
    }

    private JPanel formAndFilters() {
        var upper = panel(new BorderLayout(0,8));
        var form = card("Новое оформление");
        var grid = panel(new GridLayout(2,4,14,5));
        grid.add(input("ФИО клиента",fullName));
        grid.add(input("Серия паспорта",passportSeries));
        grid.add(input("Номер паспорта",passportNumber));
        grid.add(input("Код подразделения",departmentCode));
        grid.add(input("Номер телефона",phone));
        grid.add(input("Дата оформления",date));
        date.setText(SimShopModel.TODAY.format(DateFormats.DATE));
        grid.add(input("Тариф",plan));
        grid.add(input(" ",submit));
        submit.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        submit.setBackground(BLUE);
        submit.setForeground(Color.WHITE);
        submit.setFont(BODY.deriveFont(Font.BOLD));
        submit.setBorder(createEmptyBorder());
        form.add(grid);
        form.add(message,BorderLayout.SOUTH);
        upper.add(form,BorderLayout.NORTH);

        var filters = card("");
        var row = panel(new GridLayout(1,3,14,0));
        row.add(input("Тариф",filter));
        row.add(input("ФИО содержит",query));
        shown.setHorizontalAlignment(SwingConstants.CENTER);
        shown.setFont(BODY.deriveFont(Font.BOLD));
        row.add(shown);
        filters.add(row);
        upper.add(filters);
        return upper;
    }

    private JPanel log() {
        var card = card("Журнал оформлений (только чтение)");
        table.setFont(BODY);
        table.setForeground(INK);
        table.setRowHeight(27);
        table.setShowVerticalLines(false);
        table.setGridColor(PALE);
        table.getTableHeader().setReorderingAllowed(false);
        var header = new DefaultTableCellRenderer();
        header.setBackground(PALE);
        header.setForeground(INK);
        table.getTableHeader().setDefaultRenderer(header);
        table.getTableHeader().setPreferredSize(new Dimension(0,28));
        journal.applyColumnWidths(table.getColumnModel());
        var scroll = new JScrollPane(table);
        scroll.setBorder(createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll);
        return card;
    }

    private JPanel metric(String title,JComboBox<?> choice,JLabel value) {
        var card = card(title);
        choice.setFont(BODY);
        card.add(choice);
        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setFont(BODY.deriveFont(Font.BOLD,29f));
        value.setForeground(BLUE);
        card.add(value,BorderLayout.SOUTH);
        return card;
    }

    private JPanel statistics() {
        var lower = panel(new BorderLayout(0,8));
        var cards = panel(new GridLayout(1,3,10,0));
        cards.add(metric("Оформлено за период",period,count));
        cards.add(metric("Выручка по тарифу",target,amount));
        var ranking = card("Топ-3 тарифа");
        var lines = panel(new GridLayout(3,1,0,4));
        for (var rank : ranks) lines.add(rank);
        ranking.add(lines);
        cards.add(ranking);
        lower.add(cards);
        var footer = card("");
        footer.setBackground(PALE);
        status.setFont(BODY.deriveFont(Font.BOLD));
        footer.add(status);
        footer.add(unique,BorderLayout.EAST);
        lower.add(footer,BorderLayout.SOUTH);
        return lower;
    }

    private static void watch(JTextField field,Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { action.run(); }
            public void removeUpdate(DocumentEvent e) { action.run(); }
            public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    private void bind() {
        submit.addActionListener(e -> formPresenter.addClicked());
        filter.addActionListener(e -> listPresenter.refresh());
        period.addActionListener(e -> listPresenter.refresh());
        target.addActionListener(e -> listPresenter.refresh());
        watch(query,listPresenter::refresh);
        for (var field : formFields) watch(field,this::clearError);
        plan.addActionListener(e -> clearError());
    }

    @Override
    public SaleForm getSaleForm() {
        return new SaleForm(fullName.getText(),passportSeries.getText(),passportNumber.getText(),
                departmentCode.getText(),phone.getText(),date.getText());
    }

    @Override public Tariff getTariff() { return (Tariff)plan.getSelectedItem(); }
    @Override public String getTariffFilter() { return (String)filter.getSelectedItem(); }
    @Override public String getFullNameQuery() { return query.getText(); }
    @Override public Period getPeriod() { return (Period)period.getSelectedItem(); }
    @Override public Tariff getRevenueTariff() { return (Tariff)target.getSelectedItem(); }

    @Override public void showEntries(List<SaleEntry> entries) { journal.update(entries); }

    @Override
    public void showStatistics(SaleStatistics statistics,int totalSales) {
        shown.setText("Показано "+statistics.shown()+" из "+totalSales);
        status.setText(shown.getText()+"     Выручка: "+statistics.revenue()+" ₽     Средний чек: "
                +formatAverage(statistics));
        count.setText(String.valueOf(statistics.periodCount()));
        amount.setText(statistics.tariffRevenue()+" ₽");
        unique.setText("Уникальных клиентов: "+statistics.uniqueClients());
        showTopTariffs(statistics.topTariffs());
    }

    private static String formatAverage(SaleStatistics statistics) {
        return statistics.averagePrice().isPresent()
                ? String.format(Locale.ROOT,"%.2f ₽",statistics.averagePrice().getAsDouble())
                : "—";
    }

    private void showTopTariffs(List<SaleStatistics.TariffCount> top) {
        for (int i=0;i<ranks.length;i++) {
            ranks[i].setText(i<top.size() ? top.get(i).tariff()+" — "+top.get(i).count() : " ");
        }
    }

    @Override public void clearError() { message.setText(" "); }

    @Override
    public void showError(String text) {
        message.setForeground(new Color(0xbb2337));
        message.setText(text);
    }

    @Override
    public void showAdded(SaleEntry entry) {
        message.setForeground(new Color(0x147253));
        message.setText("Добавлена запись № "+entry.number());
        journal.rowOf(entry.number()).ifPresent(row ->
                table.scrollRectToVisible(table.getCellRect(row,0,true)));
    }

    public static void openWindow(Shop shop) {
        var frame = new JFrame("Салон связи — оформление SIM-карт");
        frame.setContentPane(shop);
        frame.getRootPane().setDefaultButton(shop.submit);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        var screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setMinimumSize(new Dimension(920,610));
        frame.setSize(Math.min(1260,screen.width),Math.min(860,screen.height));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
