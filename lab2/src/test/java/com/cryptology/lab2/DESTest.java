package com.cryptology.lab2;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DESTest {

    @Test
    void fipsKnownAnswer() {
        byte[] key = DES.hexToBytes("133457799BBCDFF1");
        byte[] plaintext = DES.hexToBytes("0123456789ABCDEF");
        byte[] expected = DES.hexToBytes("85E813540F0AB405");

        DES des = new DES(key);
        assertArrayEquals(expected, des.encryptBlock(plaintext));
        assertArrayEquals(plaintext, des.decryptBlock(expected));
    }

    @Test
    void allZeroKeyAndPlaintext() {
        byte[] key = DES.hexToBytes("0000000000000000");
        byte[] plaintext = DES.hexToBytes("0000000000000000");
        byte[] expected = DES.hexToBytes("8CA64DE9C1B123A7");

        DES des = new DES(key);
        assertArrayEquals(expected, des.encryptBlock(plaintext));
    }

    @Test
    void ecbRoundTripAscii() {
        DES des = new DES(DES.hexToBytes("0123456789ABCDEF"));
        String text = "Hello, DES in ECB mode!";
        byte[] ct = des.encryptEcb(text.getBytes(StandardCharsets.UTF_8));
        String back = new String(des.decryptEcb(ct), StandardCharsets.UTF_8);
        assertEquals(text, back);
    }

    @Test
    void ecbRoundTripUtf8() {
        DES des = new DES(DES.hexToBytes("0F1571C947D9E859"));
        String text = "Привіт, DES! 你好 🚀";
        byte[] ct = des.encryptEcb(text.getBytes(StandardCharsets.UTF_8));
        String back = new String(des.decryptEcb(ct), StandardCharsets.UTF_8);
        assertEquals(text, back);
    }

    @Test
    void ecbEmptyInputPadsToOneBlock() {
        DES des = new DES(DES.hexToBytes("0123456789ABCDEF"));
        byte[] ct = des.encryptEcb(new byte[0]);
        assertEquals(8, ct.length);
        assertArrayEquals(new byte[0], des.decryptEcb(ct));
    }

    @Test
    void ecbExactBlockSizeAddsFullPaddingBlock() {
        DES des = new DES(DES.hexToBytes("0123456789ABCDEF"));
        byte[] input = "12345678".getBytes(StandardCharsets.UTF_8);
        byte[] ct = des.encryptEcb(input);
        assertEquals(16, ct.length);
        assertArrayEquals(input, des.decryptEcb(ct));
    }

    @Test
    void identicalBlocksProduceIdenticalCiphertextInEcb() {
        DES des = new DES(DES.hexToBytes("0123456789ABCDEF"));
        byte[] input = "ABCDEFGHABCDEFGH".getBytes(StandardCharsets.UTF_8);
        byte[] ct = des.encryptEcb(input);
        byte[] first = new byte[8];
        byte[] second = new byte[8];
        System.arraycopy(ct, 0, first, 0, 8);
        System.arraycopy(ct, 8, second, 0, 8);
        assertArrayEquals(first, second);
    }

    @Test
    void differentKeysProduceDifferentCiphertexts() {
        DES a = new DES(DES.hexToBytes("0123456789ABCDEF"));
        DES b = new DES(DES.hexToBytes("FEDCBA9876543210"));
        byte[] block = DES.hexToBytes("1122334455667788");
        assertFalse(java.util.Arrays.equals(a.encryptBlock(block), b.encryptBlock(block)));
    }

    @Test
    void invalidKeyLengthThrows() {
        assertThrows(IllegalArgumentException.class, () -> new DES(new byte[7]));
        assertThrows(IllegalArgumentException.class, () -> new DES(null));
    }

    @Test
    void invalidCiphertextLengthThrows() {
        DES des = new DES(DES.hexToBytes("0123456789ABCDEF"));
        assertThrows(IllegalArgumentException.class, () -> des.decryptEcb(new byte[7]));
        assertThrows(IllegalArgumentException.class, () -> des.decryptEcb(new byte[0]));
    }
}
