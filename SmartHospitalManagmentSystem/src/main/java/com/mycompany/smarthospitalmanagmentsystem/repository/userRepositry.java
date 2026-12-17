package com.mycompany.smarthospitalmanagmentsystem.repository;

import java.util.HashMap;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.Users.Users;

public class userRepositry {
    
private HashMap<String,Users>users;    

private Storage<HashMap<String,Users>>usersStorage = new FileHandler<>();

public boolean addUser(Users user){
  if(doesExist(user)){return false;}
  users.put(user.getUserName(),user);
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

public Boolean doesExist(Users user) {
        return users.containsValue(user);
    }
public Users FindByUserName(String userName) {
        return users.get(userName);
    }

public void loadUsers(){
    HashMap<String,Users>loaded=usersStorage.load("users.ser");
    if(loaded==null){
        users=new HashMap<>();
    }
    else{users=loaded;} 
    } 

public void saveUsers(){
usersStorage.save(users,"users.ser");
}

















}
