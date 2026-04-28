package com.iispl.controllers.pages;

import java.util.List;
import java.util.Map;

import org.zkoss.zk.ui.*;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.select.*;
import org.zkoss.zk.ui.select.annotation.*;
import org.zkoss.zul.*;

import com.iispl.entity.Cheque;
import com.iispl.enums.*;
import com.iispl.service.*;

public class ValidationController extends SelectorComposer<Component> {

    private static final long serialVersionUID = 1L;

    @Wire private Listbox chequeTable;
    @Wire private Label summaryLbl, warningLbl;
    @Wire private Progressmeter progress;
    @Wire private Button approveBtn;

    private ChequeService service = new ChequeServiceImpl();
    private List<Cheque> chequeList;

    private final int LIMIT = 5;

    @Override
    public void doAfterCompose(Component comp) throws Exception {
        super.doAfterCompose(comp);
        Selectors.wireComponents(comp, this, false);
        loadData();
    }

    private void loadData() throws Exception {

        chequeList = service.getUnbatchedCheques(LIMIT);
        chequeTable.getItems().clear();

        int i = 1;

        for (Cheque c : chequeList) {

            Listitem item = new Listitem();
            item.setValue(c);

            item.appendChild(new Listcell(String.valueOf(i++)));
            item.appendChild(new Listcell(c.getChequeNo()));
            item.appendChild(new Listcell(c.getAccountNo()));
            item.appendChild(new Listcell(String.valueOf(c.getAmount())));

            Listcell decisionCell = new Listcell();

            Button passBtn = new Button("✔ Pass");
            passBtn.setSclass("btn-success decisionBtn passBtn");

            Button failBtn = new Button("✖ Fail");
            failBtn.setSclass("btn-danger decisionBtn failBtn");

            // ✅ Disable after selection
            if (c.getValidationStatus() == ValidationStatus.PASS) {
                passBtn.setDisabled(true);
                failBtn.setDisabled(true);
                passBtn.setLabel("✔ Passed");
            }

            if (c.getValidationStatus() == ValidationStatus.FAIL) {
                passBtn.setDisabled(true);
                failBtn.setDisabled(true);
                failBtn.setLabel("✖ Failed");
            }

            decisionCell.appendChild(passBtn);
            decisionCell.appendChild(failBtn);

            item.appendChild(decisionCell);

            String status = "PENDING";
            if (c.getValidationStatus() == ValidationStatus.PASS) status = "PASS";
            if (c.getValidationStatus() == ValidationStatus.FAIL) status = "FAIL";

            item.appendChild(new Listcell(status));

            chequeTable.appendChild(item);
        }

        updateSummary();
    }

    @Listen("onClick = .decisionBtn")
    public void handleDecision(Event e) {

        Button btn = (Button) e.getTarget();
        boolean isPass = btn.getSclass().contains("passBtn");

        Listitem item = getItem(btn);
        Cheque c = (Cheque) item.getValue();

        try {

            if (isPass) {
                service.updateValidation(c.getChequeNo(), ValidationStatus.PASS, null, null);
                c.setValidationStatus(ValidationStatus.PASS);
            } else {
                service.updateValidation(c.getChequeNo(), ValidationStatus.FAIL,
                        FailedAt.PRESENTER_BANK, "Manual Fail");
                c.setValidationStatus(ValidationStatus.FAIL);
            }

            loadData();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Listen("onClick = #approveBtn")
    public void approveBatch() {

        try {

            long pending = chequeList.stream()
                    .filter(c -> c.getValidationStatus() == ValidationStatus.PENDING)
                    .count();

            if (pending > 0) {
                warningLbl.setValue("❌ Some cheques not reviewed");
                return;
            }

            Map<String, Object> data = new BatchServiceImpl().createBatch();

            Sessions.getCurrent().setAttribute("batchData", data);

            Executions.sendRedirect("/pages/batch.zul");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateSummary() {

        long pass = chequeList.stream()
                .filter(c -> c.getValidationStatus() == ValidationStatus.PASS)
                .count();

        long fail = chequeList.stream()
                .filter(c -> c.getValidationStatus() == ValidationStatus.FAIL)
                .count();

        int percent = chequeList.isEmpty() ? 0 :
                (int) ((pass * 100) / chequeList.size());

        progress.setValue(percent);

        summaryLbl.setValue(
                "Total: " + chequeList.size() +
                " | PASS: " + pass +
                " | FAIL: " + fail
        );

        approveBtn.setDisabled(pass == 0);
    }

    private Listitem getItem(Component c) {
        while (c != null && !(c instanceof Listitem)) {
            c = c.getParent();
        }
        return (Listitem) c;
    }
}