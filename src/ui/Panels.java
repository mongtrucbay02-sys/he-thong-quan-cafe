package ui;

import dao.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.*;

// ════════════════════════════════════════════════════════════════════
// TABLE PANEL
// ════════════════════════════════════════════════════════════════════
class TablePanel extends JPanel {
    private final TableDAO tableDAO = new TableDAO();
    private JPanel gridPanel;

    public TablePanel() {
        setLayout(new BorderLayout()); setBackground(UITheme.CONTENT_BG); build();
    }

    private void build() {
        JPanel header = pageHeader("Sơ đồ bàn","Quản lý và theo dõi trạng thái bàn");
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UITheme.CONTENT_BG);
        content.setBorder(new EmptyBorder(0,24,24,24));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        toolbar.setBackground(UITheme.CONTENT_BG);
        JButton btnAdd = UITheme.primaryButton("+ Thêm bàn");
        JButton btnRefresh = UITheme.outlineButton("🔄 Làm mới");

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT,12,8));
        legend.setBackground(UITheme.CONTENT_BG);
        legend.add(badge("Trống", UITheme.SUCCESS));
        legend.add(badge("Có khách", UITheme.DANGER));
        legend.add(badge("Đặt trước", UITheme.WARNING));

        JPanel topRow = new JPanel(new BorderLayout()); topRow.setBackground(UITheme.CONTENT_BG);
        topRow.add(toolbar, BorderLayout.WEST); topRow.add(legend, BorderLayout.EAST);
        toolbar.add(btnAdd); toolbar.add(btnRefresh);

        gridPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 14, 14));
        gridPanel.setBackground(UITheme.CONTENT_BG);
        JScrollPane sp = new JScrollPane(gridPanel);
        sp.setBorder(null); sp.getViewport().setBackground(UITheme.CONTENT_BG);

        content.add(topRow, BorderLayout.NORTH);
        content.add(sp, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            String n = JOptionPane.showInputDialog(this,"Số bàn mới:");
            if(n==null||n.isEmpty()) return;
            int num; try{num=Integer.parseInt(n.trim());}catch(Exception ex){JOptionPane.showMessageDialog(this,"Số không hợp lệ!");return;}
            if(tableDAO.getTableByNumber(num)!=null){JOptionPane.showMessageDialog(this,"Bàn đã tồn tại!");return;}
            String cap = JOptionPane.showInputDialog(this,"Sức chứa (số người):","4");
            if(cap==null) return;
            Table newTable = new Table(num, Integer.parseInt(cap.trim()));
            tableDAO.addTable(newTable);
            refresh();
        });
        btnRefresh.addActionListener(e->refresh());
    }

    public void refresh() {
        gridPanel.removeAll();
        List<Table> tables = tableDAO.getAllTables();
        for (Table t : tables) {
            gridPanel.add(tableCard(t));
        }
        revalidate(); repaint();
    }

    private JPanel tableCard(Table t) {
        Color bg = t.getStatus()==Table.Status.TRONG    ? UITheme.SUCCESS :
                t.getStatus()==Table.Status.CO_KHACH ? UITheme.DANGER  : UITheme.WARNING;

        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE); g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),6,4,4);
                g2.setColor(UITheme.BORDER_COLOR); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(130, 110));
        card.setBorder(new EmptyBorder(10,12,10,12));
        card.setOpaque(false);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lNum = new JLabel("Bàn " + t.getTableNumber(), SwingConstants.CENTER);
        lNum.setFont(new Font("Segoe UI", Font.BOLD, 16)); lNum.setForeground(UITheme.TEXT_PRIMARY);
        lNum.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lCap = new JLabel(t.getCapacity() + " chỗ", SwingConstants.CENTER);
        lCap.setFont(UITheme.FONT_SMALL); lCap.setForeground(UITheme.TEXT_SECONDARY);
        lCap.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lStatus = new JLabel(t.getStatusDisplay(), SwingConstants.CENTER);
        lStatus.setFont(UITheme.FONT_BOLD); lStatus.setForeground(bg);
        lStatus.setAlignmentX(CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(6));
        card.add(lNum); card.add(Box.createVerticalStrut(4));
        card.add(lCap); card.add(Box.createVerticalStrut(4));
        card.add(lStatus);
        if (t.getNote()!=null && !t.getNote().isEmpty()) {
            JLabel ln = new JLabel(t.getNote().length()>14?t.getNote().substring(0,12)+"..":t.getNote(), SwingConstants.CENTER);
            ln.setFont(UITheme.FONT_SMALL); ln.setForeground(UITheme.TEXT_SECONDARY);
            ln.setAlignmentX(CENTER_ALIGNMENT); card.add(ln);
        }

        card.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){ changeTableStatus(t); }
        });
        return card;
    }

    private void changeTableStatus(Table t) {
        String[] opts = {"Trống","Có khách","Đặt trước","Xóa bàn"};
        String sel = (String)JOptionPane.showInputDialog(this,"Bàn "+t.getTableNumber()+" ("+t.getCapacity()+" chỗ)\nChọn trạng thái:","Đổi trạng thái",
                JOptionPane.PLAIN_MESSAGE,null,opts,opts[0]);
        if(sel==null) return;
        switch(sel){
            case "Trống":    t.setStatus(Table.Status.TRONG);     t.setNote(""); tableDAO.updateTable(t); break;
            case "Có khách": t.setStatus(Table.Status.CO_KHACH);  tableDAO.updateTable(t); break;
            case "Đặt trước":
                String note=JOptionPane.showInputDialog(this,"Ghi chú (tên khách/giờ):","");
                t.setStatus(Table.Status.DAT_TRUOC); t.setNote(note==null?"":note);
                tableDAO.updateTable(t);
                break;
            case "Xóa bàn":
                if(t.getStatus()==Table.Status.CO_KHACH){JOptionPane.showMessageDialog(this,"Bàn đang có khách!");return;}
                if(JOptionPane.showConfirmDialog(this,"Xóa bàn "+t.getTableNumber()+"?","Xác nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
                    tableDAO.deleteTable(t.getTableNumber());
                break;
        }
        refresh();
    }

    private JLabel badge(String text, Color color) {
        JLabel l=new JLabel("  "+text+"  "); l.setFont(UITheme.FONT_SMALL);
        l.setForeground(Color.WHITE); l.setBackground(color); l.setOpaque(true);
        l.setBorder(new EmptyBorder(3,6,3,6)); return l;
    }

    static class WrapLayout extends FlowLayout {
        WrapLayout(int align,int h,int v){super(align,h,v);}
        @Override public Dimension preferredLayoutSize(Container target){
            return layoutSize(target, true); }
        @Override public Dimension minimumLayoutSize(Container target){
            return layoutSize(target, false); }
        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized(target.getTreeLock()){
                int w=target.getWidth(); if(w==0) w=Integer.MAX_VALUE;
                int vgap=getVgap(), hgap=getHgap();
                Insets insets=target.getInsets();
                int iw=insets.left+insets.right+hgap*2, ih=insets.top+insets.bottom+vgap*2;
                int rowW=0, rowH=0, totalH=ih;
                for(int i=0;i<target.getComponentCount();i++){
                    Component c=target.getComponent(i); if(!c.isVisible()) continue;
                    Dimension d=preferred?c.getPreferredSize():c.getMinimumSize();
                    if(rowW+d.width+hgap>w-iw && rowW>0){ totalH+=rowH+vgap; rowW=0; rowH=0; }
                    rowW+=d.width+hgap; rowH=Math.max(rowH,d.height);
                }
                totalH+=rowH;
                return new Dimension(w, totalH);
            }
        }
    }

    private JPanel pageHeader(String t,String s){
        JPanel h=new JPanel(new BorderLayout()); h.setBackground(UITheme.HEADER_BG);
        h.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_COLOR),new EmptyBorder(16,24,16,24)));
        JPanel l=new JPanel(new GridLayout(2,1,0,2)); l.setOpaque(false);
        l.add(UITheme.titleLabel(t)); l.add(UITheme.secondaryLabel(s)); h.add(l,BorderLayout.WEST); return h;
    }
}

// ════════════════════════════════════════════════════════════════════
// STAFF PANEL
// ════════════════════════════════════════════════════════════════════
class StaffPanel extends JPanel {
    private final Staff currentStaff;
    private final StaffDAO staffDAO = new StaffDAO();
    private final WorkScheduleDAO scheduleDAO = new WorkScheduleDAO();
    private DefaultTableModel staffModel, scheduleModel;
    private JTable staffTable, scheduleTable;

    public StaffPanel(Staff cs) { this.currentStaff = cs; setLayout(new BorderLayout()); setBackground(UITheme.CONTENT_BG); build(); }

    private void build() {
        JPanel header = ph("Nhân sự & Ca làm việc","Quản lý nhân viên, phân ca và chấm công");
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("👥 Nhân viên", buildStaffTab());
        tabs.addTab("📅 Lịch ca", buildScheduleTab());
        tabs.setBorder(new EmptyBorder(12,24,24,24));
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildStaffTab() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(UITheme.CONTENT_BG);
        JPanel tb = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8)); tb.setBackground(UITheme.CONTENT_BG);
        JButton btnAdd  = UITheme.primaryButton("+ Thêm NV");
        JButton btnEdit = UITheme.successButton("✏ Sửa");
        JButton btnDel  = UITheme.dangerButton("🗑 Xóa/Nghỉ");
        tb.add(btnAdd); tb.add(btnEdit); tb.add(btnDel);

        String[] cols={"Mã","Họ tên","Tài khoản","Chức vụ","SĐT","Lương CB","Trạng thái"};
        staffModel=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        staffTable=new JTable(staffModel); UITheme.styleTable(staffTable);
        JScrollPane sp=new JScrollPane(staffTable); sp.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR,1));

        p.add(tb,BorderLayout.NORTH); p.add(sp,BorderLayout.CENTER);
        btnAdd.addActionListener(e->showStaffForm(null));
        btnEdit.addActionListener(e->{ int r=staffTable.getSelectedRow(); if(r<0){alert("Chọn nhân viên!");return;} showStaffForm((String)staffModel.getValueAt(r,0)); });
        btnDel.addActionListener(e->deleteStaff());
        return p;
    }

    private JPanel buildScheduleTab() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(UITheme.CONTENT_BG);
        JPanel tb = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8)); tb.setBackground(UITheme.CONTENT_BG);
        JButton btnAssign  = UITheme.primaryButton("+ Phân ca");
        JButton btnCheckIn = UITheme.successButton("🟢 Check-in");
        JButton btnCheckOut= UITheme.dangerButton("🔴 Check-out");
        tb.add(btnAssign); tb.add(btnCheckIn); tb.add(btnCheckOut);

        String[] cols={"Mã LS","Nhân viên","Ca","Ngày","Trạng thái"};
        scheduleModel=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        scheduleTable=new JTable(scheduleModel); UITheme.styleTable(scheduleTable);
        JScrollPane sp=new JScrollPane(scheduleTable); sp.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR,1));

        p.add(tb,BorderLayout.NORTH); p.add(sp,BorderLayout.CENTER);
        btnAssign.addActionListener(e->assignShift());
        btnCheckIn.addActionListener(e->checkAttendance(true));
        btnCheckOut.addActionListener(e->checkAttendance(false));
        return p;
    }

    public void refresh() {
        staffModel.setRowCount(0);
        List<Staff> staffList = staffDAO.getAllStaff();
        for(Staff s:staffList)
            staffModel.addRow(new Object[]{s.getId(),s.getName(),s.getUsername(),s.getRoleDisplay(),s.getPhone(),
                    String.format("%,.0fd",s.getBaseSalary()), s.isActive()?"✅ Đang làm":"⛔ Nghỉ"});

        scheduleModel.setRowCount(0);
        List<WorkSchedule> schedules = scheduleDAO.getAllSchedules();
        schedules.sort((a,b)->b.getDate().compareTo(a.getDate()));
        for(WorkSchedule w:schedules)
            scheduleModel.addRow(new Object[]{w.getId(),w.getStaffName(),w.getShift().getName(),w.getDateFormatted(),w.getStatus()});
    }

    private void showStaffForm(String editId) {
        Staff ex = editId!=null ? staffDAO.getStaffById(editId) : null;
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this), ex==null?"Thêm nhân viên":"Sửa nhân viên",true);
        dlg.setSize(420,400); dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel(new GridBagLayout()); p.setBackground(Color.WHITE); p.setBorder(new EmptyBorder(20,24,20,24));
        GridBagConstraints gc=new GridBagConstraints(); gc.fill=GridBagConstraints.HORIZONTAL; gc.insets=new Insets(6,4,6,4); gc.weightx=1;

        JTextField tfName=UITheme.styledField(18), tfUser=UITheme.styledField(12), tfPhone=UITheme.styledField(12), tfSalary=UITheme.styledField(12);
        JPasswordField tfPass=UITheme.styledPassword(12);
        String[] roles={"Quản lý","Nhân viên","Thu ngân","Pha chế","Bếp trưởng"};
        JComboBox<String> cbRole=UITheme.styledCombo(roles);

        if(ex!=null){
            tfName.setText(ex.getName()); tfUser.setText(ex.getUsername()); tfUser.setEnabled(false);
            tfPhone.setText(ex.getPhone()); tfSalary.setText(String.valueOf((int)ex.getBaseSalary()));
            for(int i=0;i<roles.length;i++) if(roles[i].equals(ex.getRoleDisplay())) cbRole.setSelectedIndex(i);
        }

        Object[][] rows={{"Họ tên *",tfName},{"Tài khoản *",tfUser},{"Mật khẩu",tfPass},{"Chức vụ",cbRole},{"SĐT",tfPhone},{"Lương CB (đ)",tfSalary}};
        for(int i=0;i<rows.length;i++){
            gc.gridx=0;gc.gridy=i;gc.weightx=0; JLabel l=new JLabel((String)rows[i][0]); l.setFont(UITheme.FONT_BOLD); p.add(l,gc);
            gc.gridx=1;gc.weightx=1; p.add((Component)rows[i][1],gc);
        }
        JPanel br=new JPanel(new FlowLayout(FlowLayout.RIGHT)); br.setBackground(Color.WHITE);
        JButton ok=UITheme.primaryButton(ex==null?"Thêm":"Lưu"), bx=UITheme.outlineButton("Hủy");
        br.add(bx); br.add(ok);
        gc.gridx=0;gc.gridy=rows.length;gc.gridwidth=2; p.add(br,gc);

        ok.addActionListener(e->{
            if(tfName.getText().trim().isEmpty()){alert("Nhập họ tên!");return;}
            Staff.Role role;
            switch(cbRole.getSelectedIndex()){case 0:role=Staff.Role.QUAN_LY;break;case 2:role=Staff.Role.THU_NGAN;break;case 3:role=Staff.Role.BAR_TENDER;break;case 4:role=Staff.Role.BEP_TRUONG;break;default:role=Staff.Role.NHAN_VIEN;}
            double sal=0; try{sal=Double.parseDouble(tfSalary.getText().trim().replace(",",""));}catch(Exception ignored){}
            if(ex==null){
                String u=tfUser.getText().trim(); if(u.isEmpty()){alert("Nhập tài khoản!");return;}
                if(staffDAO.getStaffByUsername(u)!=null){alert("Tài khoản đã tồn tại!");return;}
                String pwd=new String(tfPass.getPassword()).trim(); if(pwd.isEmpty()){alert("Nhập mật khẩu!");return;}
                // Để StaffDAO sinh mã NVxxx từ database, tránh trùng sau khi restart.
                Staff newStaff = new Staff(null, tfName.getText().trim(), u, pwd, role, tfPhone.getText().trim(), sal);
                if (!staffDAO.addStaff(newStaff)) {
                    alert("Không thể thêm nhân viên!");
                    return;
                }
            } else {
                ex.setName(tfName.getText().trim()); ex.setRole(role); ex.setPhone(tfPhone.getText().trim()); ex.setBaseSalary(sal);
                String pwd=new String(tfPass.getPassword()).trim(); if(!pwd.isEmpty()) ex.setPassword(pwd);
                staffDAO.updateStaff(ex);
            }
            dlg.dispose(); refresh();
        });
        bx.addActionListener(e->dlg.dispose());
        dlg.add(p); dlg.setVisible(true);
    }

    private void deleteStaff(){
        int r=staffTable.getSelectedRow(); if(r<0){alert("Chọn nhân viên!");return;}
        Staff s=staffDAO.getStaffById((String)staffModel.getValueAt(r,0)); if(s==null) return;
        if(s.getRole()==Staff.Role.QUAN_LY){alert("Không xóa được tài khoản quản lý!");return;}
        String[] opts={"Đánh dấu nghỉ việc","Xóa hoàn toàn","Hủy"};
        int res=(int)JOptionPane.showOptionDialog(this,"Chọn hành động cho: "+s.getName(),"Xóa nhân viên",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,opts,opts[0]);
        if(res==0){s.setActive(false);staffDAO.updateStaff(s);refresh();}
        else if(res==1){
            if(!staffDAO.forceDeleteStaff(s.getId())){
                alert("Không thể xóa hoàn toàn. Nhân viên có thể đang được dữ liệu khác tham chiếu.");
                return;
            }
            refresh();
        }
    }

    private void assignShift(){
        List<Staff> active=staffDAO.getAllStaff().stream().filter(Staff::isActive).collect(Collectors.toList());
        String[] names=active.stream().map(s->s.getId()+" - "+s.getName()).toArray(String[]::new);
        String sel=(String)JOptionPane.showInputDialog(this,"Chọn nhân viên:","Phân ca",JOptionPane.PLAIN_MESSAGE,null,names,names[0]);
        if(sel==null) return;
        Staff s=active.get(java.util.Arrays.asList(names).indexOf(sel));
        String[] shifts={"Ca Sáng (06-14)","Ca Chiều (14-20)","Ca Tối (20-24)"};
        String sh=(String)JOptionPane.showInputDialog(this,"Chọn ca:","Phân ca",JOptionPane.PLAIN_MESSAGE,null,shifts,shifts[0]);
        if(sh==null) return;
        Shift shift=sh.startsWith("Ca Sáng")?Shift.CA_SANG:sh.startsWith("Ca Chiều")?Shift.CA_CHIEU:Shift.CA_TOI;
        String dateStr=JOptionPane.showInputDialog(this,"Ngày (dd/MM/yyyy, để trống = hôm nay):");
        LocalDate date=LocalDate.now();
        if(dateStr!=null&&!dateStr.trim().isEmpty()){
            try{date=LocalDate.parse(dateStr.trim(),DateTimeFormatter.ofPattern("dd/MM/yyyy"));}
            catch(Exception ex){alert("Ngày không hợp lệ!");return;}
        }
        WorkSchedule ws = new WorkSchedule(s.getId(), s.getName(), date, shift);
        scheduleDAO.addSchedule(ws);
        JOptionPane.showMessageDialog(this,"✅ Đã phân ca: "+s.getName()+" | "+shift.getName());
        refresh();
    }

    private void checkAttendance(boolean in){
        int r=scheduleTable.getSelectedRow(); if(r<0){alert("Chọn lịch ca!");return;}
        int id = (int) scheduleModel.getValueAt(r,0);
        WorkSchedule ws = scheduleDAO.getScheduleById(id);
        if(ws==null) return;
        if(in){
            if(ws.isCheckedIn()){alert("Đã check-in rồi!");return;}
            ws.checkIn();
            JOptionPane.showMessageDialog(this,"✅ Check-in: "+ws.getStaffName());
        } else {
            if(!ws.isCheckedIn()){alert("Chưa check-in!");return;}
            if(ws.isCheckedOut()){alert("Đã check-out rồi!");return;}
            ws.checkOut();
            JOptionPane.showMessageDialog(this,"✅ Check-out: "+ws.getStaffName());
        }
        scheduleDAO.updateSchedule(ws);
        refresh();
    }

    private void alert(String m){JOptionPane.showMessageDialog(this,m);}
    private JPanel ph(String t,String s){JPanel h=new JPanel(new BorderLayout());h.setBackground(UITheme.HEADER_BG);h.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_COLOR),new EmptyBorder(16,24,16,24)));JPanel l=new JPanel(new GridLayout(2,1,0,2));l.setOpaque(false);l.add(UITheme.titleLabel(t));l.add(UITheme.secondaryLabel(s));h.add(l,BorderLayout.WEST);return h;}
}

// ════════════════════════════════════════════════════════════════════
// INVENTORY PANEL (đã sửa: dùng currentStaff.getId())
// ════════════════════════════════════════════════════════════════════
class InventoryPanel extends JPanel {
    private final Staff currentStaff;
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final FinanceTransactionDAO financeDAO = new FinanceTransactionDAO();
    private DefaultTableModel model;
    private JTable table;

    public InventoryPanel(Staff cs){this.currentStaff=cs;setLayout(new BorderLayout());setBackground(UITheme.CONTENT_BG);build();}

    private void build(){
        JPanel h=ph("Kho nguyên vật liệu","Quản lý tồn kho và công thức món");
        add(h,BorderLayout.NORTH);
        JPanel content=new JPanel(new BorderLayout());content.setBackground(UITheme.CONTENT_BG);content.setBorder(new EmptyBorder(0,24,24,24));
        JPanel tb=new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));tb.setBackground(UITheme.CONTENT_BG);
        JButton btnAdd=UITheme.primaryButton("+ Thêm NVL");
        JButton btnImport=UITheme.successButton("📥 Nhập kho");
        JButton btnRecipe=UITheme.infoButton("🧾 Công thức");
        JButton btnAlert=UITheme.dangerButton("⚠ Cảnh báo kho");
        tb.add(btnAdd);tb.add(btnImport);tb.add(btnRecipe);tb.add(btnAlert);

        String[] cols={"Mã","Tên NVL","Đơn vị","Tồn kho","Tối thiểu","Giá nhập/ĐVT","Tình trạng"};
        model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model);UITheme.styleTable(table);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);

        JScrollPane sp=new JScrollPane(table);sp.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR,1));
        content.add(tb,BorderLayout.NORTH);content.add(sp,BorderLayout.CENTER);
        add(content,BorderLayout.CENTER);

        btnAdd.addActionListener(e->showIngredientForm(null));
        btnImport.addActionListener(e->importStock());
        btnRecipe.addActionListener(e->showRecipe());
        btnAlert.addActionListener(e->showAlerts());
        table.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2){int r=table.getSelectedRow();if(r>=0)showIngredientForm((String)model.getValueAt(r,0));}}});
    }

    public void refresh(){
        model.setRowCount(0);
        List<Ingredient> ingredients = ingredientDAO.getAllIngredients();
        for(Ingredient i:ingredients){
            String status=i.isOutOfStock()?"⛔ Hết kho":i.isLowStock()?"⚠ Sắp hết":"✅ Đủ hàng";
            model.addRow(new Object[]{i.getId(),i.getName(),i.getUnit(),
                    String.format("%.2f",i.getStockQty()),String.format("%.2f",i.getMinStockQty()),
                    String.format("%,.0fd",i.getPricePerUnit()),status});
        }
    }

    private void showIngredientForm(String id){
        Ingredient ex=id!=null?ingredientDAO.getIngredientById(id):null;
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),ex==null?"Thêm NVL":"Sửa NVL",true);
        dlg.setSize(380,340);dlg.setLocationRelativeTo(this);
        JPanel p=new JPanel(new GridBagLayout());p.setBackground(Color.WHITE);p.setBorder(new EmptyBorder(20,24,20,24));
        GridBagConstraints gc=new GridBagConstraints();gc.fill=GridBagConstraints.HORIZONTAL;gc.insets=new Insets(6,4,6,4);gc.weightx=1;
        JTextField tfId=UITheme.styledField(8),tfName=UITheme.styledField(16),tfUnit=UITheme.styledField(8),tfStock=UITheme.styledField(8),tfMin=UITheme.styledField(8),tfPrice=UITheme.styledField(10);
        if(ex!=null){tfId.setText(ex.getId());tfId.setEnabled(false);tfName.setText(ex.getName());tfUnit.setText(ex.getUnit());tfStock.setText(String.valueOf(ex.getStockQty()));tfMin.setText(String.valueOf(ex.getMinStockQty()));tfPrice.setText(String.valueOf((int)ex.getPricePerUnit()));}
        Object[][] rows={{"Mã NVL *",tfId},{"Tên NVL *",tfName},{"Đơn vị *",tfUnit},{"Tồn kho",tfStock},{"Tối thiểu",tfMin},{"Giá nhập/ĐVT",tfPrice}};
        for(int i=0;i<rows.length;i++){gc.gridx=0;gc.gridy=i;gc.weightx=0;JLabel l=new JLabel((String)rows[i][0]);l.setFont(UITheme.FONT_BOLD);p.add(l,gc);gc.gridx=1;gc.weightx=1;p.add((Component)rows[i][1],gc);}
        JPanel br=new JPanel(new FlowLayout(FlowLayout.RIGHT));br.setBackground(Color.WHITE);
        JButton ok=UITheme.primaryButton(ex==null?"Thêm":"Lưu"),bx=UITheme.outlineButton("Hủy");
        br.add(bx);br.add(ok);gc.gridx=0;gc.gridy=rows.length;gc.gridwidth=2;p.add(br,gc);
        ok.addActionListener(e->{
            if(tfName.getText().trim().isEmpty()||tfUnit.getText().trim().isEmpty()){JOptionPane.showMessageDialog(dlg,"Điền đầy đủ thông tin!");return;}
            try{
                double stock=Double.parseDouble(tfStock.getText().trim()),min=Double.parseDouble(tfMin.getText().trim()),price=Double.parseDouble(tfPrice.getText().trim().replace(",",""));
                if(ex==null){String nid=tfId.getText().trim().toUpperCase();if(nid.isEmpty()||ingredientDAO.getIngredientById(nid)!=null){JOptionPane.showMessageDialog(dlg,"Mã đã tồn tại hoặc rỗng!");return;}
                    ingredientDAO.addIngredient(new Ingredient(nid,tfName.getText().trim(),tfUnit.getText().trim(),stock,min,price));}
                else{ex.setName(tfName.getText().trim());ex.setUnit(tfUnit.getText().trim());ex.setMinStockQty(min);ex.setPricePerUnit(price); ingredientDAO.updateIngredient(ex);}
                dlg.dispose();refresh();
            }catch(Exception ex2){JOptionPane.showMessageDialog(dlg,"Số liệu không hợp lệ!");}
        });
        bx.addActionListener(e->dlg.dispose());dlg.add(p);dlg.setVisible(true);
    }

    private void importStock(){
        int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Chọn nguyên liệu cần nhập!");return;}
        Ingredient ing=ingredientDAO.getIngredientById((String)model.getValueAt(r,0));if(ing==null)return;
        String qs=JOptionPane.showInputDialog(this,"Nhập số lượng ("+ing.getUnit()+") cho: "+ing.getName()+"\nTồn hiện tại: "+String.format("%.2f",ing.getStockQty()));
        if(qs==null||qs.trim().isEmpty())return;
        try{double qty=Double.parseDouble(qs.trim());String ps=JOptionPane.showInputDialog(this,"Giá nhập (đ/"+ing.getUnit()+"):",String.valueOf((int)ing.getPricePerUnit()));if(ps==null)return;double price=Double.parseDouble(ps.trim().replace(",",""));
            ing.addStock(qty);ing.setPricePerUnit(price);
            ingredientDAO.updateIngredient(ing);
            // ⭐ SỬA: dùng currentStaff.getId() thay vì getName()
            FinanceTransaction tx = new FinanceTransaction(FinanceTransaction.Type.CHI, FinanceTransaction.Category.NGUYEN_LIEU, qty*price,
                    "Nhập "+String.format("%.2f",qty)+" "+ing.getUnit()+" "+ing.getName(), currentStaff.getId());
            financeDAO.addTransaction(tx);
            JOptionPane.showMessageDialog(this,"✅ Đã nhập: "+String.format("%.2f",qty)+" "+ing.getUnit()+" "+ing.getName());refresh();
        }catch(Exception e){JOptionPane.showMessageDialog(this,"Số liệu không hợp lệ!");}
    }

    private void showRecipe(){
        String mid=JOptionPane.showInputDialog(this,"Nhập mã món để xem công thức (vd: CF01):");
        if(mid==null||mid.trim().isEmpty())return;
        MenuItemDAO menuDAO = new MenuItemDAO();
        model.MenuItem item=menuDAO.getMenuItemById(mid.trim().toUpperCase());
        if(item==null){JOptionPane.showMessageDialog(this,"Không tìm thấy món!");return;}
        List<RecipeItem> recipe=recipeDAO.getRecipesByMenuItem(item.getId());
        if(recipe.isEmpty()){JOptionPane.showMessageDialog(this,"Món này chưa có công thức!");return;}
        StringBuilder sb=new StringBuilder("Công thức: ").append(item.getName()).append("  (Giá bán: ").append(String.format("%,.0fd",item.getPrice())).append(")\n");
        sb.append("──────────────────────────────────────────\n");
        double cost=0;
        for(RecipeItem ri:recipe){Ingredient ing=ingredientDAO.getIngredientById(ri.getIngredientId());if(ing!=null){sb.append(String.format("  %-22s  %8.4f %-6s  (≈%,.0fd)%n",ing.getName(),ri.getQuantityNeeded(),ing.getUnit(),ri.getQuantityNeeded()*ing.getPricePerUnit()));cost+=ri.getQuantityNeeded()*ing.getPricePerUnit();}}
        sb.append("──────────────────────────────────────────\n");
        sb.append(String.format("Giá vốn: %,.0fd  |  Lãi gộp: %,.0fd  (%.1f%%)\n",cost,item.getPrice()-cost,(item.getPrice()-cost)/item.getPrice()*100));
        JTextArea ta=new JTextArea(sb.toString());ta.setEditable(false);ta.setFont(new Font("Monospaced",Font.PLAIN,13));
        JOptionPane.showMessageDialog(this,new JScrollPane(ta),"Công thức - "+item.getName(),JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAlerts(){
        List<Ingredient> issues=ingredientDAO.getAllIngredients().stream().filter(i->i.isLowStock()||i.isOutOfStock()).collect(Collectors.toList());
        if(issues.isEmpty()){JOptionPane.showMessageDialog(this,"✅ Tất cả nguyên liệu đủ hàng!","Tình trạng kho",JOptionPane.INFORMATION_MESSAGE);return;}
        StringBuilder sb=new StringBuilder("CẢNH BÁO TỒN KHO:\n\n");
        for(Ingredient i:issues) sb.append(String.format("  %-24s Còn: %7.2f %-5s %s%n",i.getName(),i.getStockQty(),i.getUnit(),i.isOutOfStock()?"⛔ HẾT":"⚠ SẮP HẾT"));
        JTextArea ta=new JTextArea(sb.toString());ta.setEditable(false);ta.setFont(new Font("Monospaced",Font.PLAIN,13));
        JOptionPane.showMessageDialog(this,new JScrollPane(ta),"Cảnh báo kho",JOptionPane.WARNING_MESSAGE);
    }

    private JPanel ph(String t,String s){JPanel h=new JPanel(new BorderLayout());h.setBackground(UITheme.HEADER_BG);h.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_COLOR),new EmptyBorder(16,24,16,24)));JPanel l=new JPanel(new GridLayout(2,1,0,2));l.setOpaque(false);l.add(UITheme.titleLabel(t));l.add(UITheme.secondaryLabel(s));h.add(l,BorderLayout.WEST);return h;}
}

// ════════════════════════════════════════════════════════════════════
// FINANCE PANEL (đã sửa: dùng cs.getId())
// ════════════════════════════════════════════════════════════════════
class FinancePanel extends JPanel {
    private final Staff cs;
    private final FinanceTransactionDAO financeDAO = new FinanceTransactionDAO();
    private DefaultTableModel model;
    private JLabel lblThu,lblChi,lblProfit;

    public FinancePanel(Staff cs){this.cs=cs;setLayout(new BorderLayout());setBackground(UITheme.CONTENT_BG);build();}

    private void build(){
        JPanel h=ph("Tài chính Thu Chi","Theo dõi toàn bộ thu chi và lợi nhuận");
        add(h,BorderLayout.NORTH);

        JPanel content=new JPanel(new BorderLayout(0,0));content.setBackground(UITheme.CONTENT_BG);content.setBorder(new EmptyBorder(0,24,24,24));

        // Stats row
        JPanel stats=new JPanel(new GridLayout(1,3,14,0));stats.setBackground(UITheme.CONTENT_BG);stats.setBorder(new EmptyBorder(16,0,16,0));
        lblThu=bigStat("Tổng thu","0","#27AE60");
        lblChi=bigStat("Tổng chi","0","#E74C3C");
        lblProfit=bigStat("Lợi nhuận","0","#2980B9");
        stats.add(wrapStat(lblThu,"Tổng thu",UITheme.SUCCESS));
        stats.add(wrapStat(lblChi,"Tổng chi",UITheme.DANGER));
        stats.add(wrapStat(lblProfit,"Lợi nhuận ròng",UITheme.INFO));

        // Toolbar
        JPanel tb=new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));tb.setBackground(UITheme.CONTENT_BG);
        JButton btnAddEx=UITheme.dangerButton("+ Ghi chi phí");
        JButton btnAddIn=UITheme.successButton("+ Ghi thu nhập");
        tb.add(btnAddEx);tb.add(btnAddIn);

        // Table
        String[] cols={"Mã GD","Thời gian","Loại","Danh mục","Ghi chú","Số tiền","Người tạo"};
        model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);UITheme.styleTable(table);
        table.getColumnModel().getColumn(4).setPreferredWidth(180);
        JScrollPane sp=new JScrollPane(table);sp.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR,1));

        JPanel top=new JPanel(new BorderLayout());top.setBackground(UITheme.CONTENT_BG);
        top.add(stats,BorderLayout.NORTH);top.add(tb,BorderLayout.SOUTH);
        content.add(top,BorderLayout.NORTH);content.add(sp,BorderLayout.CENTER);
        add(content,BorderLayout.CENTER);

        btnAddEx.addActionListener(e->addTransaction(FinanceTransaction.Type.CHI));
        btnAddIn.addActionListener(e->addTransaction(FinanceTransaction.Type.THU));
    }

    public void refresh(){
        model.setRowCount(0);
        double thu=0,chi=0;
        List<FinanceTransaction> transactions = financeDAO.getAllTransactions();
        for(FinanceTransaction t:transactions){
            String typeStr=t.getType()==FinanceTransaction.Type.THU?"📈 THU":"📉 CHI";
            String amt=(t.getType()==FinanceTransaction.Type.THU?"+":"-")+String.format("%,.0fd",t.getAmount());
            model.addRow(new Object[]{t.getTxId(),t.getCreatedAtFormatted(),typeStr,t.getCategory().getName(),t.getNote(),amt,t.getCreatedBy()});
            if(t.getType()==FinanceTransaction.Type.THU) thu+=t.getAmount(); else chi+=t.getAmount();
        }
        lblThu.setText(String.format("%,.0fd",thu));
        lblChi.setText(String.format("%,.0fd",chi));
        lblProfit.setText(String.format("%,.0fd",thu-chi));
    }

    private void addTransaction(FinanceTransaction.Type type){
        FinanceTransaction.Category[] cats=type==FinanceTransaction.Type.CHI?
                new FinanceTransaction.Category[]{FinanceTransaction.Category.NGUYEN_LIEU,FinanceTransaction.Category.TIEN_LUONG,FinanceTransaction.Category.TIEN_THUE,FinanceTransaction.Category.DIEN_NUOC,FinanceTransaction.Category.THIET_BI,FinanceTransaction.Category.MARKETING,FinanceTransaction.Category.CHI_KHAC}:
                new FinanceTransaction.Category[]{FinanceTransaction.Category.BAN_HANG,FinanceTransaction.Category.THU_KHAC};
        String[] catNames=java.util.Arrays.stream(cats).map(FinanceTransaction.Category::getName).toArray(String[]::new);
        JComboBox<String> cbCat=UITheme.styledCombo(catNames);
        JTextField tfAmt=UITheme.styledField(12),tfNote=UITheme.styledField(20);
        JPanel p=new JPanel(new GridLayout(3,2,8,8));p.setBackground(Color.WHITE);
        p.add(new JLabel("Danh mục:"));p.add(cbCat);
        p.add(new JLabel("Số tiền (đ):"));p.add(tfAmt);
        p.add(new JLabel("Ghi chú:"));p.add(tfNote);
        int r=JOptionPane.showConfirmDialog(this,p,type==FinanceTransaction.Type.CHI?"Ghi chi phí":"Ghi thu nhập",JOptionPane.OK_CANCEL_OPTION);
        if(r!=JOptionPane.OK_OPTION)return;
        try{double amt=Double.parseDouble(tfAmt.getText().trim().replace(",",""));
            // ⭐ SỬA: dùng cs.getId() thay vì cs.getName()
            FinanceTransaction tx = new FinanceTransaction(type,cats[cbCat.getSelectedIndex()],amt,tfNote.getText().trim(),cs.getId());
            financeDAO.addTransaction(tx);
            refresh();
        }catch(Exception e){JOptionPane.showMessageDialog(this,"Số tiền không hợp lệ!");}
    }

    private JLabel bigStat(String t,String v,String c){JLabel l=new JLabel(v);l.setFont(new Font("Segoe UI",Font.BOLD,22));return l;}
    private JPanel wrapStat(JLabel l,String title,Color c){
        JPanel p=new JPanel(new BorderLayout(0,6));p.setBackground(UITheme.CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR,1,true),new EmptyBorder(14,18,14,18)));
        JPanel strip=new JPanel();strip.setBackground(c);strip.setPreferredSize(new Dimension(0,4));
        JLabel tl=new JLabel(title);tl.setFont(UITheme.FONT_SMALL);tl.setForeground(UITheme.TEXT_SECONDARY);
        l.setForeground(c);
        JPanel cnt=new JPanel(new GridLayout(2,1,0,4));cnt.setBackground(UITheme.CARD_BG);cnt.setBorder(new EmptyBorder(6,0,0,0));
        cnt.add(l);cnt.add(tl);p.add(strip,BorderLayout.NORTH);p.add(cnt,BorderLayout.CENTER);return p;
    }
    private JPanel ph(String t,String s){JPanel h=new JPanel(new BorderLayout());h.setBackground(UITheme.HEADER_BG);h.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_COLOR),new EmptyBorder(16,24,16,24)));JPanel l=new JPanel(new GridLayout(2,1,0,2));l.setOpaque(false);l.add(UITheme.titleLabel(t));l.add(UITheme.secondaryLabel(s));h.add(l,BorderLayout.WEST);return h;}
}

// ════════════════════════════════════════════════════════════════════
// REPORT PANEL
// ════════════════════════════════════════════════════════════════════
class ReportPanel extends JPanel {
    private final OrderDAO orderDAO = new OrderDAO();
    private final FinanceTransactionDAO financeDAO = new FinanceTransactionDAO();
    private final MenuItemDAO menuDAO = new MenuItemDAO();
    private JTextArea reportArea;

    public ReportPanel(){setLayout(new BorderLayout());setBackground(UITheme.CONTENT_BG);build();}

    private void build(){
        JPanel h=ph("Báo cáo kinh doanh","Thống kê và phân tích hiệu quả hoạt động");
        add(h,BorderLayout.NORTH);
        JPanel content=new JPanel(new BorderLayout(0,0));content.setBackground(UITheme.CONTENT_BG);content.setBorder(new EmptyBorder(0,24,24,24));
        JPanel tb=new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));tb.setBackground(UITheme.CONTENT_BG);
        JButton b1=UITheme.primaryButton("📅 Hôm nay");
        JButton b2=UITheme.infoButton("📊 Tổng hợp");
        JButton b3=UITheme.successButton("🏆 Top món");
        JButton b4=UITheme.outlineButton("👤 NV hiệu suất");
        JButton b5=UITheme.outlineButton("💰 Tài chính");
        tb.add(b1);tb.add(b2);tb.add(b3);tb.add(b4);tb.add(b5);

        reportArea=new JTextArea();reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced",Font.PLAIN,13));
        reportArea.setMargin(new Insets(16,18,16,18));
        JScrollPane sp=new JScrollPane(reportArea);sp.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR,1));
        content.add(tb,BorderLayout.NORTH);content.add(sp,BorderLayout.CENTER);
        add(content,BorderLayout.CENTER);

        b1.addActionListener(e->reportToday());
        b2.addActionListener(e->reportSummary());
        b3.addActionListener(e->reportTopItems());
        b4.addActionListener(e->reportStaff());
        b5.addActionListener(e->reportFinance());
    }

    public void refresh(){ reportSummary(); }

    private void reportToday(){
        StringBuilder sb=new StringBuilder();
        LocalDate today=LocalDate.now();
        sb.append("══════════════════════════════════════════════════════\n");
        sb.append("  DOANH THU HÔM NAY - ").append(today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        sb.append("══════════════════════════════════════════════════════\n\n");
        List<Order> allOrders = orderDAO.getAllOrders();
        List<Order> paid=allOrders.stream().filter(o->o.getStatus()==Order.Status.DA_THANH_TOAN&&o.getCreatedAt().toLocalDate().equals(today)).collect(Collectors.toList());
        if(paid.isEmpty()){sb.append("  Chưa có đơn thanh toán hôm nay.\n");}
        else{
            for(Shift sh:Shift.values()){long cnt=paid.stream().filter(o->o.getShift()==sh).count();double rev=paid.stream().filter(o->o.getShift()==sh).mapToDouble(Order::getTotal).sum();if(cnt>0)sb.append(String.format("  %-14s: %3d đơn   %,15.0fd%n",sh.getName(),cnt,rev));}
            sb.append("\n");
            double total=paid.stream().mapToDouble(Order::getTotal).sum();
            sb.append(String.format("  Số đơn hoàn thành : %d%n",paid.size()));
            sb.append(String.format("  Trung bình / đơn  : %,.0fd%n",total/paid.size()));
            sb.append(String.format("  TỔNG DOANH THU    : %,.0fd%n",total));
            sb.append("\n  Chi tiết:\n");
            sb.append(String.format("  %-10s %-6s %-12s %-14s %12s%n","Mã ĐH","Bàn","Ca","Giờ","Tổng tiền"));
            sb.append("  "+"-".repeat(58)+"\n");
            paid.forEach(o->sb.append(String.format("  %-10s Bàn%-3d %-12s %-14s %,10.0fd%n",o.getOrderId(),o.getTableNumber(),o.getShift().getName(),o.getCreatedAtFormatted(),o.getTotal())));
        }
        reportArea.setText(sb.toString());
    }

    private void reportSummary(){
        StringBuilder sb=new StringBuilder();
        sb.append("══════════════════════════════════════════════════════\n");
        sb.append("  BÁO CÁO TỔNG HỢP KINH DOANH\n");
        sb.append("══════════════════════════════════════════════════════\n\n");
        List<Order> allOrders = orderDAO.getAllOrders();
        long paid=allOrders.stream().filter(o->o.getStatus()==Order.Status.DA_THANH_TOAN).count();
        long active=allOrders.stream().filter(o->o.getStatus()==Order.Status.DANG_PHUC_VU).count();
        long canceled=allOrders.stream().filter(o->o.getStatus()==Order.Status.HUY).count();
        sb.append("  ► TÌNH HÌNH ORDER:\n");
        sb.append(String.format("  Tổng order: %d  |  Đã TT: %d  |  Đang PV: %d  |  Đã hủy: %d%n%n",allOrders.size(),paid,active,canceled));
        sb.append("  ► DOANH THU THEO CA:\n");
        for(Shift sh:Shift.values()){long c=allOrders.stream().filter(o->o.getStatus()==Order.Status.DA_THANH_TOAN&&o.getShift()==sh).count();double r=allOrders.stream().filter(o->o.getStatus()==Order.Status.DA_THANH_TOAN&&o.getShift()==sh).mapToDouble(Order::getTotal).sum();sb.append(String.format("  %-14s: %3d đơn  %,15.0fd%n",sh.getName(),c,r));}
        List<FinanceTransaction> transactions = financeDAO.getAllTransactions();
        double thu=transactions.stream().filter(t->t.getType()==FinanceTransaction.Type.THU).mapToDouble(FinanceTransaction::getAmount).sum();
        double chi=transactions.stream().filter(t->t.getType()==FinanceTransaction.Type.CHI).mapToDouble(FinanceTransaction::getAmount).sum();
        sb.append(String.format("%n  ► TÀI CHÍNH:%n  Tổng thu: %,.0fd  |  Tổng chi: %,.0fd  |  Lợi nhuận: %,.0fd%n",thu,chi,thu-chi));
        if(thu>0) sb.append(String.format("  Biên lợi nhuận: %.1f%%%n",( thu-chi)/thu*100));
        reportArea.setText(sb.toString());
    }

    private void reportTopItems(){
        StringBuilder sb=new StringBuilder();
        sb.append("══════════════════════════════════════════════════════\n");
        sb.append("  TOP MÓN BÁN CHẠY NHẤT\n");
        sb.append("══════════════════════════════════════════════════════\n\n");
        Map<String,long[]> stats=new LinkedHashMap<>();Map<String,String> names=new HashMap<>();
        List<Order> allOrders = orderDAO.getAllOrders();
        for(Order o:allOrders){if(o.getStatus()!=Order.Status.DA_THANH_TOAN)continue;for(OrderItem oi:o.getItems()){String id=oi.getMenuItem().getId();stats.computeIfAbsent(id,k->new long[]{0,0});stats.get(id)[0]+=oi.getQuantity();stats.get(id)[1]+=(long)oi.getSubtotal();names.put(id,oi.getMenuItem().getName());}}
        if(stats.isEmpty()){sb.append("  Chưa có dữ liệu bán hàng.\n");}
        else{
            List<Map.Entry<String,long[]>> sorted=new ArrayList<>(stats.entrySet());sorted.sort((a,b)->Long.compare(b.getValue()[0],a.getValue()[0]));
            sb.append(String.format("  %-4s %-6s %-28s %8s %16s%n","#","Mã","Tên món","SL bán","Doanh thu"));
            sb.append("  "+"-".repeat(66)+"\n");
            int rank=1;for(Map.Entry<String,long[]> e:sorted){sb.append(String.format("  %-4d %-6s %-28s %8d %,13.0fd%n",rank++,e.getKey(),names.get(e.getKey()),e.getValue()[0],(double)e.getValue()[1]));if(rank>10)break;}
        }
        reportArea.setText(sb.toString());
    }

    private void reportStaff(){
        StringBuilder sb=new StringBuilder();
        sb.append("══════════════════════════════════════════════════════\n");
        sb.append("  HIỆU SUẤT NHÂN VIÊN\n");
        sb.append("══════════════════════════════════════════════════════\n\n");
        Map<String,Double> rev=new LinkedHashMap<>();Map<String,Integer> cnt=new LinkedHashMap<>();
        List<Order> allOrders = orderDAO.getAllOrders();
        for(Order o:allOrders){if(o.getStatus()!=Order.Status.DA_THANH_TOAN)continue;rev.merge(o.getStaffName(),o.getTotal(),Double::sum);cnt.merge(o.getStaffName(),1,Integer::sum);}
        if(rev.isEmpty()){sb.append("  Chưa có dữ liệu.\n");}
        else{sb.append(String.format("  %-24s %9s %18s %15s%n","Nhân viên","Số đơn","Doanh thu","TB/đơn"));sb.append("  "+"-".repeat(70)+"\n");rev.entrySet().stream().sorted((a,b)->Double.compare(b.getValue(),a.getValue())).forEach(e->{int c=cnt.get(e.getKey());sb.append(String.format("  %-24s %9d %,15.0fd %,12.0fd%n",e.getKey(),c,e.getValue(),e.getValue()/c));});}
        reportArea.setText(sb.toString());
    }

    private void reportFinance(){
        StringBuilder sb=new StringBuilder();
        sb.append("══════════════════════════════════════════════════════\n");
        sb.append("  TỔNG QUAN TÀI CHÍNH\n");
        sb.append("══════════════════════════════════════════════════════\n\n");
        Map<FinanceTransaction.Category,Double> thuMap=new LinkedHashMap<>(),chiMap=new LinkedHashMap<>();
        List<FinanceTransaction> transactions = financeDAO.getAllTransactions();
        transactions.forEach(t->{if(t.getType()==FinanceTransaction.Type.THU)thuMap.merge(t.getCategory(),t.getAmount(),Double::sum);else chiMap.merge(t.getCategory(),t.getAmount(),Double::sum);});
        sb.append("  CÁC KHOẢN THU:\n");thuMap.forEach((k,v)->sb.append(String.format("    %-28s %,15.0fd%n",k.getName(),v)));
        double thu=thuMap.values().stream().mapToDouble(d->d).sum();
        sb.append(String.format("  Tổng thu: %,.0fd%n%n",thu));
        sb.append("  CÁC KHOẢN CHI:\n");chiMap.forEach((k,v)->sb.append(String.format("    %-28s %,15.0fd%n",k.getName(),v)));
        double chi=chiMap.values().stream().mapToDouble(d->d).sum();
        double profit=thu-chi;
        sb.append(String.format("  Tổng chi: %,.0fd%n%n",chi));
        sb.append(String.format("══════════════════════════════════════════════════════%n  LỢI NHUẬN RÒNG: %,.0fd%n",profit));
        if(thu>0) sb.append(String.format("  Biên LN: %.1f%%%n",profit/thu*100));
        reportArea.setText(sb.toString());
    }

    private JPanel ph(String t,String s){JPanel h=new JPanel(new BorderLayout());h.setBackground(UITheme.HEADER_BG);h.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_COLOR),new EmptyBorder(16,24,16,24)));JPanel l=new JPanel(new GridLayout(2,1,0,2));l.setOpaque(false);l.add(UITheme.titleLabel(t));l.add(UITheme.secondaryLabel(s));h.add(l,BorderLayout.WEST);return h;}
}