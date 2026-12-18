package com.mycompany.smarthospitalmanagmentsystem.Users;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import com.mycompany.smarthospitalmanagmentsystem.people.Staff.Role;

// public class Users implements Serializable {
//     private String userName;
//     private String hashedPassword;
//     private int staffId;
//     private Role role;
//     public Users(String userName, String hashedPassword, int staffId, Role role) {
//         this.userName = userName;
//         this.hashedPassword = hashedPassword;
//         this.staffId = staffId;
//         this.role = role;
//     }
//     public String getUserName() {
//         return userName;
//     }
//     public String getHashedPassword() {
//         return hashedPassword;
//     }
//     public int getStaffId() {
//         return staffId;
//     }
//     public Role getRole() {
//         return role;
//     }
    
    
// }
public class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final String id;
    private final Role role;
    private String username, passwordHash, fullName, phone, email;
    private boolean active = true;
    private final LocalDateTime createdAt = LocalDateTime.now();

    public User(String id, String fullName, String username,
                String passwordHash, String phone, String email, Role role) {
        this.id = Objects.requireNonNull(id);
        this.role = Objects.requireNonNull(role);
        this.fullName = fullName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.phone = phone;
        this.email = email;
    }

    public User copy() {
        User c = new User(getId(), getFullName(), getUsername(), getPasswordHash(),
                getPhone(), getEmail(),getRole());
        
        if (!isActive()) c.deactivate();
        return c;
    }
    
    // Getters
    public String getId()           { return id; }
    public String getFullName()     { return fullName; }
    public String getUsername()     { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getPhone()        { return phone; }
    public String getEmail()        { return email; }
    public Role getRole()           { return role; }
    public boolean isActive()       { return active; }

    // Controlled changes
    public void setFullName(String fullName)         { this.fullName = fullName; }
    public void setPhone(String phone)               { this.phone = phone; }
    public void setEmail(String email)               { this.email = email; }
    public void changePasswordHash(String newHash)   { this.passwordHash = newHash; }
    public void deactivate()                         { this.active = false; }
    public void activate()                           { this.active = true; }

    @Override public boolean equals(Object o) {
        return o instanceof User u && id.equals(u.id);
    }
    @Override public int hashCode() { return id.hashCode(); }
}