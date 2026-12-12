package com.dropmarketcol;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerarPassword {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "PRUEBA";

        String hash = encoder.encode(password);

        System.out.println("Hash BCrypt:");
        System.out.println(hash);
    }
}