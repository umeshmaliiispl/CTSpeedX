CREATE TABLE cheque (
    id SERIAL PRIMARY KEY,
    account_no VARCHAR(20),
    ifsc VARCHAR(15),
    cheque_no VARCHAR(20),
    amount DECIMAL,
    cheque_date DATE,
    payee_name VARCHAR(50),
    status VARCHAR(20)
);






INSERT INTO cheque 
(account_no, ifsc, cheque_no, amount, cheque_date, payee_name, status)
VALUES 
('1234567890', 'SBIN0001234', 'CHK001', 5000, '2026-04-27', 'Rahul', 'PENDING');

TRUNCATE TABLE cheque RESTART IDENTITY;


SELECT * FROM cheque;



 
