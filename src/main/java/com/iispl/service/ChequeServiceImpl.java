package com.iispl.service;

import java.util.List;

import com.iispl.dao.*;
import com.iispl.entity.Cheque;
import com.iispl.enums.*;

public class ChequeServiceImpl implements ChequeService {

    private ChequeDAO dao = new ChequeDAOImpl();

    @Override
    public void saveCheque(Cheque cheque) throws Exception {
        dao.saveCheque(cheque);
    }

//    @Override
//    public List<Cheque> getAllCheques() throws Exception {
//        return dao.getAllCheques();
//    }

    @Override
    public List<Cheque> getUnbatchedCheques(int limit) throws Exception {
        return dao.getUnbatchedCheques(limit);
    }

    @Override
    public void updateValidation(String chequeNo,
                                 ValidationStatus status,
                                 FailedAt failedAt,
                                 String remarks) throws Exception {

        dao.updateValidation(chequeNo, status, failedAt, remarks);
    }

    // ✅ SYSTEM VALIDATION
    @Override
    public List<Cheque> validateCheques(List<Cheque> list) throws Exception {

        for (Cheque c : list) {

            if (c.getAccountNo() == null || c.getAccountNo().isEmpty()) {
                updateValidation(c.getChequeNo(),
                        ValidationStatus.FAIL,
                        FailedAt.PRESENTER_BANK,
                        "Account missing");
                continue;
            }

            if (c.getAmount() <= 0) {
                updateValidation(c.getChequeNo(),
                        ValidationStatus.FAIL,
                        FailedAt.NPCI,
                        "Invalid amount");
                continue;
            }

            if (c.getChequeDate() == null) {
                updateValidation(c.getChequeNo(),
                        ValidationStatus.FAIL,
                        FailedAt.PRESENTER_BANK,
                        "Date missing");
                continue;
            }

            updateValidation(c.getChequeNo(),
                    ValidationStatus.PASS,
                    null,
                    null);
        }

        return list;
    }
}