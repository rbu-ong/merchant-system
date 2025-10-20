import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/*
 PaymentDialog now allows the user to assign amounts per selected installment.
*/
public class PaymentDialog extends JDialog {
    public PaymentDialog(Frame owner, Installment preselected){
        super(owner, "Add Payment (allocate amounts)", true);
        setSize(700,480);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new javax.swing.border.EmptyBorder(8,8,8,8));
        top.add(new JLabel(preselected==null? "Select Installment(s) to allocate amounts": "Pay Installment "+preselected.getInstallmentID()), BorderLayout.NORTH);

        String[] cols = {"Select","InstallmentID","Customer","Balance","Amount to Pay"};
        Object[][] data;
        List<Installment> selectable = new ArrayList<>();
        for (Installment ins: ((DashboardFrame)owner).installments){
            if (ins.getBalance()<=0) continue;
            selectable.add(ins);
        }
        if (preselected!=null){ selectable.clear(); selectable.add(preselected); }

        data = new Object[selectable.size()][5];
        for (int i=0;i<selectable.size();i++){
            Installment ins = selectable.get(i);
            String custName = "";
            for (Customer c: ((DashboardFrame)owner).customers) if (c.getId().equals(ins.getId())) { custName = c.getFirstName(); break; }
            data[i][0] = Boolean.TRUE;
            data[i][1] = ins.getInstallmentID();
            data[i][2] = custName;
            data[i][3] = ins.getBalance();
            data[i][4] = 0.0;
        }

        DefaultTableModel tm = new DefaultTableModel(data, cols){
            public Class getColumnClass(int c){ if (c==0) return Boolean.class; if (c==3 || c==4) return Double.class; return String.class; }
            public boolean isCellEditable(int r,int c){ return c==0 || c==4; }
        };
        JTable table = new JTable(tm);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("Total Amount to Pay:"));
        JTextField tfTotal = new JTextField(10);
        bottom.add(tfTotal);
        JButton allocate = new JButton("Allocate Proportionally"); // helper
        JButton submit = new JButton("Submit Payment");
        JButton cancel = new JButton("Cancel");
        bottom.add(allocate); bottom.add(submit); bottom.add(cancel);
        add(bottom, BorderLayout.SOUTH);

        allocate.addActionListener(e -> {
            try {
                double total = Double.parseDouble(tfTotal.getText());
                double totalBal = 0;
                for (int r=0;r<table.getRowCount();r++) if ((Boolean)table.getValueAt(r,0)) totalBal += (Double)table.getValueAt(r,3);
                if (totalBal<=0) return;
                for (int r=0;r<table.getRowCount();r++){
                    if ((Boolean)table.getValueAt(r,0)){
                        double bal = (Double)table.getValueAt(r,3);
                        double allocated = Math.round((bal/totalBal)*total*100.0)/100.0;
                        table.setValueAt(allocated, r, 4);
                    }
                }
            } catch(Exception ex){ JOptionPane.showMessageDialog(this, "Invalid total amount."); }
        });

        submit.addActionListener(e -> {
            DashboardFrame outer = (DashboardFrame)owner;
            double sum = 0;
            for (int r=0;r<table.getRowCount();r++){
                if ((Boolean)table.getValueAt(r,0)){
                    String iid = (String)table.getValueAt(r,1);
                    double amt = ((Number)table.getValueAt(r,4)).doubleValue();
                    if (amt<=0) continue;
                    // find installment and apply
                    Installment ins = null;
                    for (Installment i: outer.installments) if (i.getInstallmentID().equals(iid)) { ins=i; break; }
                    if (ins!=null){
                        String pid = "P"+String.format("%03d", outer.payments.size()+1);
                        String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                        Payment p = new Payment(pid, iid, date, amt);
                        outer.payments.add(p);
                        PaymentDAO.save(p);
                        ins.setPaidAmount(ins.getPaidAmount()+amt);
                        InstallmentDAO.save(ins);
                        sum += amt;
                        if (ins.getBalance()<=0){
                            // archive customer
                            Customer cust = null;
                            for (Customer c: outer.customers) if (c.getId().equals(ins.getCustomerID())) { cust = c; break; }
                            if (cust!=null) outer.archivedCustomers.add(cust);
                        }
                    }
                }
            }
            JOptionPane.showMessageDialog(this, "Recorded payments, total: "+sum);
            dispose();
        });

        cancel.addActionListener(e -> dispose());
    }
}
