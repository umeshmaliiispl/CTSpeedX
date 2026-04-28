package com.iispl.controllers.pages;

import java.util.List;
import java.util.Map;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.Sessions;

import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.Selectors;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;

import org.zkoss.zul.Label;
import org.zkoss.zul.ListModelList;
import org.zkoss.zul.Listbox;

import com.iispl.entity.Batch;
import com.iispl.entity.Cheque;
import com.iispl.service.BatchService;
import com.iispl.service.BatchServiceImpl;

public class BatchController extends SelectorComposer<Component> {

    @Wire private Label batchIdLbl, totalCountLbl, totalAmountLbl;
    @Wire private Listbox chequeTable;

    private BatchService service = new BatchServiceImpl();

    @Override
    public void doAfterCompose(Component comp) throws Exception {
        super.doAfterCompose(comp);
        Selectors.wireComponents(comp, this, false);

        loadBatch();
    }

    private void loadBatch() throws Exception {

        Session session = Sessions.getCurrent();

        Map<String, Object> data =
                (Map<String, Object>) session.getAttribute("batchData");

        if (data == null) {
            data = service.createBatch();

            if (data != null) {
                session.setAttribute("batchData", data);
            }
        }

        if (data == null) {
            batchIdLbl.setValue("No cheques available");
            totalCountLbl.setValue("");
            totalAmountLbl.setValue("");
            return;
        }

        Batch batch = (Batch) data.get("batch");
        List<Cheque> list = (List<Cheque>) data.get("cheques");

        batchIdLbl.setValue("Batch ID: " + batch.getBatchId());
        totalCountLbl.setValue("Total Cheques: " + batch.getTotalCheques());
        totalAmountLbl.setValue("Total Amount: ₹" + batch.getTotalAmount());

        chequeTable.setModel(new ListModelList<>(list));
    }

    @Listen("onClick = #nextBtn")
    public void next() {
        Sessions.getCurrent().removeAttribute("batchData");
        Executions.sendRedirect("/pages/npci.zul");
    }
}