package com.mycompany.smarthospitalmanagmentsystem.DataPreservation;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import com.mycompany.smarthospitalmanagmentsystem.util.errors.StorageException;

public class FileHandler<T> implements Storage<T> {

    @Override
    public void save(T data, String fileName) {
        Path target = Path.of(fileName);
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(data);
            }
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Failed to save " + fileName, e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public T load(String fileName) {
        Path file = Path.of(fileName);
        if (!Files.exists(file)) {
            return null;                 // first run: nothing saved yet
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return (T) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new StorageException("Failed to load " + fileName, e);
        }
    }
}
