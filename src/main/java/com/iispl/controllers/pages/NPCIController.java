package com.iispl.controllers.pages;

import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.Executions;

public class NPCIController extends SelectorComposer<Component> {

    @Listen("onClick = #nextBtn")
    public void next() {
        Executions.sendRedirect("/pages/status.zul");
    }
}