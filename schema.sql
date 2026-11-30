-- The Banking System database schema
-- Part B, Section 7
--
-- Written for H2. One line differs from MS SQL Server and is noted below.

DROP TABLE IF EXISTS Transactions;
DROP TABLE IF EXISTS Accounts;
DROP TABLE IF EXISTS Customers;

CREATE TABLE Customers (
                           customerId VARCHAR(10) NOT NULL,
                           firstName VARCHAR(50) NOT NULL,
                           surname VARCHAR(50) NOT NULL,
                           address VARCHAR(120),
                           pin VARCHAR(10) NOT NULL,
                           CONSTRAINT PK_Customers PRIMARY KEY (customerId)
);

-- All three account types share this table. The accountType column records
-- which subclass the row belongs to, so the data access layer can rebuild
-- the right object. employerName and employerAddress are for Cheque accounts.
-- ON DELETE CASCADE is the composition relationship from the Class Diagram.
CREATE TABLE Accounts (
                          accountNumber VARCHAR(15) NOT NULL,
                          customerId VARCHAR(10) NOT NULL,
                          accountType VARCHAR(15) NOT NULL,
                          balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                          branch VARCHAR(40),
                          dateOpened DATE,
                          employerName VARCHAR(60),
                          employerAddress VARCHAR(120),
                          CONSTRAINT PK_Accounts PRIMARY KEY (accountNumber),
                          CONSTRAINT FK_Accounts_Customers FOREIGN KEY (customerId)
                              REFERENCES Customers (customerId) ON DELETE CASCADE
);

-- txId is AUTO_INCREMENT because this is H2. The same column in
-- MS SQL Server would be written IDENTITY(1,1).
CREATE TABLE Transactions (
                              txId INT NOT NULL AUTO_INCREMENT,
                              accountNumber VARCHAR(15) NOT NULL,
                              txDate DATETIME NOT NULL,
                              txType VARCHAR(12) NOT NULL,
                              amount DECIMAL(15,2) NOT NULL,
                              description VARCHAR(100),
                              CONSTRAINT PK_Transactions PRIMARY KEY (txId),
                              CONSTRAINT FK_Transactions_Accounts FOREIGN KEY (accountNumber)
                                  REFERENCES Accounts (accountNumber) ON DELETE CASCADE
);

-- Ten sample customers, as the guidelines require.
-- Sign in during the demonstration as CUST001, PIN 1234.

INSERT INTO Customers (customerId, firstName, surname, address, pin) VALUES
                                                                         ('CUST001', 'Thabo', 'Moeng', 'Plot 145, Gaborone', '1234'),
                                                                         ('CUST002', 'Naledi', 'Pule', 'Plot 2207, Block 6, Gaborone', '2345'),
                                                                         ('CUST003', 'Kagiso', 'Seretse', 'Plot 880, Mogoditshane', '3456'),
                                                                         ('CUST004', 'Boitumelo', 'Tau', 'Plot 51, Francistown', '4567'),
                                                                         ('CUST005', 'Mpho', 'Dikgang', 'Plot 1340, Tlokweng', '5678'),
                                                                         ('CUST006', 'Lesedi', 'Kgosi', 'Plot 76, Ghanzi', '6789'),
                                                                         ('CUST007', 'Tshepo', 'Modise', 'Plot 3015, Phakalane', '7890'),
                                                                         ('CUST008', 'Keabetswe', 'Rammidi', 'Plot 410, Maun', '8901'),
                                                                         ('CUST009', 'Oratile', 'Baruti', 'Plot 128, Lobatse', '9012'),
                                                                         ('CUST010', 'Gofaone', 'Selepe', 'Plot 695, Serowe', '0123');

INSERT INTO Accounts (accountNumber, customerId, accountType, balance, branch, dateOpened, employerName, employerAddress) VALUES
                                                                                                                              ('ACC0001', 'CUST001', 'Savings', 4500.00, 'Gaborone Main', '2026-02-11', NULL, NULL),
                                                                                                                              ('ACC0002', 'CUST001', 'Investment', 18000.00, 'Gaborone Main', '2026-02-11', NULL, NULL),
                                                                                                                              ('ACC0003', 'CUST001', 'Cheque', 7250.00, 'Gaborone Main', '2026-03-02', 'Brightside Insurance Brokers', 'Plot 145, Gaborone'),
                                                                                                                              ('ACC0004', 'CUST002', 'Savings', 2300.00, 'Gaborone Main', '2026-03-19', NULL, NULL),
                                                                                                                              ('ACC0005', 'CUST003', 'Investment', 52000.00, 'Gaborone Main', '2026-04-07', NULL, NULL),
                                                                                                                              ('ACC0006', 'CUST004', 'Cheque', 11400.00, 'Francistown', '2026-04-23', 'Tati Nickel Mining', 'Plot 9, Francistown'),
                                                                                                                              ('ACC0007', 'CUST005', 'Savings', 860.00, 'Tlokweng', '2026-05-15', NULL, NULL),
                                                                                                                              ('ACC0008', 'CUST006', 'Investment', 9500.00, 'Ghanzi', '2026-06-01', NULL, NULL),
                                                                                                                              ('ACC0009', 'CUST007', 'Cheque', 23750.00, 'Gaborone Main', '2026-06-30', 'Debswana Diamond Company', 'Plot 1, Jwaneng'),
                                                                                                                              ('ACC0010', 'CUST008', 'Savings', 15600.00, 'Maun', '2026-07-18', NULL, NULL),
                                                                                                                              ('ACC0011', 'CUST009', 'Investment', 3100.00, 'Lobatse', '2026-08-05', NULL, NULL),
                                                                                                                              ('ACC0012', 'CUST010', 'Cheque', 6450.00, 'Serowe', '2026-09-12', 'Botswana Power Corporation', 'Plot 303, Gaborone');

INSERT INTO Transactions (accountNumber, txDate, txType, amount, description) VALUES
                                                                                  ('ACC0001', '2026-02-11 09:14:00', 'DEPOSIT', 4500.00, 'Opening deposit'),
                                                                                  ('ACC0002', '2026-02-11 09:21:00', 'DEPOSIT', 15000.00, 'Opening deposit'),
                                                                                  ('ACC0002', '2026-10-01 00:05:00', 'INTEREST', 3000.00, 'Monthly interest'),
                                                                                  ('ACC0003', '2026-03-02 11:40:00', 'DEPOSIT', 9000.00, 'Opening deposit'),
                                                                                  ('ACC0003', '2026-09-28 16:02:00', 'WITHDRAWAL', 1750.00, 'Withdrawal'),
                                                                                  ('ACC0004', '2026-03-19 10:07:00', 'DEPOSIT', 2300.00, 'Opening deposit'),
                                                                                  ('ACC0005', '2026-04-07 14:33:00', 'DEPOSIT', 52000.00, 'Opening deposit'),
                                                                                  ('ACC0006', '2026-04-23 08:55:00', 'DEPOSIT', 11400.00, 'Salary'),
                                                                                  ('ACC0007', '2026-05-15 13:12:00', 'DEPOSIT', 860.00, 'Opening deposit'),
                                                                                  ('ACC0008', '2026-06-01 09:48:00', 'DEPOSIT', 9500.00, 'Opening deposit'),
                                                                                  ('ACC0009', '2026-06-30 15:26:00', 'DEPOSIT', 23750.00, 'Salary'),
                                                                                  ('ACC0010', '2026-07-18 11:03:00', 'DEPOSIT', 15600.00, 'Opening deposit'),
                                                                                  ('ACC0011', '2026-08-05 10:19:00', 'DEPOSIT', 3100.00, 'Opening deposit'),
                                                                                  ('ACC0012', '2026-09-12 12:41:00', 'DEPOSIT', 6450.00, 'Salary');