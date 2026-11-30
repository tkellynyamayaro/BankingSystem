# Integration Test Report


Tawananyasha Kelly Nyamayaro CSE25-335


The four modules:core model, JavaFX screens, controllers and JDBC data
access were built separately and each worked on its own. These tests connect
them and prove a request travels the full path from screen, to controller, to
account object, to data access object, to database.



The tests are in src/IntegrationTest.java.
Each check is an if statement that prints PASS or FAIL and adds to a
count. No testing framework is used.

Tests and outcomes

1. testFullUserFlow :sign in, open a Savings account with 1000.00, deposit
   500.00, and confirm the database holds 1500.00 and two transaction rows.
   Outcome:pass

2. testSavingsRefusesWithdrawal :the withdrawal is refused and the balance in
   the database is still 1000.00.
   Outcome:pass

3. testInvestmentMinimumOpeningDeposit: 499.99 is refused naming BWP 500.00,
   and 500.00 opens normally.
   Outcome:pass

4. testMonthlyInterestRun:Savings 1000.00 becomes 1000.50, Investment 1000.00
   becomes 1050.00, Cheque is unchanged with no interest row.
   Outcome:pass

5. testCrudOperations: create, read, update and delete all succeed, and
   deleting a customer removes their accounts with them.
   Outcome:pass

Test 2 is the evidence of polymorphism: the controller calls withdraw() without
knowing the account type, and the Savings object refuses. Test 4 is the evidence
of the interface: only accounts implementing InterestBearing are paid, with no
special case written for Cheque.

Console output

"C:\Program Files\Java\jdk-25.0.2\bin\java.exe" "-javaagent:C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.2\lib\idea_rt.jar=62109" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath "C:\Users\Dell\IdeaProjects\BankingSystem\out\production\BankingSystem;C:\installations by me\javafx-sdk-25.0.5.1\lib\javafx-swt.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\javafx.web.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\javafx.base.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\javafx.fxml.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\javafx.media.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\javafx.swing.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\jdk.jsobject.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\javafx.controls.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\javafx.graphics.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\jfx.incubator.input.jar;C:\installations by me\javafx-sdk-25.0.5.1\lib\jfx.incubator.richtext.jar;C:\Users\Dell\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar" IntegrationTest
The Banking System - Integration Test
Part B, Section 8: Module Integration and Testing

Test 1: Full flow - sign in, open an account, deposit, check the database
PASS   the customer is signed in
PASS   the name read back is Mike Wheeler
PASS   a Savings account was opened as ACC0013
PASS   the balance stored in the database is 1500.00 (1000 + 500), actually 1500.00
PASS   the history holds 2 rows (opening deposit and deposit), actually 2

Test 2: A Savings account refuses every withdrawal
PASS   the withdrawal was refused
PASS   the message explains why: "Withdrawals are not allowed on a Savings account."
PASS   the stored balance is still 1000.00, actually 1000.00

Test 3: An Investment account needs BWP 500.00 to open
PASS   BWP 499.99 was refused
PASS   the message names the minimum: "An Investment account needs an opening deposit of at least BWP 500.00."
PASS   BWP 500.00 opened an account with balance 500.00

Test 4: Interest is 5% on Investment, 0.05% on Savings, nothing on Cheque
PASS   Savings    1000.00 -> 1000.50  (expected 1000.50)
PASS   Investment 1000.00 -> 1050.00  (expected 1050.00)
PASS   Cheque     1000.00 -> 1000.00  (expected 1000.00)
PASS   no interest transaction was written against the Cheque account

Test 5: The data access layer performs all four CRUD operations
PASS   Create: the new customer was inserted
PASS   Read: C001 reads back with surname Wheeler
PASS   Update: the surname is now Wheeler-Smith
PASS   Delete: the customer is gone
PASS   Delete: ON DELETE CASCADE removed their accounts too

Checks passed: 20    Checks failed: 0

Process finished with exit code 0
