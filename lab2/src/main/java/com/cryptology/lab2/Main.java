package com.cryptology.lab2;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Scanner;

public class Main {

    private static void demoMode() {
        System.out.println("\n>>> MODE 1: DEMO TEST <<<\n");

        byte[] key = DES.hexToBytes("133457799BBCDFF1");
        DES des = new DES(key);

        System.out.println("Key (hex):       " + DES.bytesToHex(key));

        byte[] singleBlock = DES.hexToBytes("0123456789ABCDEF");
        byte[] encBlock = des.encryptBlock(singleBlock);
        byte[] decBlock = des.decryptBlock(encBlock);
        System.out.println("\n=== Single-block test (FIPS-46 example) ===");
        System.out.println("Plaintext  (hex): " + DES.bytesToHex(singleBlock));
        System.out.println("Ciphertext (hex): " + DES.bytesToHex(encBlock));
        System.out.println("Decrypted  (hex): " + DES.bytesToHex(decBlock));
        System.out.println("Expected   (hex): 85e813540f0ab405");

        System.out.println("\n=== ECB mode test ===");
        String text = "Hello, DES in ECB mode!";
        System.out.println("Plaintext:       " + text);
        byte[] ct = des.encryptEcb(text.getBytes(StandardCharsets.UTF_8));
        System.out.println("Ciphertext (hex): " + DES.bytesToHex(ct));
        String back = new String(des.decryptEcb(ct), StandardCharsets.UTF_8);
        System.out.println("Decrypted:       " + back);
        System.out.println("Success: " + text.equals(back));
    }

    private static void interactiveMode(Scanner scanner) {
        System.out.println("\n>>> MODE 2: INTERACTIVE <<<\n");

        byte[] key = askForKey(scanner);
        DES des = new DES(key);
        System.out.println("Using key (hex): " + DES.bytesToHex(key));

        String lastCiphertextHex = null;

        while (true) {
            System.out.println("\n--- Menu ---");
            System.out.println("1. Encrypt text (ECB)");
            System.out.println("2. Decrypt hex (ECB)");
            System.out.println("3. Decrypt last result");
            System.out.println("4. Show key");
            System.out.println("0. Back to main menu");
            System.out.print("Choose action: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": {
                    System.out.print("Enter text: ");
                    String text = scanner.nextLine();
                    byte[] ct = des.encryptEcb(text.getBytes(StandardCharsets.UTF_8));
                    lastCiphertextHex = DES.bytesToHex(ct);
                    System.out.println("\nEncrypted (hex):");
                    System.out.println(lastCiphertextHex);
                    break;
                }
                case "2": {
                    System.out.print("Enter hex ciphertext: ");
                    String hex = scanner.nextLine().trim();
                    try {
                        byte[] pt = des.decryptEcb(DES.hexToBytes(hex));
                        System.out.println("Decrypted: " + new String(pt, StandardCharsets.UTF_8));
                    } catch (Exception ex) {
                        System.out.println("Decryption error: " + ex.getMessage());
                    }
                    break;
                }
                case "3": {
                    if (lastCiphertextHex == null) {
                        System.out.println("Nothing has been encrypted yet.");
                    } else {
                        byte[] pt = des.decryptEcb(DES.hexToBytes(lastCiphertextHex));
                        System.out.println("Decrypted: " + new String(pt, StandardCharsets.UTF_8));
                    }
                    break;
                }
                case "4":
                    System.out.println("Key (hex): " + DES.bytesToHex(key));
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Unknown choice.");
            }
        }
    }

    private static byte[] askForKey(Scanner scanner) {
        while (true) {
            System.out.println("Key options:");
            System.out.println("  1. Generate random key");
            System.out.println("  2. Enter key as hex (16 hex chars = 8 bytes)");
            System.out.print("Choose: ");
            String c = scanner.nextLine().trim();
            if (c.equals("1")) {
                byte[] key = new byte[8];
                new SecureRandom().nextBytes(key);
                return key;
            } else if (c.equals("2")) {
                System.out.print("Enter 16 hex chars: ");
                try {
                    byte[] key = DES.hexToBytes(scanner.nextLine().trim());
                    if (key.length != 8) {
                        System.out.println("Key must be exactly 8 bytes.");
                        continue;
                    }
                    return key;
                } catch (Exception ex) {
                    System.out.println("Invalid hex: " + ex.getMessage());
                }
            } else {
                System.out.println("Unknown choice.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        while (true) {
            System.out.println("\n========================================");
            System.out.println("    DES (ECB) - Lab Work #2            ");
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
