package com.iispl.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;

import com.iispl.entity.Batch;
import com.iispl.util.Db;

public class BatchDAOImpl implements BatchDAO {

    @Override
    public void createBatch(Batch batch) throws Exception {

        Connection con = Db.getConnection();

        String sql = "INSERT INTO batch(batch_id, total_cheques, total_amount, status) VALUES (?,?,?,?)";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, batch.getBatchId());
        ps.setInt(2, batch.getTotalCheques());
        ps.setDouble(3, batch.getTotalAmount());
        ps.setString(4, batch.getStatus());

        ps.executeUpdate();

        con.close();
    }
}