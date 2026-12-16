package com.mycompany.smarthospitalmanagmentsystem.Users;
import java.io.Serializable;

import com.mycompany.smarthospitalmanagmentsystem.people.Staff.Role;

public class Users implements Serializable {
    private String userName;
    private String hashedPassword;
    private int staffId;
    private Role role;
    public Users(String userName, String hashedPassword, int staffId, Role role) {
        this.userName = userName;
        this.hashedPassword = hashedPassword;
        this.staffId = staffId;
        this.role = role;
    }
    public String getUserName() {
        return userName;
    }
    public String getHashedPassword() {
        return hashedPassword;
    }
    public int getStaffId() {
        return staffId;
    }
    public Role getRole() {
        return role;
    }
    
    
}
