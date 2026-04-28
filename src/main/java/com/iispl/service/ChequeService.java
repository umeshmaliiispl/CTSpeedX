package com.iispl.service;

import java.util.List;
import com.iispl.entity.Cheque;
import com.iispl.enums.FailedAt;
import com.iispl.enums.ValidationStatus;

public interface ChequeService {

    void saveCheque(Cheque cheque) throws Exception;

//    List<Cheque> getAllCheques() throws Exception;

    List<Cheque> getUnbatchedCheques(int limit) throws Exception;

    void updateValidation(String chequeNo,
                          ValidationStatus status,
                          FailedAt failedAt,
                          String remarks) throws Exception;

    List<Cheque> validateCheques(List<Cheque> list) throws Exception;
}