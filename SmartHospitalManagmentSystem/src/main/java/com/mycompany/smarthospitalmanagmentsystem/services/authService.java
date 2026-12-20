package com.mycompany.smarthospitalmanagmentsystem.services;

import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StaffError;
import com.mycompany.smarthospitalmanagmentsystem.validation.passwordHasher;


public class authService {
   private final UserRepository users;    
   private final passwordHasher hasher;
   private User currentUser;
   public authService( UserRepository users,passwordHasher hasher) {
    this.users=users;
    this.hasher = hasher;
   }

   public Result<User> login(String username, String password){
        if (isBlank(username)) {
            return Result.fail(StaffError.USERNAME_REQUIRED);
        }
        
        if (isBlank(password)) {
            return Result.fail(StaffError.PASSWORD_REQUIRED);
        }
        User user=users.FindByUserName(username.trim());
        if (user==null) {
            return Result.fail(StaffError.NOT_FOUND);
        }
        
        if(!hasher.verifyPassword( password,user.getPasswordHash())){
             return Result.fail(StaffError.INVALID_PASSWORD);
        }
          if (!user.isActive()) {
        return Result.fail(StaffError.ACCOUNT_DISABLED);
        }
        currentUser = user;
        return Result.ok(user);
}
        
  public void logout(){
    currentUser=null;
  }     


  private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

public User getCurrentUser() {
    return currentUser;
}

}
