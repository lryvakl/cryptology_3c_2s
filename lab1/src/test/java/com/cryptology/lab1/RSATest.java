package com.cryptology.lab1;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RSATest {

    private static RSA rsa;

    @BeforeAll
    static void setUp() {
        rsa = new RSA(1024);
    }

    @Test
    void encryptDecryptNumberRoundTrip() {
        BigInteger m = BigInteger.valueOf(42);
        BigInteger c = rsa.encrypt(m);
        BigInteger m2 = rsa.decrypt(c);
        assertEquals(m, m2);
    }

    @Test
    void encryptDecryptAsciiStringRoundTrip() {
        String original = "Hello, RSA!";
        String hex = rsa.encryptString(original);
        assertEquals(original, rsa.decryptString(hex));
    }

    @Test
    void encryptDecryptUtf8StringRoundTrip() {
        String original = "Привіт, RSA! 你好 🚀";
        String hex = rsa.encryptString(original);
        assertEquals(original, rsa.decryptString(hex));
    }

    @Test
    void ciphertextDiffersFromPlaintext() {
        BigInteger m = BigInteger.valueOf(12345);
        BigInteger c = rsa.encrypt(m);
        assertNotEquals(m, c);
    }

    @Test
    void messageLargerThanModulusThrows() {
        BigInteger tooLarge = rsa.getN().add(BigInteger.ONE);
        assertThrows(IllegalArgumentException.class, () -> rsa.encrypt(tooLarge));
    }

    @Test
    void publicExponentIs65537() {
        assertEquals(BigInteger.valueOf(65537), rsa.getE());
    }
}
