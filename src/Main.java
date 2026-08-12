import model.Staff;
import service.*;
import util.ConsoleHelper;

public class Main {

    static Staff            currentStaff;
    static MenuService      menuSvc  = new MenuService();
    static TableService     tableSvc = new TableService();
    static OrderService     orderSvc = new OrderService();
    static BillService      billSvc  = new BillService();
    static InventoryService invSvc   = new InventoryService();
    static FinanceService   finSvc   = new FinanceService();
    static StaffService     staffSvc = new StaffService();
    static ReportService    repSvc   = new ReportService();

    public static void main(String[] args) {
        banner();
        currentStaff = staffSvc.login();
        if (currentStaff == null) {
            System.out.println("  Đăng nhập thất bại. Thoát chương trình."); return;
        }
        ConsoleHelper.pressEnter();
        while (true) {
            if (currentStaff.getRole() == Staff.Role.QUAN_LY) managerMenu();
            else staffMenu();
        }
    }

    // ════════════════════════════════════════════════════════
    //  MENU QUẢN LÝ
    // ════════════════════════════════════════════════════════
    static void managerMenu() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("HỆ THỐNG QUẢN LÝ QUÁN CAFE  ☕");
        System.out.printf("  %sXin chào, %s  [%s]%s%n%n",
                ConsoleHelper.GREEN+ConsoleHelper.BOLD,
                currentStaff.getName(), currentStaff.getRoleDisplay(), ConsoleHelper.RESET);
        ConsoleHelper.boxTop();
        ConsoleHelper.boxTitle("            MENU CHÍNH - QUẢN LÝ");
        ConsoleHelper.boxDivider();
        ConsoleHelper.boxItem(1, "  Quan ly ban hang & Order");
        ConsoleHelper.boxItem(2, "  Quan ly nhan su & Ca lam viec");
        ConsoleHelper.boxItem(3, "  Quan ly thuc don theo ca");
        ConsoleHelper.boxItem(4, "  Quan ly kho nguyen vat lieu");
        ConsoleHelper.boxItem(5, "  Quan ly tai chinh thu chi");
        ConsoleHelper.boxItem(6, "  Bao cao kinh doanh");
        ConsoleHelper.boxItem(7, "  Quan ly ban");
        ConsoleHelper.boxDivider();
        ConsoleHelper.boxItem(0, "  Dang xuat");
        ConsoleHelper.boxBottom();

        switch (ConsoleHelper.readInt("\n  Chon: ")) {
            case 1: orderMenu();     break;
            case 2: staffMenu2();    break;
            case 3: menuMgmt();      break;
            case 4: inventoryMenu(); break;
            case 5: financeMenu();   break;
            case 6: reportMenu();    break;
            case 7: tableMenu();     break;
            case 0:
                currentStaff = staffSvc.login();
                if (currentStaff == null) { System.out.println("  Tam biet!"); System.exit(0); }
                break;
            default:
                ConsoleHelper.printError("Lua chon khong hop le!");
                ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  MENU NHÂN VIÊN
    // ════════════════════════════════════════════════════════
    static void staffMenu() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("HE THONG QUAN LY QUAN CAFE  ☕");
        System.out.printf("  %sXin chao, %s  [%s]%s%n%n",
                ConsoleHelper.GREEN+ConsoleHelper.BOLD,
                currentStaff.getName(), currentStaff.getRoleDisplay(), ConsoleHelper.RESET);
        ConsoleHelper.boxTop();
        ConsoleHelper.boxTitle("            MENU NHAN VIEN");
        ConsoleHelper.boxDivider();
        ConsoleHelper.boxItem(1, "Tao order moi");
        ConsoleHelper.boxItem(2, "Them mon vao order");
        ConsoleHelper.boxItem(3, "Xem order dang phuc vu");
        ConsoleHelper.boxItem(4, "Xem chi tiet order");
        ConsoleHelper.boxItem(5, "Thanh toan");
        ConsoleHelper.boxItem(6, "Xem thuc don ca nay");
        ConsoleHelper.boxItem(7, "Xem so do ban");
        ConsoleHelper.boxItem(8, "Cham cong (vao / ra ca)");
        ConsoleHelper.boxDivider();
        ConsoleHelper.boxItem(0, "Dang xuat");
        ConsoleHelper.boxBottom();

        ConsoleHelper.clearScreen();
        switch (ConsoleHelper.readInt("\n  Chon: ")) {
            case 1: orderSvc.createOrder(currentStaff.getName());           ConsoleHelper.pressEnter(); break;
            case 2: orderSvc.addItemToExistingOrder(currentStaff.getName());ConsoleHelper.pressEnter(); break;
            case 3: orderSvc.viewActiveOrders();                            ConsoleHelper.pressEnter(); break;
            case 4: orderSvc.viewOrderDetail();                             ConsoleHelper.pressEnter(); break;
            case 5: billSvc.checkout();                                     ConsoleHelper.pressEnter(); break;
            case 6: menuSvc.showMenuByShift(model.Shift.getCurrentShift()); ConsoleHelper.pressEnter(); break;
            case 7: tableSvc.showTables();                                  ConsoleHelper.pressEnter(); break;
            case 8: attendanceMenu(); break;
            case 0:
                currentStaff = staffSvc.login();
                if (currentStaff == null) { System.out.println("  Tam biet!"); System.exit(0); }
                break;
            default:
                ConsoleHelper.printError("Khong hop le!");
                ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  ORDER MENU
    // ════════════════════════════════════════════════════════
    static void orderMenu() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("QUAN LY BAN HANG & ORDER");
            ConsoleHelper.boxTop();
            ConsoleHelper.boxItem(1, "Tao order moi");
            ConsoleHelper.boxItem(2, "Them mon vao order hien co");
            ConsoleHelper.boxItem(3, "Xoa mon khoi order");
            ConsoleHelper.boxItem(4, "Xem order dang phuc vu");
            ConsoleHelper.boxItem(5, "Lich su tat ca order");
            ConsoleHelper.boxItem(6, "Xem chi tiet order");
            ConsoleHelper.boxItem(7, "Huy order");
            ConsoleHelper.boxItem(8, "Thanh toan");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(0, "Quay lai");
            ConsoleHelper.boxBottom();
            ConsoleHelper.clearScreen();
            switch (ConsoleHelper.readInt("\n  Chon: ")) {
                case 1: orderSvc.createOrder(currentStaff.getName());        break;
                case 2: orderSvc.addItemToExistingOrder(currentStaff.getName()); break;
                case 3: orderSvc.removeItemFromOrder();                      break;
                case 4: orderSvc.viewActiveOrders();                         break;
                case 5: orderSvc.viewAllOrders();                            break;
                case 6: orderSvc.viewOrderDetail();                          break;
                case 7: orderSvc.cancelOrder();                              break;
                case 8: billSvc.checkout();                                  break;
                case 0: return;
                default: ConsoleHelper.printError("Khong hop le!");
            }
            ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  STAFF MENU (QUAN LY)
    // ════════════════════════════════════════════════════════
    static void staffMenu2() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("QUAN LY NHAN SU & CA LAM VIEC");
            ConsoleHelper.boxTop();
            ConsoleHelper.boxTitle("  NHAN VIEN");
            ConsoleHelper.boxItem(1, "Danh sach nhan vien");
            ConsoleHelper.boxItem(2, "Them nhan vien moi");
            ConsoleHelper.boxItem(3, "Sua thong tin nhan vien");
            ConsoleHelper.boxItem(4, "Xoa / Nghi viec");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxTitle("  LICH CA");
            ConsoleHelper.boxItem(5, "Lich ca hom nay");
            ConsoleHelper.boxItem(6, "Tat ca lich ca");
            ConsoleHelper.boxItem(7, "Phan ca cho nhan vien");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxTitle("  CHAM CONG");
            ConsoleHelper.boxItem(8, "Check-in (vao ca)");
            ConsoleHelper.boxItem(9, "Check-out (ra ca)");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(0, "Quay lai");
            ConsoleHelper.boxBottom();
            ConsoleHelper.clearScreen();
            switch (ConsoleHelper.readInt("\n  Chon: ")) {
                case 1: staffSvc.showAllStaff();      break;
                case 2: staffSvc.addStaff();          break;
                case 3: staffSvc.editStaff();         break;
                case 4: staffSvc.deleteStaff();       break;
                case 5: staffSvc.showTodaySchedule(); break;
                case 6: staffSvc.showAllSchedules();  break;
                case 7: staffSvc.assignShift();       break;
                case 8: staffSvc.checkIn();           break;
                case 9: staffSvc.checkOut();          break;
                case 0: return;
                default: ConsoleHelper.printError("Khong hop le!");
            }
            ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  MENU MENU (thuc don)
    // ════════════════════════════════════════════════════════
    static void menuMgmt() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("QUAN LY THUC DON THEO CA");
            ConsoleHelper.boxTop();
            ConsoleHelper.boxItem(1, "Xem toan bo thuc don");
            ConsoleHelper.boxItem(2, "Thuc don Ca Sang  (06:00-14:00)");
            ConsoleHelper.boxItem(3, "Thuc don Ca Chieu (14:00-20:00)");
            ConsoleHelper.boxItem(4, "Thuc don Ca Toi   (20:00-24:00)");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(5, "Them mon moi");
            ConsoleHelper.boxItem(6, "Sua thong tin mon");
            ConsoleHelper.boxItem(7, "Xoa mon");
            ConsoleHelper.boxItem(8, "Tim kiem mon");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(0, "Quay lai");
            ConsoleHelper.boxBottom();
            ConsoleHelper.clearScreen();
            switch (ConsoleHelper.readInt("\n  Chon: ")) {
                case 1: menuSvc.showFullMenu();                         break;
                case 2: menuSvc.showMenuByShift(model.Shift.CA_SANG);   break;
                case 3: menuSvc.showMenuByShift(model.Shift.CA_CHIEU);  break;
                case 4: menuSvc.showMenuByShift(model.Shift.CA_TOI);    break;
                case 5: menuSvc.addMenuItem();                          break;
                case 6: menuSvc.editMenuItem();                         break;
                case 7: menuSvc.deleteMenuItem();                       break;
                case 8: menuSvc.searchMenuItem();                       break;
                case 0: return;
                default: ConsoleHelper.printError("Khong hop le!");
            }
            ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  KHO MENU
    // ════════════════════════════════════════════════════════
    static void inventoryMenu() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("QUAN LY KHO NGUYEN VAT LIEU");
            ConsoleHelper.boxTop();
            ConsoleHelper.boxItem(1, "Xem toan bo kho");
            ConsoleHelper.boxItem(2, "Canh bao ton kho thap");
            ConsoleHelper.boxItem(3, "Nhap kho nguyen lieu");
            ConsoleHelper.boxItem(4, "Them nguyen lieu moi");
            ConsoleHelper.boxItem(5, "Sua thong tin nguyen lieu");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(6, "Xem cong thuc mon");
            ConsoleHelper.boxItem(7, "Cap nhat cong thuc mon");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(0, "Quay lai");
            ConsoleHelper.boxBottom();
            ConsoleHelper.clearScreen();
            switch (ConsoleHelper.readInt("\n  Chon: ")) {
                case 1: invSvc.showInventory();                         break;
                case 2: invSvc.showLowStockAlert();                     break;
                case 3: invSvc.importStock(currentStaff.getName());     break;
                case 4: invSvc.addIngredient();                         break;
                case 5: invSvc.editIngredient();                        break;
                case 6: invSvc.showRecipe();                            break;
                case 7: invSvc.editRecipe();                            break;
                case 0: return;
                default: ConsoleHelper.printError("Khong hop le!");
            }
            ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  TAI CHINH MENU
    // ════════════════════════════════════════════════════════
    static void financeMenu() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("QUAN LY TAI CHINH THU CHI");
            ConsoleHelper.boxTop();
            ConsoleHelper.boxItem(1, "Bao cao thu chi hom nay");
            ConsoleHelper.boxItem(2, "Xem tat ca giao dich");
            ConsoleHelper.boxItem(3, "Tong quan tai chinh");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(4, "Ghi nhan chi phi");
            ConsoleHelper.boxItem(5, "Ghi nhan thu nhap");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(0, "Quay lai");
            ConsoleHelper.boxBottom();
            ConsoleHelper.clearScreen();
            switch (ConsoleHelper.readInt("\n  Chon: ")) {
                case 1: finSvc.showTodayReport();                    break;
                case 2: finSvc.showAllTransactions();                break;
                case 3: finSvc.showFinanceSummary();                 break;
                case 4: finSvc.addExpense(currentStaff.getName());   break;
                case 5: finSvc.addIncome(currentStaff.getName());    break;
                case 0: return;
                default: ConsoleHelper.printError("Khong hop le!");
            }
            ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  BAO CAO MENU
    // ════════════════════════════════════════════════════════
    static void reportMenu() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("BAO CAO KINH DOANH");
            ConsoleHelper.boxTop();
            ConsoleHelper.boxItem(1, "Doanh thu hom nay");
            ConsoleHelper.boxItem(2, "Doanh thu theo thang");
            ConsoleHelper.boxItem(3, "Top mon ban chay nhat");
            ConsoleHelper.boxItem(4, "Hieu suat nhan vien");
            ConsoleHelper.boxItem(5, "Bao cao tong hop");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(0, "Quay lai");
            ConsoleHelper.boxBottom();
            ConsoleHelper.clearScreen();
            switch (ConsoleHelper.readInt("\n  Chon: ")) {
                case 1: repSvc.reportToday();    break;
                case 2: repSvc.reportByMonth();  break;
                case 3: repSvc.reportTopItems(); break;
                case 4: repSvc.reportStaff();    break;
                case 5: repSvc.reportSummary();  break;
                case 0: return;
                default: ConsoleHelper.printError("Khong hop le!");
            }
            ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  BAN MENU
    // ════════════════════════════════════════════════════════
    static void tableMenu() {
        while (true) {
            ConsoleHelper.clearScreen();
            ConsoleHelper.printHeader("QUAN LY BAN");
            ConsoleHelper.boxTop();
            ConsoleHelper.boxItem(1, "Xem so do ban");
            ConsoleHelper.boxItem(2, "Them ban moi");
            ConsoleHelper.boxItem(3, "Doi trang thai ban");
            ConsoleHelper.boxItem(4, "Xoa ban");
            ConsoleHelper.boxDivider();
            ConsoleHelper.boxItem(0, "Quay lai");
            ConsoleHelper.boxBottom();
            ConsoleHelper.clearScreen();
            switch (ConsoleHelper.readInt("\n  Chon: ")) {
                case 1: tableSvc.showTables();     break;
                case 2: tableSvc.addTable();       break;
                case 3: tableSvc.setTableStatus(); break;
                case 4: tableSvc.deleteTable();    break;
                case 0: return;
                default: ConsoleHelper.printError("Khong hop le!");
            }
            ConsoleHelper.pressEnter();
        }
    }

    // ════════════════════════════════════════════════════════
    //  CHAM CONG
    // ════════════════════════════════════════════════════════
    static void attendanceMenu() {
        ConsoleHelper.clearScreen();
        ConsoleHelper.printHeader("CHAM CONG");
        ConsoleHelper.boxTop();
        ConsoleHelper.boxItem(1, "Check-in  (vao ca)");
        ConsoleHelper.boxItem(2, "Check-out (ra ca)");
        ConsoleHelper.boxItem(3, "Lich ca hom nay");
        ConsoleHelper.boxDivider();
        ConsoleHelper.boxItem(0, "Quay lai");
        ConsoleHelper.boxBottom();
        ConsoleHelper.clearScreen();
        switch (ConsoleHelper.readInt("\n  Chon: ")) {
            case 1: staffSvc.checkIn();           break;
            case 2: staffSvc.checkOut();          break;
            case 3: staffSvc.showTodaySchedule(); break;
        }
        ConsoleHelper.pressEnter();
    }

    // ════════════════════════════════════════════════════════
    //  BANNER
    // ════════════════════════════════════════════════════════
    static void banner() {
        String Y = ConsoleHelper.YELLOW + ConsoleHelper.BOLD;
        String R = ConsoleHelper.RESET;
        System.out.println(Y);
        System.out.println("  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║        ☕   QUAN CAFE MANAGER  v2.0   ☕                   ║");
        System.out.println("  ║        He Thong Quan Ly Quan Cafe Chuyen Nghiep              ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║  Module: Ban hang | Nhan su | Kho | Tai chinh | Bao cao     ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════════╝"+R);
        System.out.println();
    }
}
