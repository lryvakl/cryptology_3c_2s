# Lab 2 — DES (ECB)

A from-scratch Java implementation of the DES block cipher in ECB mode with PKCS#5 padding, an interactive CLI, and JUnit tests.

## Features

- Full DES algorithm: IP/FP, 16 Feistel rounds, 8 S-boxes, key schedule (PC-1, PC-2, left rotations)
- ECB mode with PKCS#5 padding
- 64-bit (8-byte) keys, hex input/output
- Two runtime modes:
  1. **Demo test** — FIPS-46 known-answer block test + full ECB round-trip
  2. **Interactive** — user supplies a key (random or hex) and encrypts/decrypts their own text
- Validated against the FIPS-46 test vector: `key=133457799BBCDFF1`, `pt=0123456789ABCDEF` → `ct=85E813540F0AB405`

## Project structure

```
lab2/
├── pom.xml                                          # Maven config (Java 17, JUnit 5)
├── README.md
└── src/
    ├── main/java/com/cryptology/lab2/
    │   ├── DES.java                                 # DES core + ECB mode
    │   └── Main.java                                # Interactive CLI
    └── test/java/com/cryptology/lab2/
        └── DESTest.java                             # JUnit 5 tests
```

## Requirements

- JDK 17+
- Maven 3.8+

## Commands

| Command            | Description                              |
| ------------------ | ---------------------------------------- |
| `mvn compile`      | Compile sources                          |
| `mvn test`         | Run JUnit tests                          |
| `mvn exec:java`    | Launch the interactive CLI               |
| `mvn package`      | Build the JAR into `target/`             |
| `mvn clean`        | Remove build artifacts                   |

## Tests

`DESTest` covers:

- FIPS-46 known-answer vector (encrypt + decrypt)
- All-zero key/plaintext known vector
- ECB round-trip of an ASCII string
- ECB round-trip of a UTF-8 string (Cyrillic, CJK, emoji)
- Empty input pads to one full block
- Input that is an exact block multiple adds a full padding block
- Identical plaintext blocks produce identical ciphertext blocks (ECB property)
- Different keys produce different ciphertexts
- Invalid key length throws
- Invalid ciphertext length throws
