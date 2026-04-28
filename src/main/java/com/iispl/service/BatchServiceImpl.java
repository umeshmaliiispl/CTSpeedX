package com.iispl.service;

import java.util.*;

import com.iispl.dao.*;
import com.iispl.entity.*;

public class BatchServiceImpl implements BatchService {

    private BatchDAO batchDAO = new BatchDAOImpl();
    private ChequeDAO chequeDAO = new ChequeDAOImpl();

    private final int LIMIT = 5;

    @Override
    public Map<String, Object> createBatch() throws Exception {

        List<Cheque> list = chequeDAO.getValidCheques(LIMIT);

        if (list.isEmpty()) return null;

        double total = list.stream().mapToDouble(Cheque::getAmount).sum();

        String batchId = "BATCH-" + UUID.randomUUID().toString().substring(0, 8);

        Batch batch = new Batch();
        batch.setBatchId(batchId);
        batch.setTotalCheques(list.size());
        batch.setTotalAmount(total);
        batch.setStatus("CREATED");

        batchDAO.createBatch(batch);

        chequeDAO.updateBatchId(batchId, LIMIT);

        Map<String, Object> map = new HashMap<>();
        map.put("batch", batch);
        map.put("cheques", list);

        return map;
    }
}