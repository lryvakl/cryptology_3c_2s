# Lab 1 — RSA

A Java implementation of the RSA public-key cryptosystem with an interactive CLI and JUnit tests.

## Features

- 1024-bit key generation (`p`, `q` via `BigInteger.probablePrime`, `e = 65537`, `d = e⁻¹ mod φ(n)`)
- Encrypt / decrypt of arbitrary UTF-8 strings (hex ciphertext)
- Encrypt / decrypt of raw `BigInteger` numbers
- Two runtime modes:
  1. **Demo test** — runs a pre-built example end-to-end
  2. **Interactive** — user enters their own text and gets the encrypted/decrypted result

## Project structure

```
lab1/
├── pom.xml                                          # Maven config (Java 17, JUnit 5)
├── README.md
└── src/
    ├── main/java/com/cryptology/lab1/
    │   └── RSA.java                                 # RSA implementation + CLI
    └── test/java/com/cryptology/lab1/
        └── RSATest.java                             # JUnit 5 tests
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

`RSATest` covers:

- Round-trip of a numeric message
- Round-trip of an ASCII string
- Round-trip of a UTF-8 string (Cyrillic, CJK, emoji)
- Ciphertext differs from plaintext
- Encrypting a message larger than `n` throws
- Public exponent equals 65537
