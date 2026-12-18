package com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient;

public class PatientBuilder {
  private String name;
  private int age;
  //private int id;
  private int phoneNumber;
  private String address;
  private String email;    

  public PatientBuilder setName(String name){
    this.name=name;
    return this;
  }
  
  public PatientBuilder setAge(int age){
    this.age=age;
    return this;
  }

  // public PatientBuilder setId(int id){
  //   this.id=id;
  //   return this;
  // }

  public PatientBuilder setPhoneNum(int phoneNumber){
    this.phoneNumber=phoneNumber;
    return this;
  }

  public PatientBuilder setAddress(String address){
    this.address=address;
    return this;
  }

  public PatientBuilder setEmail(String email){
    this.email=email;
    return this;
  }
 
 public Patient build(){
    return new Patient(this.name, this.age, this.phoneNumber, this.address, this.email);
 }

  

}
