package ui;

import model.MenuItem;
import model.Shift;
import dao.MenuItemDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class MenuPanel extends JPanel {
    private final MenuItemDAO menuDAO = new MenuItemDAO();
    private DefaultTableModel model;
    private JTable table;
    private JComboBox<String> cbFilter;
    private JTextField tfSearch;

    public MenuPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        build();
    }

    private void build() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_COLOR),
                new EmptyBorder(16,24,16,24)));
        JPanel hl = new JPanel(new GridLayout(2,1,0,2)); hl.setOpaque(false);
        hl.add(UITheme.titleLabel("Thực đơn"));
        hl.add(UITheme.secondaryLabel("Quản lý món ăn/uống theo ca phục vụ"));
        header.add(hl, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel(new BorderLayout(0,0));
        content.setBackground(UITheme.CONTENT_BG);
        content.setBorder(new EmptyBorder(0,24,24,24));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        toolbar.setBackground(UITheme.CONTENT_BG);
        JButton btnAdd  = UITheme.primaryButton("+ Thêm món");
        JButton btnEdit = UITheme.successButton("Sửa");
        JButton btnDel  = UITheme.dangerButton("Xóa");

        cbFilter = UITheme.styledCombo(new String[]{"Tất cả ca","Ca Sáng","Ca Chiều","Ca Tối"});
        cbFilter.setPreferredSize(new Dimension(150,32));
        tfSearch = UITheme.styledField(14);
        tfSearch.setPreferredSize(new Dimension(160,32));
        tfSearch.putClientProperty("placeholder","Tìm kiếm...");

        toolbar.add(btnAdd); toolbar.add(btnEdit); toolbar.add(btnDel);
        toolbar.add(Box.createHorizontalStrut(12));
        toolbar.add(new JLabel("Lọc ca:")); toolbar.add(cbFilter);
        toolbar.add(new JLabel("Tìm:")); toolbar.add(tfSearch);

        // Table
        String[] cols = {"Mã","Tên món","Danh mục","Giá","Ca phục vụ","Trạng thái","Mô tả"};
        model = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table = new JTable(model); UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(200);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR,1));
        sp.getViewport().setBackground(Color.WHITE);

        content.add(toolbar, BorderLayout.NORTH);
        content.add(sp, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        // Events
        btnAdd.addActionListener(e  -> showForm(null));
        btnEdit.addActionListener(e -> { int r=table.getSelectedRow(); if(r<0){alert("Chọn một món!");return;} showForm((String)model.getValueAt(r,0)); });
        btnDel.addActionListener(e  -> deleteItem());
        cbFilter.addActionListener(e -> refresh());
        tfSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){filterSearch(tfSearch.getText());}
            public void removeUpdate(javax.swing.event.DocumentEvent e){filterSearch(tfSearch.getText());}
            public void changedUpdate(javax.swing.event.DocumentEvent e){}
        });
    }

    public void refresh() {
        model.setRowCount(0);
        int fi = cbFilter.getSelectedIndex();
        List<model.MenuItem> allItems = menuDAO.getAllMenuItems();
        for (model.MenuItem m : allItems) {
            if (fi==1 && !m.isAvailableInShift(Shift.CA_SANG))  continue;
            if (fi==2 && !m.isAvailableInShift(Shift.CA_CHIEU)) continue;
            if (fi==3 && !m.isAvailableInShift(Shift.CA_TOI))   continue;
            model.addRow(new Object[]{m.getId(),m.getName(),m.getCategory(),
                    String.format("%,.0fd",m.getPrice()),m.getShiftDisplay(),
                    m.isAvailable()?"Có sẵn":"Ngừng bán",m.getDescription()});
        }
    }

    private void filterSearch(String kw) {
        model.setRowCount(0);
        String k = kw.toLowerCase();
        List<model.MenuItem> allItems = menuDAO.getAllMenuItems();
        for (model.MenuItem m : allItems) {
            if (!kw.isEmpty() && !m.getName().toLowerCase().contains(k)
                    && !m.getId().toLowerCase().contains(k)
                    && !m.getCategory().toLowerCase().contains(k)) continue;
            model.addRow(new Object[]{m.getId(),m.getName(),m.getCategory(),
                    String.format("%,.0fd",m.getPrice()),m.getShiftDisplay(),
                    m.isAvailable()?"Có sẵn":"Ngừng bán",m.getDescription()});
        }
    }

    private void showForm(String editId) {
        model.MenuItem existing = editId != null ? menuDAO.getMenuItemById(editId) : null;
        JDialog dlg = new JDialog((Frame)SwingUtilities.getWindowAncestor(this),
                existing==null?"Thêm món mới":"Sửa thông tin món", true);
        dlg.setSize(480,440); dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE); p.setBorder(new EmptyBorder(20,24,20,24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill=GridBagConstraints.HORIZONTAL; gc.insets=new Insets(6,4,6,4); gc.weightx=1;

        JTextField tfId   = UITheme.styledField(10);
        JTextField tfName = UITheme.styledField(20);
        JTextField tfCat  = UITheme.styledField(12);
        JTextField tfPrice= UITheme.styledField(10);
        JTextField tfDesc = UITheme.styledField(20);
        JCheckBox  cbSang  = new JCheckBox("Ca Sáng",  true);
        JCheckBox  cbChieu = new JCheckBox("Ca Chiều", true);
        JCheckBox  cbToi   = new JCheckBox("Ca Tối",   true);
        JCheckBox  cbAvail = new JCheckBox("Đang phục vụ", true);
        for(JCheckBox cb : new JCheckBox[]{cbSang,cbChieu,cbToi,cbAvail}) { cb.setBackground(Color.WHITE); cb.setFont(UITheme.FONT_REGULAR); }

        if (existing != null) {
            tfId.setText(existing.getId()); tfId.setEnabled(false);
            tfName.setText(existing.getName()); tfCat.setText(existing.getCategory());
            tfPrice.setText(String.valueOf((int)existing.getPrice()));
            tfDesc.setText(existing.getDescription());
            cbSang.setSelected(existing.isAvailableInShift(Shift.CA_SANG));
            cbChieu.setSelected(existing.isAvailableInShift(Shift.CA_CHIEU));
            cbToi.setSelected(existing.isAvailableInShift(Shift.CA_TOI));
            cbAvail.setSelected(existing.isAvailable());
        }

        String[][] rows = {{"Mã món *",""},{"Tên món *",""},{"Danh mục *",""},{"Giá (đ) *",""},{"Mô tả",""}};
        JTextField[] fields = {tfId, tfName, tfCat, tfPrice, tfDesc};
        for (int i=0;i<fields.length;i++) {
            gc.gridx=0; gc.gridy=i; gc.weightx=0;
            JLabel l = new JLabel(rows[i][0]); l.setFont(UITheme.FONT_BOLD); p.add(l,gc);
            gc.gridx=1; gc.weightx=1; p.add(fields[i],gc);
        }
        gc.gridx=0; gc.gridy=5; gc.weightx=0;
        p.add(new JLabel("Ca phục vụ:") {{setFont(UITheme.FONT_BOLD);}}, gc);
        gc.gridx=1;
        JPanel shiftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); shiftPanel.setBackground(Color.WHITE);
        shiftPanel.add(cbSang); shiftPanel.add(cbChieu); shiftPanel.add(cbToi);
        p.add(shiftPanel, gc);
        gc.gridx=1; gc.gridy=6; p.add(cbAvail, gc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT)); btnRow.setBackground(Color.WHITE);
        JButton btnOk = UITheme.primaryButton(existing==null?"Thêm món":"Lưu thay đổi");
        JButton btnX  = UITheme.outlineButton("Hủy");
        btnRow.add(btnX); btnRow.add(btnOk);
        gc.gridx=0; gc.gridy=7; gc.gridwidth=2; p.add(btnRow,gc);

        btnOk.addActionListener(e -> {
            if (tfName.getText().trim().isEmpty()||tfCat.getText().trim().isEmpty()||tfPrice.getText().trim().isEmpty()) {
                alert("Vui lòng điền đầy đủ thông tin!"); return;
            }
            double price; try{price=Double.parseDouble(tfPrice.getText().trim().replace(",",""));}
            catch(Exception ex){alert("Giá không hợp lệ!");return;}
            Set<Shift> shifts = new HashSet<>();
            if(cbSang.isSelected()) shifts.add(Shift.CA_SANG);
            if(cbChieu.isSelected()) shifts.add(Shift.CA_CHIEU);
            if(cbToi.isSelected()) shifts.add(Shift.CA_TOI);
            if(shifts.isEmpty()) shifts=EnumSet.allOf(Shift.class);

            if (existing==null) {
                String id = tfId.getText().trim().toUpperCase();
                if(id.isEmpty()){alert("Nhập mã món!");return;}
                // Kiểm tra trùng mã
                if(menuDAO.getMenuItemById(id) != null){alert("Mã đã tồn tại!");return;}
                model.MenuItem newItem = new model.MenuItem(id, tfName.getText().trim(), tfCat.getText().trim(),
                        price, tfDesc.getText().trim(), shifts.toArray(new Shift[0]));
                newItem.setAvailable(cbAvail.isSelected());
                if(menuDAO.addMenuItem(newItem)) {
                    JOptionPane.showMessageDialog(dlg,"Đã thêm món: "+tfName.getText().trim());
                } else {
                    alert("Lỗi khi thêm món!");
                }
            } else {
                existing.setName(tfName.getText().trim());
                existing.setCategory(tfCat.getText().trim());
                existing.setPrice(price);
                existing.setDescription(tfDesc.getText().trim());
                existing.setAvailableShifts(shifts);
                existing.setAvailable(cbAvail.isSelected());
                if(menuDAO.updateMenuItem(existing)) {
                    JOptionPane.showMessageDialog(dlg,"Đã cập nhật: "+existing.getName());
                } else {
                    alert("Lỗi cập nhật!");
                }
            }
            dlg.dispose(); refresh();
        });
        btnX.addActionListener(e->dlg.dispose());
        dlg.add(p); dlg.setVisible(true);
    }

    private void deleteItem() {
        int r=table.getSelectedRow(); if(r<0){alert("Chọn một món!"); return;}
        String id=(String)model.getValueAt(r,0);
        model.MenuItem m = menuDAO.getMenuItemById(id); if(m==null) return;
        int res=JOptionPane.showConfirmDialog(this,"Xóa món ["+m.getName()+"]?","Xác nhận",JOptionPane.YES_NO_OPTION);
        if(res==JOptionPane.YES_OPTION){
            if(menuDAO.deleteMenuItem(id)) {
                refresh();
                JOptionPane.showMessageDialog(this,"Đã xóa: "+m.getName());
            } else {
                alert("Không thể xóa món (có thể đang được dùng trong đơn hàng)");
            }
        }
    }

    private void alert(String msg){JOptionPane.showMessageDialog(this,msg);}
}