package com.example.elitedex.api;
import org.mindrot.jbcrypt.BCrypt;

public class PasswordManagement {

    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(13));
    }

    public static boolean verifyPassword(String password, String hashedPassword) {
        return BCrypt.checkpw(password, hashedPassword);
    }
}
