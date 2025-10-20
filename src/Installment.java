import java.util.Map;

public class Installment {
    private int installmentID;
    private Map<String,Integer> items; // itemID -> qty
    private double totalPrice;
    private double paidAmount;
    private double balance;
    private String dueDate;
    private int customerID;
    private String status; // ✅ NEW FIELD

    // Main constructor with status
    public Installment(int installmentID, int customerID, Map<String,Integer> items, double totalPrice, double paidAmount, double balance, String dueDate, String status){
        this.installmentID = installmentID;  
        this.items = items; 
        this.totalPrice = totalPrice;
        this.paidAmount = paidAmount; 
        this.balance = balance; 
        this.customerID = customerID;
        this.dueDate = dueDate;
        this.status = status;
    }

    // Convenience constructor (defaults to active)
    public Installment(int installmentID, int customerID, Map<String,Integer> items, double totalPrice, double paidAmount, double balance, String dueDate){
        this(installmentID, customerID, items, totalPrice, paidAmount, balance, dueDate, "active");
    }

    public int getInstallmentID(){ return installmentID; }
    public int getCustomerID(){ return customerID; }
    public Map<String,Integer> getItems(){ return items; }
    public double getTotalPrice(){ return totalPrice; }
    public double getPaidAmount(){ return paidAmount; }
    public double getBalance(){ return balance; }
    public String getDueDate(){ return dueDate; }
    public String getStatus(){ return status; }

    public void setPaidAmount(double p) {
        this.paidAmount = p;
        this.balance = this.totalPrice - this.paidAmount;
    }

    public void setBalance(double b){ this.balance = b; }
    public void setStatus(String s){ this.status = s; }
}
