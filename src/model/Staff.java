package model;

public class Staff {
    public enum Role { QUAN_LY, NHAN_VIEN, THU_NGAN, BAR_TENDER, BEP_TRUONG }

    private String  id, name, username, password, phone;
    private Role    role;
    private double  baseSalary;
    private boolean active = true;

    public Staff(String id, String name, String username, String password,
                 Role role, String phone, double baseSalary) {
        this.id = id; this.name = name; this.username = username;
        this.password = password; this.role = role;
        this.phone = phone; this.baseSalary = baseSalary;
    }

    public String  getId()         { return id; }
    public String  getName()       { return name; }
    public String  getUsername()   { return username; }
    public String  getPassword()   { return password; }
    public Role    getRole()       { return role; }
    public String  getPhone()      { return phone; }
    public double  getBaseSalary() { return baseSalary; }
    public boolean isActive()      { return active; }

    public void setId(String v)         { this.id = v; }
    public void setName(String v)       { this.name = v; }
    public void setPassword(String v)   { this.password = v; }
    public void setRole(Role v)         { this.role = v; }
    public void setPhone(String v)      { this.phone = v; }
    public void setBaseSalary(double v) { this.baseSalary = v; }
    public void setActive(boolean v)    { this.active = v; }

    public boolean checkPassword(String pwd) { return this.password.equals(pwd); }

    public String getRoleDisplay() {
        switch (role) {
            case QUAN_LY:    return "Quản lý";
            case NHAN_VIEN:  return "Nhân viên";
            case THU_NGAN:   return "Thu ngân";
            case BAR_TENDER: return "Pha chế";
            case BEP_TRUONG: return "Bếp trưởng";
            default: return "";
        }
    }

    @Override
    public String toString() {
        return String.format("[%-6s] %-20s | %-12s | %-11s | %-12s | %,.0fd | %s",
                id, name, username, getRoleDisplay(), phone, baseSalary,
                active ? "Đang làm" : "Nghỉ việc");
    }
}
