package com.iispl.dao;

import java.util.List;
import com.iispl.entity.Cheque;
import com.iispl.enums.FailedAt;
import com.iispl.enums.ValidationStatus;

public interface ChequeDAO {

    void saveCheque(Cheque cheque) throws Exception;

//    List<Cheque> getAllCheques() throws Exception;

    List<Cheque> getUnbatchedCheques(int limit) throws Exception;

    List<Cheque> getValidCheques(int limit) throws Exception;

    void updateBatchId(String batchId, int limit) throws Exception;

    void updateValidation(String chequeNo,
                          ValidationStatus status,
                          FailedAt failedAt,
                          String remarks) throws Exception;
}