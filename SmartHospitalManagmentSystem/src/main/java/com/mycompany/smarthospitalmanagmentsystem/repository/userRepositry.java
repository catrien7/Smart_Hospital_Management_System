package com.mycompany.smarthospitalmanagmentsystem.repository;

import java.util.HashMap;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.Users.User;

public class userRepositry {
    
private HashMap<String,User>users;    

private Storage<HashMap<String,User>>usersStorage = new FileHandler<>();

public boolean addUser(User user){
  if(doesExist(user)){return false;}
  users.put(user.getUsername(),user);
  saveUsers();
  return true;  
  }
public void deleteUser(String userName){
    users.remove(userName);
    saveUsers();
}

public Boolean doesExist(String userName) {
        return users.containsKey(userName);
    }

public Boolean doesExist(User user) {
        return users.containsValue(user);
    }
public User FindByUserName(String userName) {
        return users.get(userName);
    }

public void loadUsers(){
    HashMap<String,User>loaded=usersStorage.load("users.ser");
    if(loaded==null){
        users=new HashMap<>();
    }
    else{users=loaded;} 
    } 

public void saveUsers(){
usersStorage.save(users,"users.ser");
}

















}
