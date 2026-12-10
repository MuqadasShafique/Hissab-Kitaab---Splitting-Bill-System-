package SplittingBills;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public class HissabKitaabApp extends JFrame implements ActionListener {

    private final JTextField billNameField = new JTextField("Group Bill", 12);
    private final JTextField totalField = new JTextField(12);
    private final JRadioButton lunchRadio = new JRadioButton("Lunch", true);
    private final JRadioButton dinnerRadio = new JRadioButton("Dinner (+10% service charge)");
    private final JCheckBox discountCheck = new JCheckBox("Apply discount (%)");
    private final JTextField discountField = new JTextField("0", 6);

    private final JTextField friendNameField = new JTextField(12);
    private final JTextField paidField = new JTextField(12);
    private final JTextArea friendsArea = new JTextArea(6, 24);
    private Ledger<Settlement> lastLedger = null;
    

    private final JButton addButton = new JButton("Add Friend");
    private final JButton removeButton = new JButton("Remove Last");
    private final JButton clearButton = new JButton("Clear All");
    private final JButton splitButton = new JButton("Split Bill");
    private final JButton remindButton = new JButton("Set Reminder");
    private final JButton chartButton = new JButton("Switch Pie / Bar");
    private final ChartPanel chartPanel = new ChartPanel();
    private final JTextField tipField = new JTextField("0", 6);
    private final JTextArea itemsArea = new JTextArea(3, 24);
    private final JButton addItemButton = new JButton("Add Item");
    private final JButton removeItemButton = new JButton("Remove Last Item");
    private final ArrayList<Item> items = new ArrayList<>();

    private final JTextPane resultArea = new JTextPane();
    private final JLabel statusLabel = new JLabel(" Ready");

    private final JMenuItem saveItem = new JMenuItem("Save Data...");
    private final JMenuItem loadItem = new JMenuItem("Load Data...");
    private final JMenuItem exitItem = new JMenuItem("Exit");
    private final JMenuItem aboutItem = new JMenuItem("About");

    private final ArrayList<Friends> friends = new ArrayList<>();
    private final JTabbedPane tabs = new JTabbedPane();

    public HissabKitaabApp(){
        super("HissabKitaab - Bill Splitting System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        buildMenu();
        buildLayout();
        Theme.apply(getContentPane(), Theme.BACKGROUND);
        registerListeners();
        pack();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(getWidth(), screen.width - 40), Math.min(getHeight(), screen.height - 80));
        setLocationRelativeTo(null);
    }

    private void buildMenu(){
        JMenuBar bar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        JMenu helpMenu = new JMenu("Help");
        helpMenu.add(aboutItem);
        bar.add(fileMenu);
        bar.add(helpMenu);
        setJMenuBar(bar);
    }

    private void buildLayout(){
        JLabel title = new JLabel("HissabKitaab - Split a bill fairly", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Theme.PRIMARY_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        add(title, BorderLayout.NORTH);

        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(lunchRadio);
        typeGroup.add(dinnerRadio);
        JPanel typePanel = new JPanel(new GridLayout(2, 1));
        typePanel.add(lunchRadio);
        typePanel.add(dinnerRadio);

        discountField.setEnabled(false);

        JPanel billPanel = new JPanel(new GridLayout(5, 2, 6, 6));
        billPanel.setBorder(new TitledBorder("1. Bill details"));
        billPanel.add(new JLabel("Bill name:"));
        billPanel.add(billNameField);
        billPanel.add(new JLabel("Total amount (PKR):"));
        billPanel.add(totalField);
        billPanel.add(new JLabel("Bill type:"));
        billPanel.add(typePanel);
        billPanel.add(discountCheck);
        billPanel.add(discountField);
        billPanel.add(new JLabel("Tip (%):"));
        billPanel.add(tipField);

        JPanel friendInput = new JPanel(new GridLayout(2, 2, 6, 6));
        friendInput.add(new JLabel("Friend name:"));
        friendInput.add(friendNameField);
        friendInput.add(new JLabel("Amount paid (0 if none):"));
        friendInput.add(paidField);

        friendsArea.setEditable(false);
        friendsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel friendButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        friendButtons.add(addButton);
        friendButtons.add(removeButton);
        friendButtons.add(clearButton);

        JPanel friendPanel = new JPanel(new BorderLayout(4, 4));
        friendPanel.setBorder(new TitledBorder("2. Friends and what they paid"));
        friendPanel.add(friendInput, BorderLayout.NORTH);
        friendPanel.add(new JScrollPane(friendsArea), BorderLayout.CENTER);
        friendPanel.add(friendButtons, BorderLayout.SOUTH);

        splitButton.setFont(new Font("SansSerif", Font.BOLD, 15));

        JPanel left = new JPanel(new BorderLayout(8, 8));
        itemsArea.setEditable(false);
        itemsArea.setLineWrap(true);
        itemsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel itemButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        itemButtons.add(addItemButton);
        itemButtons.add(removeItemButton);
        JPanel itemPanel = new JPanel(new BorderLayout(4, 4));
        itemPanel.setBorder(new TitledBorder("Items (optional - shared dishes)"));
        itemPanel.add(new JScrollPane(itemsArea), BorderLayout.CENTER);
        itemPanel.add(itemButtons, BorderLayout.SOUTH);
        left.add(billPanel, BorderLayout.NORTH);
        left.add(friendPanel, BorderLayout.CENTER);
        JPanel bottomButtons = new JPanel(new GridLayout(1, 2, 6, 6));
        bottomButtons.add(splitButton);
        bottomButtons.add(remindButton);
        left.add(bottomButtons, BorderLayout.SOUTH);
        left.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        add(left, BorderLayout.WEST);

        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(new TitledBorder("3. Result"));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        JPanel chartBox = new JPanel(new BorderLayout(4, 4));
        chartBox.add(chartPanel, BorderLayout.CENTER);
        chartBox.add(chartButton, BorderLayout.SOUTH);
        tabs.addTab("Result", resultScroll);
        tabs.addTab("Items", itemPanel);
        tabs.addTab("Chart", chartBox);
        tabs.setPreferredSize(new Dimension(500, 400));
        right.add(tabs, BorderLayout.CENTER);
        

        JPanel rightWrap = new JPanel(new BorderLayout());
        rightWrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        rightWrap.add(right, BorderLayout.CENTER);
        add(rightWrap, BorderLayout.CENTER);

        add(statusLabel, BorderLayout.SOUTH);
    }

    private void registerListeners(){
        addButton.addActionListener(this);
        removeButton.addActionListener(this);
        clearButton.addActionListener(this);
        splitButton.addActionListener(this);
        remindButton.addActionListener(this);
        chartButton.addActionListener(this);
        addItemButton.addActionListener(this);
        removeItemButton.addActionListener(this);
        saveItem.addActionListener(this);
        loadItem.addActionListener(this);
        exitItem.addActionListener(this);
        aboutItem.addActionListener(this);

        discountCheck.addItemListener(new ItemListener(){
            @Override
            public void itemStateChanged(ItemEvent e){
                discountField.setEnabled(discountCheck.isSelected());
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e){
        Object source = e.getSource();
        try{
            if(source == addButton){
                addFriend();
            }else if(source == removeButton){
                removeLastFriend();
            }else if(source == clearButton){
                clearAll();
            }else if(source == splitButton){
                splitBill();
            }else if(source == remindButton){
                setReminder();
            }else if(source == chartButton){
                chartPanel.toggleMode();
            }else if(source == addItemButton){
                addItem();
            }else if(source == removeItemButton){
                removeLastItem();
            }else if(source == saveItem){
                saveToFile();
            }else if(source == loadItem){
                loadFromFile();
            }else if(source == exitItem){
                System.exit(0);
            }else if(source == aboutItem){
                JOptionPane.showMessageDialog(this,
                    "HissabKitaab\nSplits a bill between friends and tells who must pay whom.\n"
                    + "OOP Project - Fall 2026", "About", JOptionPane.INFORMATION_MESSAGE);
            }
        }catch(NumberFormatException ex){
            showError("Please enter a valid number (example: 1500 or 1500.50).");
        }catch(InvalidAmountException ex){
            showError(ex.getMessage());
        }catch(IllegalArgumentException ex){
            showError("Invalid data: " + ex.getMessage());
        }catch(IOException ex){
            showError("File problem: " + ex.getMessage());
        }finally{
            friendsArea.setCaretPosition(0);
        }
    }

    private void addFriend() throws InvalidAmountException {
        String name = friendNameField.getText().trim();
        if(name.isEmpty()){
            throw new InvalidAmountException("Friend name cannot be empty");
        }
        for(Friends f : friends){
            if(f.getName().equalsIgnoreCase(name)){
                throw new InvalidAmountException(name + " is already added");
            }
        }
        float paid = paidField.getText().trim().isEmpty() ? 0f : parseNumber(paidField.getText());
        if(paid < 0){
            throw new InvalidAmountException("Amount paid cannot be negative");
        }

        Friends friend = new RegularMember(name, 0);
        if(paid > 0){
            friend.payAmount(paid);
        }
        friends.add(friend);

        friendNameField.setText("");
        paidField.setText("");
        friendNameField.requestFocus();
        refreshFriends();
        setStatus("Added " + name);
    }

        private void removeLastFriend(){
        if(friends.isEmpty()){
            setStatus("No friends to remove");
            return;
        }
        Friends removed = friends.remove(friends.size() - 1);

        java.util.Iterator<Item> it = items.iterator();
        while(it.hasNext()){
            Item item = it.next();
            item.getSharedBy().remove(removed.getName());
            if(item.getSharedBy().isEmpty()){
                it.remove();
            }
        }

        refreshFriends();
        refreshItems();
        setStatus("Removed " + removed.getName());
    }
    private void clearAll(){
        friends.clear();
        items.clear();
        refreshItems();
        tipField.setText("0");
        lastLedger = null;
        refreshFriends();
        resultArea.setText("");
        chartPanel.clear();
        billNameField.setText("Group Bill");
        totalField.setText("");
        lunchRadio.setSelected(true);
        discountCheck.setSelected(false);
        discountField.setText("0");
        setStatus("Cleared");
    }

    private void splitBill() throws InvalidAmountException {
        if(friends.size() < 2){
            throw new InvalidAmountException("Add at least 2 friends first");
        }
        float total = parseNumber(totalField.getText());
        if(total <= 0){
            throw new InvalidAmountException("Total amount must be greater than 0");
        }
        float discount = 0f;
        if(discountCheck.isSelected()){
            discount = parseNumber(discountField.getText());
            if(discount < 0 || discount > 100){
                throw new InvalidAmountException("Discount must be between 0 and 100");
            }
        }
        float tip = tipField.getText().trim().isEmpty() ? 0f : parseNumber(tipField.getText());
        if(tip < 0 || tip > 100){
            throw new InvalidAmountException("Tip must be between 0 and 100");
        }

        Friends mainPayer = friends.get(0);
        for(Friends f : friends){
            if(f.getAmountpaid() > mainPayer.getAmountpaid()){
                mainPayer = f;
            }
        }
                // the friend who paid the most becomes the group leader
        for(int i = 0; i < friends.size(); i++){
            Friends f = friends.get(i);
            if(f == mainPayer){
                mainPayer = new GroupLeader(f.getName(), f.getAmountpaid(), friends.size());
                friends.set(i, mainPayer);
            }else if(f instanceof GroupLeader){
                friends.set(i, new RegularMember(f.getName(), f.getAmountpaid()));
            }
        }

        BillType type = lunchRadio.isSelected() ? BillType.LUNCH : BillType.DINNER;
        String billName = billNameField.getText().trim();
        if(billName.isEmpty()){
            billName = "Group Bill";
        }
        Bills bill = type.create(billName, total, mainPayer);

        SplitCalculator calculator = new SplitCalculator();
            calculator.setTip(tip);
        if(items.isEmpty()){
            calculator.calculate(bill, friends, discount);
        }else{
            calculator.calculateItemized(bill, friends, items, discount);
        }
        lastLedger = calculator.getLedger();
        resultArea.setText(buildReport(bill, type, total, discount, calculator));
        colorResult();
        tabs.setSelectedIndex(0); 
        chartPanel.setData(friends, calculator);
        resultArea.setCaretPosition(0);
        setStatus("Bill split between " + friends.size() + " friends");
    }

    private String buildReport(Bills bill, BillType type, float total, float discount,
                               SplitCalculator calc){
        StringBuilder sb = new StringBuilder();
        sb.append("===== BILL SUMMARY ==========\n");
        sb.append("Bill      : ").append(bill.getBillName()).append(" (").append(type.getLabel()).append(")\n");
        sb.append(String.format("Entered   : %s %.2f%n", Payable.CURRENCY, total));
        if(discount > 0){
            sb.append(String.format("Discount  : %.1f%%%n", discount));
        }
        if(type == BillType.DINNER){
            sb.append("Service   : 10% added\n");
        }
        if(calc.getTip() > 0){
        sb.append(String.format("Tip       : %.1f%%%n", calc.getTip()));
        }
        sb.append(String.format("Final bill: %s %.2f%n", Payable.CURRENCY, calc.getEffectiveTotal()));
        sb.append(String.format("Friends   : %d%n", friends.size()));
        if(items.isEmpty()){
            sb.append(String.format("Each share: %s %.2f%n", Payable.CURRENCY, calc.getShare()));
        }else{
            sb.append("Split     : by items (each pays for what they shared)\n");
        }
        sb.append("\n-------- WHO PAID WHAT ----------\n");
        for(Friends f : friends){
            float net = calc.getNet(f.getName());
            String status;
            if(net > 0.005f){
                status = String.format("gets back %.2f", net);
            }else if(net < -0.005f){
                status = String.format("must pay %.2f", -net);
            }else{
                status = "all settled";
            }
            sb.append(String.format("%s (%s)%n   paid %.2f | share %.2f%n   -> %s%n",
                f.getName(), f.getRole(), f.getAmountpaid(), calc.getShareOf(f.getName()), status));
        }
        sb.append("\n---------- WHO PAYS WHOM ----------\n");
        if(calc.getLedger().isEmpty()){
            sb.append("Nobody owes anything. Everyone paid their share.\n");
        }else{
            sb.append(calc.getLedger().toText());
        }
        return sb.toString();
    }

    private void saveToFile() throws IOException {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("hissabkitaab_data.txt"));
        if(chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION){
            return;
        }
        BillType type = lunchRadio.isSelected() ? BillType.LUNCH : BillType.DINNER;
        FileManager.save(chooser.getSelectedFile().getPath(), billNameField.getText(),
            totalField.getText(), type, discountCheck.isSelected(), discountField.getText(), friends);
        setStatus("Saved to " + chooser.getSelectedFile().getName());
    }

    private void loadFromFile() throws IOException, InvalidAmountException {
        JFileChooser chooser = new JFileChooser();
        if(chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION){
            return;
        }
        FileManager.SavedBill data = FileManager.load(chooser.getSelectedFile().getPath());
        items.clear();
        refreshItems();

        billNameField.setText(data.billName);
        totalField.setText(data.totalText);
        if(data.type == BillType.DINNER){
            dinnerRadio.setSelected(true);
        }else{
            lunchRadio.setSelected(true);
        }
        discountCheck.setSelected(data.discountEnabled);
        discountField.setEnabled(data.discountEnabled);
        discountField.setText(data.discountText);

        friends.clear();
        friends.addAll(data.friends);
        refreshFriends();
        resultArea.setText("");
        chartPanel.clear();
        setStatus("Loaded " + chooser.getSelectedFile().getName());
    }
    private void setReminder() throws InvalidAmountException {
        if(lastLedger == null || lastLedger.isEmpty()){
            throw new InvalidAmountException("Split the bill first. There is nothing to remind about.");
        }
        String input = JOptionPane.showInputDialog(this,
            "Remind after how many minutes? (0 = show now)", "1");
        if(input == null){
            return;
        }
        float minutes = parseNumber(input);
        if(minutes < 0 || minutes > 1440){
            throw new InvalidAmountException("Minutes must be between 0 and 1440");
        }
        ReminderService.schedule(this, lastLedger, minutes);
        setStatus(minutes == 0 ? "Reminder shown" : "Reminder set for " + minutes + " minute(s)");
    }
        private void addItem() throws InvalidAmountException {
        if(friends.size() < 2){
            throw new InvalidAmountException("Add at least 2 friends before adding items");
        }
        JTextField nameBox = new JTextField(12);
        JTextField priceBox = new JTextField(8);
        JCheckBox[] boxes = new JCheckBox[friends.size()];

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Item name (example: Pizza):"));
        form.add(nameBox);
        form.add(new JLabel("Price (PKR):"));
        form.add(priceBox);
        form.add(new JLabel("Who shared this item?"));
        for(int i = 0; i < friends.size(); i++){
            boxes[i] = new JCheckBox(friends.get(i).getName(), true);
            form.add(boxes[i]);
        }
        Theme.apply(form, Theme.BACKGROUND);

        int answer = JOptionPane.showConfirmDialog(this, form, "Add Item",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(answer != JOptionPane.OK_OPTION){
            return;
        }

        String name = nameBox.getText().trim();
        if(name.isEmpty()){
            throw new InvalidAmountException("Item name cannot be empty");
        }
        float price = parseNumber(priceBox.getText());
        if(price <= 0){
            throw new InvalidAmountException("Item price must be greater than 0");
        }
        ArrayList<String> sharers = new ArrayList<>();
        for(int i = 0; i < friends.size(); i++){
            if(boxes[i].isSelected()){
                sharers.add(friends.get(i).getName());
            }
        }
        if(sharers.isEmpty()){
            throw new InvalidAmountException("Select at least one friend for this item");
        }
        items.add(new Item(name, price, sharers));
        refreshItems();
        setStatus("Added item " + name);
    }

    private void removeLastItem(){
        if(items.isEmpty()){
            setStatus("No items to remove");
            return;
        }
        Item removed = items.remove(items.size() - 1);
        refreshItems();
        setStatus("Removed item " + removed.getName());
    }

    private void refreshItems(){
        StringBuilder sb = new StringBuilder();
        float sum = 0;
        int number = 1;
        for(Item it : items){
            sb.append(number++).append(". ").append(it.getSummary()).append("\n");
            sum += it.getPrice();
        }
        itemsArea.setText(sb.toString());
        totalField.setEditable(items.isEmpty());
        totalField.setBackground(items.isEmpty() ? Theme.CARD : Theme.HIGHLIGHT);
        if(items.isEmpty()){
            totalField.setText("");
        }else{
            totalField.setText(String.format(java.util.Locale.US, "%.2f", sum));
        }
    }

    private void refreshFriends(){
        StringBuilder sb = new StringBuilder();
        int number = 1;
        for(Friends f : friends){
            sb.append(number++).append(". ").append(f.getName())
              .append("  -  paid ").append(String.format("%.2f", f.getAmountpaid())).append("\n");
        }
        friendsArea.setText(sb.toString());
    }

    private float parseNumber(String text){
        float value = Float.parseFloat(text.trim());
        if(Float.isNaN(value) || Float.isInfinite(value)){
            throw new NumberFormatException("not a valid number");
        }
        return value;
    }

    private void showError(String message){
        JOptionPane.showMessageDialog(this, message, "Problem", JOptionPane.ERROR_MESSAGE);
        setStatus("Error: " + message);
    }
    private void colorResult(){
    StyledDocument doc = resultArea.getStyledDocument();
    int start = 0;
    for(String line : resultArea.getText().split("\n", -1)){
        SimpleAttributeSet style = new SimpleAttributeSet();
        if(line.contains("gets back")){
            StyleConstants.setForeground(style, Theme.GREEN);
            StyleConstants.setBold(style, true);
        }else if(line.contains("must pay")){
            StyleConstants.setForeground(style, Theme.RED);
            StyleConstants.setBold(style, true);
        }else if(line.contains(" owes ")){
            StyleConstants.setForeground(style, Theme.PRIMARY_DARK);
            StyleConstants.setBold(style, true);
        }else if(line.startsWith("=====") || line.startsWith("-----")){
            StyleConstants.setForeground(style, Theme.PRIMARY);
            StyleConstants.setBold(style, true);
        }else{
            StyleConstants.setForeground(style, Theme.TEXT);
        }
        doc.setCharacterAttributes(start, line.length(), style, false);
        start += line.length() + 1;
    }
}

    private void setStatus(String text){
        statusLabel.setText(" " + text);
    }

        public static void main(String[] args){
        SwingUtilities.invokeLater(new Runnable(){
            @Override
            public void run(){
                Theme.useLookAndFeel();
                new LoginFrame().setVisible(true);
            }
        });
    }
}
