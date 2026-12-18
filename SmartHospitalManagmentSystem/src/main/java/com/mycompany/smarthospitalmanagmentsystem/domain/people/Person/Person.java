package com.mycompany.smarthospitalmanagmentsystem.domain.people.Person;

import java.io.Serializable;

public abstract class Person implements Serializable {
  private String name;
  private int age;
  //private int id;
  private int phoneNumber;
  private String address;
  private String email;
  
  public Person(String name, int age , int phoneNumber, String address, String email) {
    this.name = name;
    this.age=age;
    //this.id = id;
    this.phoneNumber = phoneNumber;
    this.address = address;
    this.email = email;
  }

  


}
