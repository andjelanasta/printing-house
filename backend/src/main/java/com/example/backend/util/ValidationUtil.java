package com.example.backend.util;

import java.util.regex.Pattern;

public class ValidationUtil {

    //min 8, max 12 karaktera, mora poceti slovom,
    //mora sadrzati bar jedno veliko slovo, jedan broj, jedan specijalni karakter
    private static final String PASSWORD_REGEX =
        "^(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*(),.?\":{}|<>])[A-Za-z][A-Za-z\\d!@#$%^&*(),.?\":{}|<>]{7,11}$";

    private static final Pattern passwordPattern = Pattern.compile(PASSWORD_REGEX);

    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        return passwordPattern.matcher(password).matches();
    }

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    }

    //prekopirala sam regex i u frontend
    
}
