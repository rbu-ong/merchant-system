MerchantSystem - Reconstructed project
-------------------------------------

Files included:
- Main.java
- DashboardFrame.java
- User.java
- Customer.java
- Item.java
- Installment.java
- Payment.java
- EditUserDialog.java
- EditCustomerDialog.java
- AddPaymentForm.java
- README.txt

How to compile (command line, JDK installed):
$ javac *.java
$ java Main

Notes:
- This project uses in-memory collections (ArrayList). If you want JDBC/Database persistence,
  you can modify preloadData() and the CRUD methods to use JDBC (e.g., SQLite or MySQL).
- Dialog classes (EditUserDialog, EditCustomerDialog, AddPaymentForm) are simple JDialog forms.
- If you get errors about Java version: the code targets Java 8 compatible syntax.

If you want, I can:
- Add a Gradle/Maven build file.
- Implement SQLite persistence and basic DAO classes.
- Export a ZIP with this project.