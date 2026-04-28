package com.iispl.controllers.pages;

import java.util.*;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.Selectors;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;

import org.zkoss.zul.*;

import com.iispl.entity.Cheque;
import com.iispl.service.ChequeService;
import com.iispl.service.ChequeServiceImpl;

public class ChequeEntryController extends SelectorComposer<Component> {

    @Wire private Vlayout cardContainer;
    @Wire private Vlayout chequeListBox;
    @Wire private Progressmeter progress;
    @Wire private Button validateBtn;

    private List<Div> cards = new ArrayList<>();
    private Set<Integer> savedIndexes = new HashSet<>();

    private int currentIndex = 0;
    private final int MAX = 5;

    private ChequeService service = new ChequeServiceImpl();

    @Override
    public void doAfterCompose(Component comp) throws Exception {
        super.doAfterCompose(comp);
        Selectors.wireComponents(comp, this, false);

        addCard(); // first cheque
    }

    // ================= ADD =================
    @Listen("onClick = #addBtn")
    public void addCard() {

        if (cards.size() >= MAX) {
            Messagebox.show("Maximum 5 cheques allowed");
            return;
        }

        int index = cards.size();

        Div card = createChequeCard(index + 1);
        cardContainer.appendChild(card);
        cards.add(card);

        createSidebarItem(index);

        switchTo(index);
        updateProgress();
    }

    // ================= SIDEBAR =================
    private void createSidebarItem(int index) {

        Div item = new Div();
        item.setSclass("sidebar-item");

        Label lbl = new Label("Cheque " + (index + 1));
        item.appendChild(lbl);

        int idx = index;
        item.addEventListener("onClick", e -> switchTo(idx));

        chequeListBox.appendChild(item);
    }

    // ================= SWITCH =================
    private void switchTo(int index) {

        currentIndex = index;

        for (int i = 0; i < cards.size(); i++) {

            cards.get(i).setVisible(i == index);

            Div sidebar = (Div) chequeListBox.getChildren().get(i);
            sidebar.setSclass("sidebar-item" + (i == index ? " active" : ""));
        }

        updateButtons();
    }

    // ================= CREATE CARD =================
    private Div createChequeCard(int number) {

        Div card = new Div();
        card.setSclass("card");

        if (!cards.isEmpty()) {
            card.setVisible(false);
        }

        Vlayout root = new Vlayout();

        root.appendChild(new Label("Cheque " + number));

        Grid grid = new Grid();
        grid.setWidth("100%");

        Columns cols = new Columns();
        cols.appendChild(new Column());
        cols.appendChild(new Column());
        grid.appendChild(cols);

        Rows rows = new Rows();

        Row r1 = new Row();
        Textbox acc = new Textbox();
        acc.setPlaceholder("Enter account number");
        Textbox ifsc = new Textbox();
        ifsc.setPlaceholder("Enter IFSC code");
        r1.appendChild(acc);
        r1.appendChild(ifsc);

        Row r2 = new Row();
        Textbox chequeNo = new Textbox();
        chequeNo.setPlaceholder("Enter cheque number");
        Textbox amount = new Textbox();
        amount.setPlaceholder("Enter amount");
        r2.appendChild(chequeNo);
        r2.appendChild(amount);

        Row r3 = new Row();
        Datebox date = new Datebox();
        date.setFormat("dd/MM/yyyy");
        Textbox payee = new Textbox();
        payee.setPlaceholder("Enter payee name");
        r3.appendChild(date);
        r3.appendChild(payee);

        rows.appendChild(r1);
        rows.appendChild(r2);
        rows.appendChild(r3);

        grid.appendChild(rows);
        root.appendChild(grid);

        card.appendChild(root);

        return card;
    }

    // ================= SAVE =================
  @Listen("onClick = #saveBtn")
public void saveAndNext() {

    try {

        // 🚫 Prevent duplicate save
        if (savedIndexes.contains(currentIndex)) {
            Messagebox.show("Already saved this cheque");
            return;
        }

        Div currentCard = cards.get(currentIndex);

        Vlayout layout = (Vlayout) currentCard.getChildren().get(0);
        Grid grid = (Grid) layout.getChildren().get(1);
        Rows rows = grid.getRows();

        Row r1 = (Row) rows.getChildren().get(0);
        Row r2 = (Row) rows.getChildren().get(1);
        Row r3 = (Row) rows.getChildren().get(2);

        Textbox acc = (Textbox) r1.getChildren().get(0);
        Textbox ifsc = (Textbox) r1.getChildren().get(1);
        Textbox chequeNo = (Textbox) r2.getChildren().get(0);
        Textbox amount = (Textbox) r2.getChildren().get(1);
        Datebox date = (Datebox) r3.getChildren().get(0);
        Textbox payee = (Textbox) r3.getChildren().get(1);

        // ✅ VALIDATION
        if (acc.getValue().isEmpty() ||
            chequeNo.getValue().isEmpty() ||
            amount.getValue().isEmpty() ||
            date.getValue() == null) {

            Messagebox.show("All fields required");
            return;
        }

        // ✅ CREATE OBJECT
        Cheque c = new Cheque();

        c.setAccountNo(acc.getValue());
        c.setIfsc(ifsc.getValue());
        c.setChequeNo(chequeNo.getValue());
        c.setAmount(Double.parseDouble(amount.getValue()));
        c.setChequeDate(date.getValue());
        c.setPayeeName(payee.getValue());

        // 🔥🔥🔥 CRITICAL FIX (THIS WAS MISSING)
        c.setStatus(com.iispl.enums.ChequeStatus.PENDING);
        c.setValidationStatus(com.iispl.enums.ValidationStatus.PENDING);

        // ✅ SAVE
        service.saveCheque(c);

        // ✅ MARK SAVED
        savedIndexes.add(currentIndex);

        Messagebox.show("Cheque " + (currentIndex + 1) + " saved");

        // 👉 MOVE NEXT
        if (currentIndex < cards.size() - 1) {
            currentIndex++;
            switchTo(currentIndex);
        } else if (cards.size() < MAX) {
            addCard();
        } else {
            Executions.sendRedirect("/pages/validation.zul");
        }

        updateProgress();

    } catch (Exception e) {
        e.printStackTrace();
        Messagebox.show("Error saving cheque: " + e.getMessage());
    }
}

    
    
    
    
    
    // ================= PREVIOUS =================
    @Listen("onClick = #prevBtn")
    public void previous() {
        if (currentIndex > 0) {
            currentIndex--;
            switchTo(currentIndex);
        }
    }

    // ================= VALIDATION BUTTON =================
    @Listen("onClick = #validateBtn")
    public void goValidation() {
        Executions.sendRedirect("/pages/validation.zul");
    }

    // ================= PROGRESS =================
    private void updateProgress() {
        int percent = (savedIndexes.size() * 100) / MAX;
        progress.setValue(percent);
    }

    private void updateButtons() {
        validateBtn.setVisible(savedIndexes.size() >= 1);
    }
}