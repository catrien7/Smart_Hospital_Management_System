package com.mycompany.smarthospitalmanagmentsystem.validation;

import org.mindrot.jbcrypt.BCrypt;

public class passwordHasher {

    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public boolean verifyPassword(String password, String storedHash) {
        return BCrypt.checkpw(password, storedHash);
    }
}
