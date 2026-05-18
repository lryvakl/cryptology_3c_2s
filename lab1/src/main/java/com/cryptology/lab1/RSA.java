package com.cryptology.lab1;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class RSA {
    private final BigInteger n;
    private final BigInteger e;
    private final BigInteger d;
    private final int bitLength;

    public RSA(int bitLength) {
        this.bitLength = bitLength;
        SecureRandom random = new SecureRandom();

        BigInteger p = BigInteger.probablePrime(bitLength / 2, random);
        BigInteger q = BigInteger.probablePrime(bitLength / 2, random);

        while (p.equals(q)) {
            q = BigInteger.probablePrime(bitLength / 2, random);
        }

        this.n = p.multiply(q);

        BigInteger phi = p.subtract(BigInteger.ONE)
                          .multiply(q.subtract(BigInteger.ONE));

        this.e = BigInteger.valueOf(65537);

        if (!phi.gcd(e).equals(BigInteger.ONE)) {
            throw new RuntimeException("e and phi(n) are not coprime, try again");
        }

        this.d = e.modInverse(phi);

        System.out.println("=== Generated RSA parameters ===");
        System.out.println("p = " + p);
        System.out.println("q = " + q);
        System.out.println("n = " + n);
        System.out.println("phi(n) = " + phi);
        System.out.println("e (public exponent)  = " + e);
        System.out.println("d (private exponent) = " + d);
        System.out.println();
    }

    public BigInteger encrypt(BigInteger message) {
        if (message.compareTo(n) >= 0) {
            throw new IllegalArgumentException("Message is larger than modulus n");
        }
        return message.modPow(e, n);
    }

    public BigInteger decrypt(BigInteger ciphertext) {
        return ciphertext.modPow(d, n);
    }

    public String encryptString(String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        BigInteger message = new BigInteger(1, bytes);
        return encrypt(message).toString(16);
    }

    public String decryptString(String hexCiphertext) {
        BigInteger ciphertext = new BigInteger(hexCiphertext, 16);
        BigInteger decrypted = decrypt(ciphertext);
        byte[] bytes = decrypted.toByteArray();
        if (bytes.length > 0 && bytes[0] == 0) {
            byte[] trimmed = new byte[bytes.length - 1];
            System.arraycopy(bytes, 1, trimmed, 0, trimmed.length);
            bytes = trimmed;
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public BigInteger getN() { return n; }
    public BigInteger getE() { return e; }
    public BigInteger getD() { return d; }

    private static void demoMode() {
        System.out.println("\n>>> MODE 1: DEMO TEST <<<\n");
        RSA rsa = new RSA(1024);

        String originalMessage = "Hello, RSA! Hello, World!";
        System.out.println("Original message: " + originalMessage);

        String encrypted = rsa.encryptString(originalMessage);
        System.out.println("\nEncrypted (hex):");
        System.out.println(encrypted);

        String decrypted = rsa.decryptString(encrypted);
        System.out.println("\nDecrypted message: " + decrypted);

        System.out.println("\n=== Number test ===");
        BigInteger m = BigInteger.valueOf(42);
        BigInteger c = rsa.encrypt(m);
        BigInteger m2 = rsa.decrypt(c);
        System.out.println("m  = " + m);
        System.out.println("c  = " + c);
        System.out.println("m' = " + m2);
        System.out.println("Success: " + m.equals(m2));
    }

    private static void interactiveMode(Scanner scanner) {
        System.out.println("\n>>> MODE 2: INTERACTIVE <<<\n");
        RSA rsa = new RSA(1024);

        String lastCiphertext = null;

        while (true) {
            System.out.println("\n--- Menu ---");
            System.out.println("1. Encrypt text");
            System.out.println("2. Decrypt hex");
            System.out.println("3. Decrypt last result");
            System.out.println("4. Show keys");
            System.out.println("0. Back to main menu");
            System.out.print("Choose action: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": {
                    System.out.print("Enter text: ");
                    String text = scanner.nextLine();
                    try {
                        lastCiphertext = rsa.encryptString(text);
                        System.out.println("\nEncrypted (hex):");
                        System.out.println(lastCiphertext);
                    } catch (Exception ex) {
                        System.out.println("Error: " + ex.getMessage());
                    }
                    break;
                }
                case "2": {
                    System.out.print("Enter hex ciphertext: ");
                    String hex = scanner.nextLine().trim();
                    try {
                        String plain = rsa.decryptString(hex);
                        System.out.println("Decrypted: " + plain);
                    } catch (Exception ex) {
                        System.out.println("Decryption error: " + ex.getMessage());
                    }
                    break;
                }
                case "3": {
                    if (lastCiphertext == null) {
                        System.out.println("Nothing has been encrypted yet.");
                    } else {
                        System.out.println("Decrypted: " + rsa.decryptString(lastCiphertext));
                    }
                    break;
                }
                case "4": {
                    System.out.println("n = " + rsa.getN());
                    System.out.println("e = " + rsa.getE());
                    System.out.println("d = " + rsa.getD());
                    break;
                }
                case "0":
                    return;
                default:
                    System.out.println("Unknown choice.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        while (true) {
            System.out.println("\n========================================");
            System.out.println("        RSA - Lab Work #1               ");
            System.out.println("========================================");
            System.out.println("1. Demo test");
            System.out.println("2. Interactive mode (your own text)");
            System.out.println("0. Exit");
            System.out.print("Choose mode: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    demoMode();
                    break;
                case "2":
                    interactiveMode(scanner);
                    break;
                case "0":
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Unknown choice, try again.");
            }
        }
    }
}
