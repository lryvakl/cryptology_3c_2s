package com.cryptology.lab2;

public final class DES {

    private static final int[] IP = {
        58, 50, 42, 34, 26, 18, 10, 2,
        60, 52, 44, 36, 28, 20, 12, 4,
        62, 54, 46, 38, 30, 22, 14, 6,
        64, 56, 48, 40, 32, 24, 16, 8,
        57, 49, 41, 33, 25, 17,  9, 1,
        59, 51, 43, 35, 27, 19, 11, 3,
        61, 53, 45, 37, 29, 21, 13, 5,
        63, 55, 47, 39, 31, 23, 15, 7
    };

    private static final int[] FP = {
        40, 8, 48, 16, 56, 24, 64, 32,
        39, 7, 47, 15, 55, 23, 63, 31,
        38, 6, 46, 14, 54, 22, 62, 30,
        37, 5, 45, 13, 53, 21, 61, 29,
        36, 4, 44, 12, 52, 20, 60, 28,
        35, 3, 43, 11, 51, 19, 59, 27,
        34, 2, 42, 10, 50, 18, 58, 26,
        33, 1, 41,  9, 49, 17, 57, 25
    };

    private static final int[] E = {
        32,  1,  2,  3,  4,  5,
         4,  5,  6,  7,  8,  9,
         8,  9, 10, 11, 12, 13,
        12, 13, 14, 15, 16, 17,
        16, 17, 18, 19, 20, 21,
        20, 21, 22, 23, 24, 25,
        24, 25, 26, 27, 28, 29,
        28, 29, 30, 31, 32,  1
    };

    private static final int[] P = {
        16,  7, 20, 21, 29, 12, 28, 17,
         1, 15, 23, 26,  5, 18, 31, 10,
         2,  8, 24, 14, 32, 27,  3,  9,
        19, 13, 30,  6, 22, 11,  4, 25
    };

    private static final int[] PC1 = {
        57, 49, 41, 33, 25, 17,  9,
         1, 58, 50, 42, 34, 26, 18,
        10,  2, 59, 51, 43, 35, 27,
        19, 11,  3, 60, 52, 44, 36,
        63, 55, 47, 39, 31, 23, 15,
         7, 62, 54, 46, 38, 30, 22,
        14,  6, 61, 53, 45, 37, 29,
        21, 13,  5, 28, 20, 12,  4
    };

    private static final int[] PC2 = {
        14, 17, 11, 24,  1,  5,
         3, 28, 15,  6, 21, 10,
        23, 19, 12,  4, 26,  8,
        16,  7, 27, 20, 13,  2,
        41, 52, 31, 37, 47, 55,
        30, 40, 51, 45, 33, 48,
        44, 49, 39, 56, 34, 53,
        46, 42, 50, 36, 29, 32
    };

    private static final int[] SHIFTS = {
        1, 1, 2, 2, 2, 2, 2, 2,
        1, 2, 2, 2, 2, 2, 2, 1
    };

    private static final int[][][] S = {
        {
            {14, 4,13, 1, 2,15,11, 8, 3,10, 6,12, 5, 9, 0, 7},
            { 0,15, 7, 4,14, 2,13, 1,10, 6,12,11, 9, 5, 3, 8},
            { 4, 1,14, 8,13, 6, 2,11,15,12, 9, 7, 3,10, 5, 0},
            {15,12, 8, 2, 4, 9, 1, 7, 5,11, 3,14,10, 0, 6,13}
        },
        {
            {15, 1, 8,14, 6,11, 3, 4, 9, 7, 2,13,12, 0, 5,10},
            { 3,13, 4, 7,15, 2, 8,14,12, 0, 1,10, 6, 9,11, 5},
            { 0,14, 7,11,10, 4,13, 1, 5, 8,12, 6, 9, 3, 2,15},
            {13, 8,10, 1, 3,15, 4, 2,11, 6, 7,12, 0, 5,14, 9}
        },
        {
            {10, 0, 9,14, 6, 3,15, 5, 1,13,12, 7,11, 4, 2, 8},
            {13, 7, 0, 9, 3, 4, 6,10, 2, 8, 5,14,12,11,15, 1},
            {13, 6, 4, 9, 8,15, 3, 0,11, 1, 2,12, 5,10,14, 7},
            { 1,10,13, 0, 6, 9, 8, 7, 4,15,14, 3,11, 5, 2,12}
        },
        {
            { 7,13,14, 3, 0, 6, 9,10, 1, 2, 8, 5,11,12, 4,15},
            {13, 8,11, 5, 6,15, 0, 3, 4, 7, 2,12, 1,10,14, 9},
            {10, 6, 9, 0,12,11, 7,13,15, 1, 3,14, 5, 2, 8, 4},
            { 3,15, 0, 6,10, 1,13, 8, 9, 4, 5,11,12, 7, 2,14}
        },
        {
            { 2,12, 4, 1, 7,10,11, 6, 8, 5, 3,15,13, 0,14, 9},
            {14,11, 2,12, 4, 7,13, 1, 5, 0,15,10, 3, 9, 8, 6},
            { 4, 2, 1,11,10,13, 7, 8,15, 9,12, 5, 6, 3, 0,14},
            {11, 8,12, 7, 1,14, 2,13, 6,15, 0, 9,10, 4, 5, 3}
        },
        {
            {12, 1,10,15, 9, 2, 6, 8, 0,13, 3, 4,14, 7, 5,11},
            {10,15, 4, 2, 7,12, 9, 5, 6, 1,13,14, 0,11, 3, 8},
            { 9,14,15, 5, 2, 8,12, 3, 7, 0, 4,10, 1,13,11, 6},
            { 4, 3, 2,12, 9, 5,15,10,11,14, 1, 7, 6, 0, 8,13}
        },
        {
            { 4,11, 2,14,15, 0, 8,13, 3,12, 9, 7, 5,10, 6, 1},
            {13, 0,11, 7, 4, 9, 1,10,14, 3, 5,12, 2,15, 8, 6},
            { 1, 4,11,13,12, 3, 7,14,10,15, 6, 8, 0, 5, 9, 2},
            { 6,11,13, 8, 1, 4,10, 7, 9, 5, 0,15,14, 2, 3,12}
        },
        {
            {13, 2, 8, 4, 6,15,11, 1,10, 9, 3,14, 5, 0,12, 7},
            { 1,15,13, 8,10, 3, 7, 4,12, 5, 6,11, 0,14, 9, 2},
            { 7,11, 4, 1, 9,12,14, 2, 0, 6,10,13,15, 3, 5, 8},
            { 2, 1,14, 7, 4,10, 8,13,15,12, 9, 0, 3, 5, 6,11}
        }
    };

    private final long[] roundKeys;

    public DES(byte[] key) {
        if (key == null || key.length != 8) {
            throw new IllegalArgumentException("Key must be 8 bytes (64 bits)");
        }
        this.roundKeys = generateRoundKeys(bytesToLong(key));
    }

    public byte[] encryptBlock(byte[] block) {
        return longToBytes(processBlock(bytesToLong(block), false));
    }

    public byte[] decryptBlock(byte[] block) {
        return longToBytes(processBlock(bytesToLong(block), true));
    }

    public byte[] encryptEcb(byte[] plaintext) {
        byte[] padded = pkcs5Pad(plaintext);
        byte[] out = new byte[padded.length];
        for (int i = 0; i < padded.length; i += 8) {
            byte[] enc = encryptBlock(slice(padded, i, 8));
            System.arraycopy(enc, 0, out, i, 8);
        }
        return out;
    }

    public byte[] decryptEcb(byte[] ciphertext) {
        if (ciphertext.length == 0 || ciphertext.length % 8 != 0) {
            throw new IllegalArgumentException("Ciphertext length must be a positive multiple of 8");
        }
        byte[] out = new byte[ciphertext.length];
        for (int i = 0; i < ciphertext.length; i += 8) {
            byte[] dec = decryptBlock(slice(ciphertext, i, 8));
            System.arraycopy(dec, 0, out, i, 8);
        }
        return pkcs5Unpad(out);
    }

    private long processBlock(long block, boolean decrypt) {
        long permuted = permute(block, IP, 64);
        int left  = (int) (permuted >>> 32);
        int right = (int) (permuted & 0xFFFFFFFFL);

        for (int round = 0; round < 16; round++) {
            long key = decrypt ? roundKeys[15 - round] : roundKeys[round];
            int newRight = left ^ feistel(right, key);
            left = right;
            right = newRight;
        }

        long preOutput = ((long) (right & 0xFFFFFFFFL) << 32) | (left & 0xFFFFFFFFL);
        return permute(preOutput, FP, 64);
    }

    private int feistel(int right, long roundKey) {
        long expanded = permute(right & 0xFFFFFFFFL, E, 32);
        long xored = expanded ^ roundKey;

        int output = 0;
        for (int i = 0; i < 8; i++) {
            int sixBits = (int) ((xored >>> (42 - i * 6)) & 0x3F);
            int row = ((sixBits & 0x20) >>> 4) | (sixBits & 0x01);
            int col = (sixBits >>> 1) & 0x0F;
            output = (output << 4) | S[i][row][col];
        }

        return (int) permute(output & 0xFFFFFFFFL, P, 32);
    }

    private long[] generateRoundKeys(long key) {
        long permuted = permute(key, PC1, 64);
        int c = (int) ((permuted >>> 28) & 0x0FFFFFFF);
        int d = (int) (permuted & 0x0FFFFFFF);

        long[] keys = new long[16];
        for (int i = 0; i < 16; i++) {
            c = leftRotate28(c, SHIFTS[i]);
            d = leftRotate28(d, SHIFTS[i]);
            long combined = (((long) c) << 28) | (d & 0x0FFFFFFFL);
            keys[i] = permute(combined, PC2, 56);
        }
        return keys;
    }

    private static int leftRotate28(int value, int shift) {
        return ((value << shift) | (value >>> (28 - shift))) & 0x0FFFFFFF;
    }

    private static long permute(long input, int[] table, int inputBits) {
        long output = 0;
        for (int i = 0; i < table.length; i++) {
            int bit = (int) ((input >>> (inputBits - table[i])) & 1);
            output = (output << 1) | bit;
        }
        return output;
    }

    private static long bytesToLong(byte[] bytes) {
        long result = 0;
        for (int i = 0; i < 8; i++) {
            result = (result << 8) | (bytes[i] & 0xFFL);
        }
        return result;
    }

    private static byte[] longToBytes(long value) {
        byte[] out = new byte[8];
        for (int i = 7; i >= 0; i--) {
            out[i] = (byte) (value & 0xFF);
            value >>>= 8;
        }
        return out;
    }

    private static byte[] slice(byte[] arr, int offset, int length) {
        byte[] out = new byte[length];
        System.arraycopy(arr, offset, out, 0, length);
        return out;
    }

    private static byte[] pkcs5Pad(byte[] input) {
        int padLen = 8 - (input.length % 8);
        byte[] out = new byte[input.length + padLen];
        System.arraycopy(input, 0, out, 0, input.length);
        for (int i = input.length; i < out.length; i++) {
            out[i] = (byte) padLen;
        }
        return out;
    }

    private static byte[] pkcs5Unpad(byte[] input) {
        int padLen = input[input.length - 1] & 0xFF;
        if (padLen < 1 || padLen > 8) {
            throw new IllegalArgumentException("Invalid PKCS#5 padding");
        }
        for (int i = input.length - padLen; i < input.length; i++) {
            if ((input[i] & 0xFF) != padLen) {
                throw new IllegalArgumentException("Invalid PKCS#5 padding");
            }
        }
        byte[] out = new byte[input.length - padLen];
        System.arraycopy(input, 0, out, 0, out.length);
        return out;
    }

    public static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static byte[] hexToBytes(String hex) {
        String clean = hex.replaceAll("\\s+", "");
        if (clean.length() % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have even length");
        }
        byte[] out = new byte[clean.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(clean.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
}
