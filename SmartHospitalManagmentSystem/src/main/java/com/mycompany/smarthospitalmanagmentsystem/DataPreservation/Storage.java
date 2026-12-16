package com.mycompany.smarthospitalmanagmentsystem.DataPreservation; 
public interface Storage<T>{
    public void save(T map,String fileName);
    public T load(String fileName);
}
