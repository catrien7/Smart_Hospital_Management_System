package com.mycompany.smarthospitalmanagmentsystem.DataPreservation;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class FileHandler<T> implements Storage<T> {

    @Override
    public void save( T map, String fileName) {
         try (FileOutputStream file = new FileOutputStream(fileName);
        ObjectOutputStream fileOut=new ObjectOutputStream(file)
    ){
    fileOut.writeObject(map);
   }
   catch (Exception e) {
      throw new RuntimeException("Failed to save"+fileName, e);
   }
    }
    
    @Override
    public T load(String fileName) {
        try(FileInputStream file =new FileInputStream(fileName);
        ObjectInputStream fileIn=new ObjectInputStream(file)
    ){
        T LoadedData= (T)fileIn.readObject();
        return LoadedData;  
    }
    catch (FileNotFoundException e) {
        return null;
    }
    catch (InvalidClassException e) {
    throw new RuntimeException("Failed to load"+fileName,e);
    }
    catch (Exception e) {
    throw new RuntimeException("Failed to load"+fileName,e);
    }

    }
    
}
