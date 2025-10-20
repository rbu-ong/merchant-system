import javax.swing.*;
import java.awt.*;

public class AddPaymentForm extends JDialog {
    private JTextField instField, amtField, dateField;
    private boolean submitted = false;

    public AddPaymentForm(Frame parent) {
        super(parent, "Add Payment", true);
        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0,2,8,8));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        instField = new JTextField();
        amtField = new JTextField();
        dateField = new JTextField(java.time.LocalDate.now().toString());

        form.add(new JLabel("Installment ID:")); form.add(instField);
        form.add(new JLabel("Amount (₱):")); form.add(amtField);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(dateField);

        JPanel buttons = new JPanel();
        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        buttons.add(save); buttons.add(cancel);

        save.addActionListener(e -> {
            submitted = true;
            dispose();
        });
        cancel.addActionListener(e -> dispose());

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isSubmitted(){ return submitted; }
    public String getInstallmentID(){ return instField.getText().trim(); }
    public double getAmount(){ return Double.parseDouble(amtField.getText().trim()); }
    public String getDate(){ return dateField.getText().trim(); }
}