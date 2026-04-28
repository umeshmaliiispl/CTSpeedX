package com.iispl.controllers.pages;

import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.Executions;

public class StatusController extends SelectorComposer<Component> {

    @Listen("onClick = #restartBtn")
    public void restart() {
        Executions.sendRedirect("/index.zul");
    }
}