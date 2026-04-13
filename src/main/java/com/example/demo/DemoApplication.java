package com.example.demo;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@SpringBootApplication
public class DemoApplication {

    static final String PEPPER = "Hashing5";

    public static void main(String[] args) throws Exception {

        String password = "utn_2026";

        // ---- MD5 ----
        System.out.println("=== MD5 ===");
        String hash1 = hashMD5(password);
        String hash2 = hashMD5(password);
        System.out.println("Hash 1: " + hash1);
        System.out.println("Hash 2: " + hash2);
        System.out.println("Son iguales: " + hash1.equals(hash2));
        System.out.println("Longitud: " + hash1.length());

        // ---- Bcrypt ----
        System.out.println("\n=== BCrypt ===");
        int[] fuerzas = {4, 10, 15};
        for (int fuerza : fuerzas) {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(fuerza);
            long inicio = System.currentTimeMillis();
            String hash = encoder.encode(password);
            long fin = System.currentTimeMillis();
            System.out.println("Fuerza " + fuerza + ": " + hash);
            System.out.println("Tiempo: " + (fin - inicio) + " ms\n");
        }

        // ---- Aegon2 ----
        System.out.println("=== Argon2 ===");
        Argon2PasswordEncoder argon2 = new Argon2PasswordEncoder(16, 32, 1, 65536, 3);
        String hashArgon2 = argon2.encode(password);
        System.out.println("Hash: " + hashArgon2);

        
        System.out.println("\n=== Salt y Pepper ===");

       
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);

        
        String compuesto = password + salt + PEPPER;
        String hashFinal = hashMD5(compuesto);

        System.out.println("Password: " + password);
        System.out.println("Salt: " + salt);
        System.out.println("Pepper: " + PEPPER);
        System.out.println("Como quedaria en la base de datos:");
        System.out.println("usuario | hash: " + hashFinal + " | salt: " + salt);
        System.out.println("(el pepper NO se guarda en la base de datos)");

    
        String verificacion = hashMD5(password + salt + PEPPER);
        System.out.println("Verificacion correcta: " + hashFinal.equals(verificacion));
    }

    static String hashMD5(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] bytes = md.digest(input.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}