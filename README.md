# 🛡️ MAC — Message Authentication Codes for Payment Systems

> One gateway for the DES-based MAC algorithms that payment systems use: ANSI X9.9 (wholesale), ANSI X9.19 (retail) and Triple DES CBC-MAC. What they have in common, where they differ, how padding, truncation and verification work, and a Java 17 library that calculates them in two ways — the standard way and the paper way.

> [!NOTE]
> **Prerequisites:** this article builds on [DES and Triple DES](https://github.com/Mr-Alireza82/DES) (especially its part on CBC and padding), which builds on [XOR](https://github.com/Mr-Alireza82/XOR) and [Base Conversion](https://github.com/Mr-Alireza82/Base-Conversion).

This page is the **gateway**: what the MAC algorithms share, how they differ, and how to use the library. Each algorithm with its full mathematics and worked examples has its own article:

| Algorithm article | What it covers |
|---|---|
| 🏦 [ANSI X9.9 — Wholesale MAC](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md) | The plain DES CBC-MAC step by step, the official FIPS 113 example, why it is broken (key search and forgery) |
| 🔐 [ANSI X9.19 — Retail MAC](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md) | The ISO 8583 MAC step by step: padding, chaining, the final $E_{K_1}(D_{K_2}(\cdot))$ step, implementation rules |

---

## Table of Contents

1. [Why a MAC — in One Minute](#1-why-a-mac--in-one-minute)
2. [One Family: CBC-MAC](#2-one-family-cbc-mac)
3. [The Three Algorithms](#3-the-three-algorithms)
   - [3.1. ANSI X9.9 — Wholesale MAC](#31-ansi-x99--wholesale-mac)
   - [3.2. ANSI X9.19 — Retail MAC](#32-ansi-x919--retail-mac)
   - [3.3. Triple DES CBC-MAC](#33-triple-des-cbc-mac)
4. [One Message, Three MACs](#4-one-message-three-macs)
5. [Padding](#5-padding)
6. [Truncation](#6-truncation)
7. [Verification](#7-verification)
8. [MACs in ISO 8583](#8-macs-in-iso-8583)
9. [Using the Library](#9-using-the-library)
   - [9.1. Classes](#91-classes)
   - [9.2. Example](#92-example)
   - [9.3. Rules](#93-rules)
   - [9.4. How It Is Tested](#94-how-it-is-tested)
10. [Cheat Sheet](#10-cheat-sheet)
11. [Conclusion](#11-conclusion)

<details>
<summary>▶ Chapters of the algorithm articles</summary>

**[🏦 ANSI X9.9 — Wholesale MAC](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md)**

1. [Introduction — Wholesale and Retail](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#1-introduction--wholesale-and-retail)
2. [What Is ANSI X9.9?](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#2-what-is-ansi-x99)
3. [Terminology and Key](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#3-terminology-and-key)
4. [ANSI X9.9 — Step by Step](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#4-ansi-x99--step-by-step)
5. [Complete Mathematical Representation](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#5-complete-mathematical-representation)
6. [The Official Example — FIPS PUB 113](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#6-the-official-example--fips-pub-113)
7. [Why X9.9 Is No Longer Safe](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#7-why-x99-is-no-longer-safe)
8. [From X9.9 to X9.19](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#8-from-x99-to-x919)
9. [Calculating It in Java](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#9-calculating-it-in-java)
10. [Conclusion](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md#10-conclusion)

**[🔐 ANSI X9.19 — Retail MAC](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md)**

1. [Introduction — Why Do We Need a MAC?](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#1-introduction--why-do-we-need-a-mac)
2. [What Is ANSI X9.19 Retail MAC?](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#2-what-is-ansi-x919-retail-mac)
3. [Terminology and Notation](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#3-terminology-and-notation)
4. [Understanding the Cryptographic Components](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#4-understanding-the-cryptographic-components)
5. [Key Structure](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#5-key-structure)
6. [ANSI X9.19 — Detailed Mathematical Explanation](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#6-ansi-x919--detailed-mathematical-explanation)
7. [Complete Mathematical Representation](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#7-complete-mathematical-representation)
8. [Complete Numerical Example — From Message to MAC](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#8-complete-numerical-example--from-message-to-mac)
9. [Important Implementation Considerations](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#9-important-implementation-considerations)
10. [Calculating It in Java](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#10-calculating-it-in-java)
11. [Conclusion](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#11-conclusion)

</details>

---

## 1. Why a MAC — in One Minute

A terminal sends `amount = 1000`. An attacker on the line changes it to `9000`. Encryption alone would not stop that: an attacker can change encrypted bytes too, without knowing what they mean.

A **Message Authentication Code** is a short value calculated from the **message** and a **secret key**:

| | Sender | Receiver |
|---|---|---|
| 1 | Calculates MAC from message + key | Receives message + MAC |
| 2 | Sends message + MAC | Calculates its own MAC from the received message + the same key |
| 3 | | Same MAC → accept. Different → reject. |

Changing even one bit of the message changes the MAC, and without the key nobody can calculate the new, matching MAC. A MAC gives **integrity** (nothing was changed) and **authenticity** (it came from someone holding the key). It does **not** hide the message.

---

## 2. One Family: CBC-MAC

All three algorithms in this gateway are **CBC-MACs**, defined together in **ISO/IEC 9797-1**. They share one engine — DES in CBC mode with an IV of eight zero bytes *[[DES §20](https://github.com/Mr-Alireza82/DES#20-cbc--blocks-in-a-chain)]* — and keep only the **last** block:

$$H_0 = 0000000000000000 \qquad H_i = E_K(M_i \oplus H_{i-1}) \qquad i = 1 \dots n$$

```text
          M1               M2                     Mn
          │                │                      │
 zeros ─► XOR     ┌──────► XOR      ┌── … ──────► XOR
          │       │        │        │             │
        E(K)      │      E(K)       │           E(K)
          │       │        │        │             │
          H1 ─────┘        H2 ──────┘             Hn ──► final step ──► MAC
```

Every $H_i$ depends on all blocks before it, so $H_n$ is a fingerprint of the whole message. The algorithms differ only in **the block cipher** used in the chain and in **the final step**.

---

## 3. The Three Algorithms

| Gateway name | Standard | Chain uses | Final step | Key | Status |
|---|---|---|---|---|---|
| `ANSI_X9_9_WHOLESALE` | ANSI X9.9, ISO/IEC 9797-1 MAC algorithm 1 | DES with $K$ | none: $MAC = H_n$ | 8 bytes | Legacy; single DES is broken |
| `ANSI_X9_19_RETAIL` | ANSI X9.19, ISO/IEC 9797-1 MAC algorithm 3 | DES with $K_1$ | $MAC = E_{K_1}(D_{K_2}(H_n))$ | 16 bytes $K_1 \parallel K_2$ | The common ISO 8583 MAC |
| `TRIPLE_DES_CBC_MAC` | ISO/IEC 9797-1 MAC algorithm 1 | Triple DES on every block | none: $MAC = H_n$ | 16 or 24 bytes | Used where every step must be TDES |

### 3.1. ANSI X9.9 — Wholesale MAC

The first and simplest: the DES CBC chain under one 8-byte key, and the MAC **is** the last chaining value, $MAC = H_n$. Published in 1982 for bank-to-bank ("wholesale") messages and as FIPS PUB 113 in 1985; withdrawn in 1999. Its 56-bit key can be searched, and because the MAC is $H_n$, a valid MAC can even be forged for a longer message without the key.

📖 **Full article:** [ANSI X9.9 — Wholesale MAC](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md) — step by step, the official FIPS 113 example (`F1D30F68`), and the forgery worked out.

### 3.2. ANSI X9.19 — Retail MAC

The same single-DES chain under $K_1$, plus one final step with a second key: $MAC = E_{K_1}(D_{K_2}(H_n))$. "Wholesale" links could afford Triple DES hardware on every block; "retail" terminals in the 1980s–90s could not. X9.19 runs cheap single DES along the whole chain and spends Triple DES strength only once, on the last block: $E_{K_1}(D_{K_2}(\cdot))$ applied to $H_n$ is the last two thirds of a Triple DES encryption. The result is much stronger than X9.9 for the price of two extra DES operations, and it is still the usual MAC of ISO 8583 hosts.

📖 **Full article:** [ANSI X9.19 — Retail MAC](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md) — padding, chaining and the final step with every intermediate value, the full mathematics, and the implementation rules.

### 3.3. Triple DES CBC-MAC

The chain itself runs Triple DES on **every** block, and the MAC is $H_n$. It costs three DES operations per block instead of one, which is no problem for modern hardware; it is used where a specification requires Triple DES throughout. Being a plain CBC-MAC, it shares X9.9's rule that messages must have a fixed or otherwise unambiguous length. It is the same construction as X9.9 with a stronger block cipher, so it has no separate article: [§4](#4-one-message-three-macs) shows it next to the other two.

> [!TIP]
> With $K_1 = K_2$, the final step cancels out ($E_{K_1}(D_{K_1}(H_n)) = H_n$) and X9.19 equals X9.9. The same holds for Triple DES CBC-MAC with a key $K_1 K_1$. That is how a retail system can still talk to a single-DES partner — and why both keys must be different in practice.

---

## 4. One Message, Three MACs

`PAYMENT123` (`5041594D454E5431 3233`), ISO 9797-1 padding method 1, demonstration keys $K_1$ = `0123456789ABCDEF`, $K_2$ = `FEDCBA9876543210`:

| Step | ANSI X9.9 (key $K_1$) | ANSI X9.19 (key $K_1 K_2$) | TDES CBC-MAC (key $K_1 K_2$) |
|---|---|---|---|
| $M_1$ | `5041594D454E5431` | `5041594D454E5431` | `5041594D454E5431` |
| $M_2$ (padded) | `3233000000000000` | `3233000000000000` | `3233000000000000` |
| $H_1$ | `355227E11D967D54` | `355227E11D967D54` | `818CC978EC2BCBD2` |
| $M_2 \oplus H_1$ | `076127E11D967D54` | `076127E11D967D54` | `B3BFC978EC2BCBD2` |
| $H_2$ | `775332C133888CD3` | `775332C133888CD3` | `9CC743127A0A7C8D` |
| $D_{K_2}(H_2)$ | — | `5686442BF278651D` | — |
| **MAC** | **`775332C133888CD3`** | **`89FA1AAA2C6E27ED`** | **`9CC743127A0A7C8D`** |

The X9.9 and X9.19 chains are identical — both use single DES with $K_1$ — and the X9.19 column is exactly the worked example of the [Retail MAC article](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md#8-complete-numerical-example--from-message-to-mac). Only the final step makes them differ.

**Tamper test.** Change the amount `123` to `923`: the X9.19 MAC becomes `0CE034A8148456D0` — nothing in common with `89FA1AAA2C6E27ED`.

---

## 5. Padding

The chain needs whole 8-byte blocks, so the message is padded first *[[DES §18](https://github.com/Mr-Alireza82/DES#18-padding)]*. The padding method is part of the agreement with the other side: a different method gives a different MAC.

| Padding | Last block of `PAYMENT123` | X9.19 MAC |
|---|---|---|
| ISO/IEC 9797-1 method 1 (zeros) | `3233000000000000` | `89FA1AAA2C6E27ED` |
| ISO/IEC 9797-1 method 2 (`80` then zeros) | `3233800000000000` | `DF44C341CF903EB0` |

Method 1 is the usual choice for ISO 8583 MACs: the receiver never has to remove it, it only recalculates. Its one weakness — `ABC` and `ABC 00` give the same padded data — is harmless when the message format fixes every length, as ISO 8583 does. Use method 2 when it does not. Padding `NONE` is accepted only for data that is already whole blocks; an empty message with no padding is rejected, because there is no block to authenticate.

---

## 6. Truncation

The full MAC is 8 bytes. Many protocols send only the **leftmost 4 bytes** (for example `89FA1AAA`), sometimes 6. Shorter MACs leave less room in a message but are easier to guess; 4 bytes means a 1 in about 4.3 billion chance per try, which is acceptable only because a switch rejects and logs every wrong MAC.

| Length | X9.19 MAC of `PAYMENT123` |
|---|---|
| 8 bytes | `89FA1AAA2C6E27ED` |
| 4 bytes | `89FA1AAA` |

The library accepts 4 to 8 bytes and always keeps the **leftmost** bytes.

---

## 7. Verification

The receiver never "decrypts" a MAC. It recalculates it from the received message and compares:

1. Rebuild exactly the same bytes the sender authenticated (same fields, same encoding).
2. Calculate the MAC with the same algorithm, key and padding.
3. Compare the leftmost bytes with the received MAC.

> [!IMPORTANT]
> Compare in **constant time**. A normal comparison stops at the first different byte, so it answers faster when the first byte is wrong. By timing many attempts, an attacker can find a valid MAC byte by byte. `verify(...)` uses `MessageDigest.isEqual`, which always looks at every byte.

---

## 8. MACs in ISO 8583

| Item | Typical rule (always confirm in the host's specification) |
|---|---|
| Where | Field 64 (primary MAC, bitmap 1) or field 128 (secondary bitmap) — the last field of the message |
| Over what | The packed message bytes as transmitted, from the MTI up to (not including) the MAC field; some hosts MAC only selected fields |
| Algorithm | Usually ANSI X9.19; newer hosts AES-CMAC |
| Key | A MAC key (TAK) agreed through key exchange, never the PIN key |
| Padding | Usually ISO 9797-1 method 1 |
| Length | 8 bytes, or 4 bytes left-justified |

Two systems calculating "the same MAC" but over a different byte string — an ASCII dump instead of the packed binary message, or a field set to spaces instead of left out — will never agree. Most MAC errors in integration are this, not the algorithm.

---

## 9. Using the Library

Package `io.github.mralireza82.mac`, pure Java 17. It depends on [DES](https://github.com/Mr-Alireza82/DES) (which brings [XOR](https://github.com/Mr-Alireza82/XOR) and [Base Conversion](https://github.com/Mr-Alireza82/Base-Conversion)).

### 9.1. Classes

| Class | Use it for |
|---|---|
| `Mac` | The gateway, the standard way: `Mac.of(algorithm, padding)`, then `calculate` / `verify`. Use this one in real code. |
| `SimpleMac` | The same gateway, the paper way: the chain written out with `SimpleDes` and `Xor`; `calculateWithSteps` returns every row of the [§4](#4-one-message-three-macs) table |
| `MacAlgorithm` | `ANSI_X9_9_WHOLESALE`, `ANSI_X9_19_RETAIL`, `TRIPLE_DES_CBC_MAC` |
| `Padding` (from DES) | `NONE`, `ISO_9797_1_METHOD_1`, `ISO_9797_1_METHOD_2`, `PKCS7` |
| `MacSteps` | The blocks, each $M_i \oplus H_{i-1}$, each $H_i$, the X9.19 final decryption, and the MAC |

### 9.2. Example

```java
byte[] key     = ByteEncoding.fromHex("0123456789ABCDEFFEDCBA9876543210");
byte[] message = "PAYMENT123".getBytes(StandardCharsets.US_ASCII);

// Standard way
Mac mac = Mac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1);
ByteEncoding.toHex(mac.calculate(key, message));                 // "89FA1AAA2C6E27ED"
ByteEncoding.toHex(mac.calculate(key, message, 4));              // "89FA1AAA"
mac.verify(key, message, ByteEncoding.fromHex("89FA1AAA"));      // true (constant time)

// Paper way: same values, every step visible
MacSteps steps = SimpleMac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1)
        .calculateWithSteps(key, message);
steps.chaining();       // ["355227E11D967D54", "775332C133888CD3"]
steps.finalDecrypt();   // Optional["5686442BF278651D"]
steps.mac();            // "89FA1AAA2C6E27ED"
```

### 9.3. Rules

- Keys: X9.9 8 bytes, X9.19 16 bytes, Triple DES CBC-MAC 16 or 24 bytes. Anything else throws `IllegalArgumentException`.
- The IV is always eight zero bytes, as the MAC standards require; it is not a parameter.
- MAC length 4 to 8 bytes, leftmost bytes kept.
- Inputs are never changed; `Mac` and `SimpleMac` are immutable and thread-safe.

### 9.4. How It Is Tested

**How it is tested:** every value of the algorithm articles — the Retail MAC example with each intermediate value, the FIPS PUB 113 / ANSI X9.9 example (`7654321 Now is the time for ` under `0123456789ABCDEF` gives `F1D30F68`) with its whole chain, and the X9.9 forgery that fails against X9.19 — plus the $K_1 = K_2$ equivalences of [§3](#3-the-three-algorithms), truncation and tamper checks, and both ways compared on random keys and messages for every algorithm and padding.

**Run it yourself:** the code is in [`src/main/java`](src/main/java/io/github/mralireza82/mac) and the tests in [`src/test/java`](src/test/java/io/github/mralireza82/mac). With Java 17 or newer installed:

```bash
./gradlew test        # Windows: gradlew.bat test
```

**Use it in your project** (Gradle, through [JitPack](https://jitpack.io/#Mr-Alireza82/MAC)):

```kotlin
repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    implementation("com.github.Mr-Alireza82:MAC:v1.0.0")
}
```

> [!CAUTION]
> In production the MAC key lives in an HSM or the terminal's secure module, which calculates the MAC itself. Use this library for learning, tests, simulators and tools — not to hold production keys.

---

## 10. Cheat Sheet

| Item | Value |
|---|---|
| Chain | $H_0 = 0$, $H_i = E_K(M_i \oplus H_{i-1})$ |
| ANSI X9.9 | $MAC = H_n$, DES, 8-byte key |
| ANSI X9.19 | $MAC = E_{K_1}(D_{K_2}(H_n))$, chain with DES $K_1$, 16-byte key |
| TDES CBC-MAC | $MAC = H_n$, chain with Triple DES |
| Standard | ISO/IEC 9797-1 MAC algorithms 1 and 3 |
| Padding | Usually ISO 9797-1 method 1 (zeros) |
| Length | 8 bytes, often truncated to the leftmost 4 |
| Verify | Recalculate and compare in constant time |
| Example | X9.19 of `PAYMENT123`, keys `0123456789ABCDEF` / `FEDCBA9876543210` = `89FA1AAA2C6E27ED` |

---

## 11. Conclusion

- X9.9, X9.19 and Triple DES CBC-MAC are **one family**: a CBC chain over the padded message with a zero IV, keeping the last block.
- They differ only in the **block cipher in the chain** and the **final step**; X9.19 adds $E_{K_1}(D_{K_2}(\cdot))$ to make a single-DES chain strong.
- Padding, truncation length and the exact bytes covered are part of the **agreement** with the other side.
- Verification is **recalculate and compare in constant time**.
- The next generation is **AES-CMAC** (NIST SP 800-38B), which this gateway is shaped to take as one more algorithm.

---

## References and Further Reading

- ISO/IEC 9797-1 — Message Authentication Codes (MACs), Part 1: Mechanisms using a block cipher
- ANSI X9.19 — Financial Institution Retail Message Authentication
- ANSI X9.9 — Financial Institution Message Authentication (Wholesale) (withdrawn)
- [FIPS PUB 113 — Computer Data Authentication](https://csrc.nist.gov/pubs/fips/113/final) (withdrawn; the X9.9 test example)
- [NIST SP 800-38B — The CMAC Mode for Authentication](https://csrc.nist.gov/pubs/sp/800/38/b/upd1/final)

**Related articles:**

- [ANSI X9.9 — Wholesale MAC Algorithm](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.9-wholesale.md) *(the wholesale MAC step by step)*
- [ANSI X9.19 — Retail MAC Algorithm](https://github.com/Mr-Alireza82/MAC/blob/main/docs/ansi-x9.19-retail.md) *(the Retail MAC step by step)*
- [DES and Triple DES — Data Encryption Standard](https://github.com/Mr-Alireza82/DES)
- [XOR — Exclusive OR](https://github.com/Mr-Alireza82/XOR)
- [Base Conversion — Bits, Bytes and the Four Number Bases](https://github.com/Mr-Alireza82/Base-Conversion)

---

## License

[MIT](LICENSE) — free to use, copy, modify and share, including commercially. Keep the copyright notice.
