import java.awt.*;
import javax.swing.*;

public class ItemDialog extends JDialog {
    public ItemDialog(Frame owner, Item it, boolean isNew){
        super(owner, isNew? "Add Item": "Edit Item", true);
        setSize(420,320);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        JPanel p = new JPanel(new GridLayout(5,2,8,8));
        p.setBorder(new javax.swing.border.EmptyBorder(10,10,10,10));
        p.add(new JLabel("ItemID:")); JTextField tfId = new JTextField(it==null? "": it.getItemID());
        p.add(tfId);
        p.add(new JLabel("ItemName:")); JTextField tfName = new JTextField(it==null? "": it.getName());
        p.add(tfName);
        p.add(new JLabel("Description:")); JTextField tfDesc = new JTextField(it==null? "": it.getDescription());
        p.add(tfDesc);
        p.add(new JLabel("Price:")); JTextField tfPrice = new JTextField(it==null? "": Integer.toString(it.getPrice()));
        p.add(tfPrice);
        p.add(new JLabel("Stock:")); JTextField tfStock = new JTextField(it==null? "1": Double.toString(it.getStock()));
        p.add(tfStock);
        add(p, BorderLayout.CENTER);
        JPanel btns = new JPanel();
        JButton ok = new JButton("Save"); JButton cancel = new JButton("Cancel");
        btns.add(ok); btns.add(cancel);
        add(btns, BorderLayout.SOUTH);
        ok.addActionListener(e -> {
            String id = tfId.getText().trim(); if (id.isEmpty()){ JOptionPane.showMessageDialog(this,"ItemID required"); return; }
            DashboardFrame outer = (DashboardFrame)owner;
            if (isNew){
                Item newit = new Item(id, tfName.getText(), tfDesc.getText(), Integer.parseInt(tfPrice.getText()), Double.parseDouble(tfStock.getText()));
                outer.items.add(newit);
                ItemDAO.save(newit);
            } else {
                it.setItemID(id); it.setName(tfName.getText()); it.setDescription(tfDesc.getText());
                it.setPrice(Integer.parseInt(tfPrice.getText())); it.setStock(Double.parseDouble(tfStock.getText()));
                ItemDAO.save(it);
            }
            dispose();
        });
        cancel.addActionListener(e -> dispose());
    }
}
