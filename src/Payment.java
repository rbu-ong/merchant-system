public class Payment {
    private int paymentID;
    private int installmentID; // ✅ add this
    private int customerID;
    private String date;
    private double amountPaid;

    public Payment(int paymentID, int installmentID, int customerID, String date, double amountPaid) {
        this.paymentID = paymentID;
        this.installmentID = installmentID;
        this.customerID = customerID;
        this.date = date;
        this.amountPaid = amountPaid;
    }

    public int getPaymentID() { return paymentID; }
    public int getInstallmentID() { return installmentID; } // ✅ new getter
    public int getCustomerID() { return customerID; }
    public String getDate() { return date; }
    public double getAmountPaid() { return amountPaid; }
}
