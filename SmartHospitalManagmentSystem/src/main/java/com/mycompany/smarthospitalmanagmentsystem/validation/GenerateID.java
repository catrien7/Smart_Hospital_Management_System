package com.mycompany.smarthospitalmanagmentsystem.validation;

public class GenerateID {
    
    private static int numOfPatients=0;
    private  static int NumOfemployees=0;
    
    
    public static int generatePatientId(){
     numOfPatients++;
     return numOfPatients;
     }

    public static int generateEmployeeId(){
      NumOfemployees++;
      return NumOfemployees+1000;

    }

    public static void setNumOfPatients(int numOfPatients) {
      GenerateID.numOfPatients = numOfPatients;
    }

    public static void setNumOfemployees(int numOfemployees) {
      NumOfemployees = numOfemployees;
    }

    
  
  
  
  }



