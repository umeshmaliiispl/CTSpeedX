package com.iispl.dao;

import java.sql.*;
import java.util.*;

import com.iispl.entity.Cheque;
import com.iispl.enums.*;
import com.iispl.util.Db;

public class ChequeDAOImpl implements ChequeDAO {

    @Override
    public void saveCheque(Cheque c) throws Exception {

        Connection con = Db.getConnection();

        String sql = """
            INSERT INTO cheque
            (account_no, ifsc, cheque_no, amount, cheque_date, payee_name, status, validation_status)
            VALUES (?,?,?,?,?,?,?,?)
        """;

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, c.getAccountNo());
        ps.setString(2, c.getIfsc());
        ps.setString(3, c.getChequeNo());
        ps.setDouble(4, c.getAmount());
        ps.setDate(5, new java.sql.Date(c.getChequeDate().getTime()));
        ps.setString(6, c.getPayeeName());

        ps.setString(7, "PENDING");
        ps.setString(8, "PENDING");

        ps.executeUpdate();

        ps.close();
        con.close();
    }

    // ✅ FIXED — DO NOT REMOVE ROW AFTER VALIDATION
    @Override
    public List<Cheque> getUnbatchedCheques(int limit) throws Exception {

        List<Cheque> list = new ArrayList<>();

        Connection con = Db.getConnection();

        PreparedStatement ps = con.prepareStatement("""
            SELECT * FROM cheque
            WHERE batch_id IS NULL
            AND status IN ('PENDING','VALIDATED','FAILED')
            ORDER BY id DESC
            LIMIT ?
        """);

        ps.setInt(1, limit);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            list.add(mapRow(rs));
        }

        rs.close();
        ps.close();
        con.close();

        return list;
    }

    @Override
    public List<Cheque> getValidCheques(int limit) throws Exception {

        List<Cheque> list = new ArrayList<>();

        Connection con = Db.getConnection();

        PreparedStatement ps = con.prepareStatement("""
            SELECT * FROM cheque
            WHERE validation_status='PASS'
            AND batch_id IS NULL
            ORDER BY id DESC
            LIMIT ?
        """);

        ps.setInt(1, limit);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            list.add(mapRow(rs));
        }

        rs.close();
        ps.close();
        con.close();

        return list;
    }

    @Override
    public void updateBatchId(String batchId, int limit) throws Exception {

        Connection con = Db.getConnection();

        PreparedStatement ps = con.prepareStatement("""
            UPDATE cheque
            SET batch_id=?, status='BATCHED'
            WHERE id IN (
                SELECT id FROM cheque
                WHERE validation_status='PASS'
                AND batch_id IS NULL
                ORDER BY id DESC
                LIMIT ?
            )
        """);

        ps.setString(1, batchId);
        ps.setInt(2, limit);

        ps.executeUpdate();

        ps.close();
        con.close();
    }

    @Override
    public void updateValidation(String chequeNo,
                                 ValidationStatus status,
                                 FailedAt failedAt,
                                 String remarks) throws Exception {

        Connection con = Db.getConnection();

        PreparedStatement ps = con.prepareStatement("""
            UPDATE cheque
            SET validation_status=?,
                failed_at=?,
                remarks=?,
                status=?
            WHERE cheque_no=?
        """);

        ps.setString(1, status.name());
        ps.setString(2, failedAt != null ? failedAt.name() : null);
        ps.setString(3, remarks);

        String chequeStatus =
                (status == ValidationStatus.PASS) ? "VALIDATED" : "FAILED";

        ps.setString(4, chequeStatus);
        ps.setString(5, chequeNo);

        ps.executeUpdate();

        ps.close();
        con.close();
    }

    private Cheque mapRow(ResultSet rs) throws Exception {

        Cheque c = new Cheque();

        c.setId(rs.getInt("id"));
        c.setAccountNo(rs.getString("account_no"));
        c.setIfsc(rs.getString("ifsc"));
        c.setChequeNo(rs.getString("cheque_no"));
        c.setAmount(rs.getDouble("amount"));
        c.setChequeDate(rs.getDate("cheque_date"));
        c.setPayeeName(rs.getString("payee_name"));
        c.setRemarks(rs.getString("remarks"));

        c.setStatus(ChequeStatus.valueOf(rs.getString("status")));
        c.setValidationStatus(ValidationStatus.valueOf(rs.getString("validation_status")));

        String f = rs.getString("failed_at");
        if (f != null) {
            c.setFailedAt(FailedAt.valueOf(f));
        }

        return c;
    }
}