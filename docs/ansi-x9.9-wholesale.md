# 🏦 ANSI X9.9 — Wholesale MAC Algorithm

> A technical guide to the ANSI X9.9 Wholesale Message Authentication Code: the plain DES CBC-MAC that bank-to-bank systems used first, its mathematics step by step, the official FIPS 113 test example, why it is no longer safe, and how ANSI X9.19 fixed it.

> [!TIP]
> **Part of the [MAC gateway](https://github.com/Mr-Alireza82/MAC).** Its Java library calculates and verifies this MAC in two ways — the standard way and step by step — with every value of this article as a test. Its successor is [ANSI X9.19 — Retail MAC](ansi-x9.19-retail.md); read that one first if you are new to MACs, because this article reuses its notation.

> [!NOTE]
> Boxes marked ▶ are closed to keep the article short. Click one to open it; nothing in them is needed to follow the main line.

---

## Table of Contents

1. [Introduction — Wholesale and Retail](#1-introduction--wholesale-and-retail)
2. [What Is ANSI X9.9?](#2-what-is-ansi-x99)
3. [Terminology and Key](#3-terminology-and-key)
4. [ANSI X9.9 — Step by Step](#4-ansi-x99--step-by-step)
   - [Step 1 — Prepare the Message](#step-1--prepare-the-message)
   - [Step 2 — Chain the Blocks](#step-2--chain-the-blocks)
   - [Step 3 — The MAC Is the Last Chaining Value](#step-3--the-mac-is-the-last-chaining-value)
5. [Complete Mathematical Representation](#5-complete-mathematical-representation)
6. [The Official Example — FIPS PUB 113](#6-the-official-example--fips-pub-113)
7. [Why X9.9 Is No Longer Safe](#7-why-x99-is-no-longer-safe)
   - [7.1. A 56-bit Key](#71-a-56-bit-key)
   - [7.2. Forging a MAC Without the Key](#72-forging-a-mac-without-the-key)
8. [From X9.9 to X9.19](#8-from-x99-to-x919)
9. [Calculating It in Java](#9-calculating-it-in-java)
10. [Conclusion](#10-conclusion)

---

## 1. Introduction — Wholesale and Retail

In banking, **wholesale** means money moving **between institutions**: interbank funds transfers, settlement messages, large payments. **Retail** means money moving between a bank and **its customers**: POS terminals, ATMs, card payments.

In 1982 the American banking standards committee published **ANSI X9.9**, *Financial Institution Message Authentication (Wholesale)*, to protect wholesale messages against changes on the line. In 1985 the U.S. government adopted the same algorithm as **FIPS PUB 113**, *Computer Data Authentication*.

| Year | Event |
|---|---|
| 1977 | DES published (FIPS 46) |
| 1982 | ANSI X9.9 — the wholesale MAC, built on DES |
| 1985 | FIPS PUB 113 — the same algorithm for U.S. government data |
| 1986 | ANSI X9.19 — the retail MAC, X9.9 plus a stronger final step |
| 1999 | ANSI X9.9 withdrawn |
| 2008 | FIPS PUB 113 withdrawn |

X9.9 is still worth knowing: it **is** the chain inside X9.19, old interbank and host systems still speak it, and its weaknesses explain every design choice of the algorithms that came after it.

---

## 2. What Is ANSI X9.9?

ANSI X9.9 is a **CBC-MAC with single DES**: the message is chained through DES in CBC mode with an all-zero IV, and the MAC is the **last** chaining value. Nothing else.

It is known today as **ISO/IEC 9797-1 MAC Algorithm 1** with DES as the block cipher.

| Property | Value |
|---|---|
| Block cipher | DES |
| Key | One 8-byte DES key $K$ (56 effective bits) |
| IV | `0000000000000000` |
| Block size | 8 bytes |
| Padding | Zero bytes (ISO/IEC 9797-1 padding method 1) |
| Final step | None |
| MAC | $H_n$, 8 bytes; often sent as its leftmost 4 bytes |

Compared with the retail MAC, it is the same picture **without the last two boxes**:

```text
          M1               M2                     Mn
          │                │                      │
 zeros ─► XOR     ┌──────► XOR      ┌── … ──────► XOR
          │       │        │        │             │
        E(K)      │      E(K)       │           E(K)
          │       │        │        │             │
          H1 ─────┘        H2 ──────┘             Hn ══► MAC
```

---

## 3. Terminology and Key

The notation is the same as in the [X9.19 article](ansi-x9.19-retail.md#3-terminology-and-notation): $M_i$ are message blocks, $H_i$ chaining values, $E_K$ DES encryption and $\oplus$ XOR.

There is **one** key:

```text
K = 0123456789ABCDEF
```

This is the same value as $K_1$ of the retail example, chosen on purpose so the two articles can be compared line by line. It holds 64 stored bits, of which 8 are parity bits, so its effective length is **56 bits**.

> [!IMPORTANT]
> The example key is a demonstration value. Never use hardcoded demonstration keys in a production system.

---

## 4. ANSI X9.9 — Step by Step

We authenticate the same message as the retail article: `PAYMENT123`.

### Step 1 — Prepare the Message

`PAYMENT123` is 10 bytes: `5041594D454E54313233`. Zero padding adds 6 bytes of `00` to reach 16:

| Block | Hexadecimal Value |
|---|---|
| M1 | `5041594D454E5431` |
| M2 | `3233000000000000` |

### Step 2 — Chain the Blocks

$$\boxed{H_0 = 0000000000000000 \qquad H_i = E_K(M_i \oplus H_{i-1})}$$

| Step | Operation | Result |
|---|---|---|
| 1 | $X_1 = M_1 \oplus H_0$ | `5041594D454E5431` |
| 2 | $H_1 = E_K(X_1)$ | `355227E11D967D54` |
| 3 | $X_2 = M_2 \oplus H_1$ | `076127E11D967D54` |
| 4 | $H_2 = E_K(X_2)$ | `775332C133888CD3` |

<details>
<summary>▶ The XOR of step 3 byte by byte</summary>

| Byte | M2 | H1 | XOR Result |
|---:|---:|---:|---:|
| 1 | `32` | `35` | `07` |
| 2 | `33` | `52` | `61` |
| 3 | `00` | `27` | `27` |
| 4 | `00` | `E1` | `E1` |
| 5 | `00` | `1D` | `1D` |
| 6 | `00` | `96` | `96` |
| 7 | `00` | `7D` | `7D` |
| 8 | `00` | `54` | `54` |

</details>

These rows are identical to steps 3 and 4 of the [retail article](ansi-x9.19-retail.md#6-ansi-x919--detailed-mathematical-explanation), because both chain with single DES under the same key.

### Step 3 — The MAC Is the Last Chaining Value

There is no final transformation:

$$\boxed{MAC = H_n = H_2}$$

```text
MAC (8 bytes)   = 775332C133888CD3
MAC (4 bytes)   = 775332C1
```

Change one character — `PAYMENT923` — and the MAC becomes `5F7A645877F32BA1`.

---

## 5. Complete Mathematical Representation

### Inputs

- $M$: the message, $K$: one DES key, $IV = 0000000000000000$.

### Preparation

$$M' = P_1(M) = M_1 \parallel M_2 \parallel \cdots \parallel M_n$$

where $P_1$ is padding method 1: append `00` bytes up to a multiple of 8 (nothing if it already is one).

### Chaining

$$H_0 = IV \qquad H_i = E_K(M_i \oplus H_{i-1}) \quad (i = 1, \dots, n)$$

### Output

$$\boxed{MAC = H_n}$$

optionally truncated to its leftmost $t$ bytes ($4 \le t \le 8$).

Written out for three blocks, the MAC is one nested expression:

$$MAC = E_K(M_3 \oplus E_K(M_2 \oplus E_K(M_1)))$$

---

## 6. The Official Example — FIPS PUB 113

FIPS PUB 113 publishes one test example, and every correct X9.9 implementation must reproduce it.

| Parameter | Value |
|---|---|
| Key | `0123456789ABCDEF` |
| Text | `7654321 Now is the time for ` (28 ASCII characters, with the trailing space) |
| Text in hex | `37363534333231204E6F77206973207468652074696D6520666F7220` |
| Padding | 4 zero bytes, to 32 bytes |
| MAC | `F1D30F68` (leftmost 4 bytes) |

| $i$ | $M_i$ | $M_i \oplus H_{i-1}$ | $H_i = E_K(\cdot)$ |
|---|---|---|---|
| 1 | `3736353433323120` (`7654321 `) | `3736353433323120` | `21FB193693A16C28` |
| 2 | `4E6F772069732074` (`Now is t`) | `6F946E16FAD24C5C` | `6C463F0CB7167A6F` |
| 3 | `68652074696D6520` (`he time `) | `04231F78DE7B1F4F` | `956EE891E889D91E` |
| 4 | `666F722000000000` (`for ` + padding) | `F3019AB1E889D91E` | `F1D30F6849312CA4` |

$H_4$ = `F1D30F6849312CA4`; its leftmost 4 bytes, `F1D30F68`, are the published MAC.

<details>
<summary>▶ Check it with OpenSSL</summary>

A CBC encryption with a zero IV and no padding produces exactly the chaining values; the last 8 bytes are the MAC. This requires OpenSSL with its legacy DES provider.

```bash
printf '7654321 Now is the time for \0\0\0\0' | openssl enc -des-cbc \
  -K 0123456789ABCDEF -iv 0000000000000000 \
  -nopad -provider legacy -provider default | xxd -p -c 8
# 21fb193693a16c28
# 6c463f0cb7167a6f
# 956ee891e889d91e
# f1d30f6849312ca4   <- the MAC
```

</details>

---

## 7. Why X9.9 Is No Longer Safe

### 7.1. A 56-bit Key

The whole MAC rests on one DES key. Since 1998, special hardware can try all $2^{56}$ DES keys in days, and today it is far faster. An attacker who has **one** message with its MAC can test keys offline until one gives the same MAC — and then sign any message.

### 7.2. Forging a MAC Without the Key

A plain CBC-MAC has a second, structural weakness: it is safe only when every message has the **same, fixed length**. If messages of different lengths are accepted, an attacker can build a new valid message from an old one **without the key and without any calculation of DES**.

Suppose the attacker has seen a one-block message and its MAC:

```text
M1 = 5041594D454E5431            T = E_K(M1) = 355227E11D967D54
```

They build a two-block message whose second block is $M_1 \oplus T$:

```text
M1 ⊕ T = 5041594D454E5431 ⊕ 355227E11D967D54 = 65137EAC58D82965

Forged message = 5041594D454E5431 65137EAC58D82965
```

The receiver calculates:

| $i$ | $M_i$ | $M_i \oplus H_{i-1}$ | $H_i$ |
|---|---|---|---|
| 1 | `5041594D454E5431` | `5041594D454E5431` | `355227E11D967D54` = $T$ |
| 2 | `65137EAC58D82965` | `5041594D454E5431` | `355227E11D967D54` = $T$ |

$$H_2 = E_K\big((M_1 \oplus T) \oplus T\big) = E_K(M_1) = T$$

The XOR with $T$ cancels the chaining value, the second block "restarts" the chain, and the old MAC $T$ is valid for the new message. The receiver accepts it.

> [!WARNING]
> This works because the attacker **knows $H_n$**: in X9.9, the MAC *is* the last chaining value. Fixed-length message formats and strict field checks make the trick hard to use in practice, but the algorithm itself does not stop it.

---

## 8. From X9.9 to X9.19

ANSI X9.19 keeps the cheap single-DES chain and adds one final step with a second key:

$$\text{X9.9:}\quad MAC = H_n \qquad\qquad \text{X9.19:}\quad MAC = E_{K_1}(D_{K_2}(H_n))$$

That one step fixes both problems of section 7:

| Weakness | X9.9 | X9.19 |
|---|---|---|
| Key search | One 56-bit key | The final step needs $K_1$ and $K_2$: plain exhaustive search grows from $2^{56}$ to $2^{112}$ |
| Forgery of section 7.2 | Works: the MAC is $H_n$ | Fails: the MAC is not $H_n$, so $M_1 \oplus MAC$ does not cancel the chain |

Repeating the forgery against X9.19 with $K_1 K_2$ = `0123456789ABCDEF FEDCBA9876543210`: the one-block MAC of $M_1$ is `818CC978EC2BCBD2`, and the "forged" message `5041594D454E5431 D1CD9035A9659FE3` has the MAC `AD6D1BD1073559C4` — not the same, so it is rejected.

X9.19 is not perfect either: published attacks recover its keys from about $2^{32}$ known messages with their MACs plus a few times $2^{56}$ DES operations, which is why new designs move to **AES-CMAC**. But it was a large step up for two extra DES operations per message.

> [!TIP]
> With $K_1 = K_2$, the final step cancels out and X9.19 **becomes** X9.9: $E_{K}(D_{K}(H_n)) = H_n$. That is how a retail system could still talk to an X9.9 partner, and why the two keys must be different in practice.

---

## 9. Calculating It in Java

The [MAC library](https://github.com/Mr-Alireza82/MAC#9-using-the-library) reproduces every value of this article:

```java
byte[] key = ByteEncoding.fromHex("0123456789ABCDEF");
Mac x99 = Mac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.ISO_9797_1_METHOD_1);

ByteEncoding.toHex(x99.calculate(key, "PAYMENT123".getBytes(StandardCharsets.US_ASCII)));
// "775332C133888CD3"   (section 4)

byte[] fips = "7654321 Now is the time for ".getBytes(StandardCharsets.US_ASCII);
ByteEncoding.toHex(x99.calculate(key, fips, 4));
// "F1D30F68"           (section 6)

SimpleMac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.ISO_9797_1_METHOD_1)
        .calculateWithSteps(key, fips).chaining();
// [21FB193693A16C28, 6C463F0CB7167A6F, 956EE891E889D91E, F1D30F6849312CA4]
```

---

## 10. Conclusion

ANSI X9.9 is the simplest member of the CBC-MAC family:

$$\boxed{MAC = H_n, \qquad H_i = E_K(M_i \oplus H_{i-1}), \qquad H_0 = 0}$$

1. Pad the message with zero bytes to whole 8-byte blocks.
2. XOR each block with the previous chaining value and DES-encrypt it with $K$.
3. The last chaining value is the MAC, often sent as its leftmost 4 bytes.

Its single 56-bit key and its "the MAC is the chain" design are both broken today, so use it only to talk to systems that still require it. Its successor, [ANSI X9.19](ansi-x9.19-retail.md), runs the same chain and adds one final step; together they explain every DES-based MAC you will meet in payment systems.

---

## References and Further Reading

- ANSI X9.9 — Financial Institution Message Authentication (Wholesale) (withdrawn)
- [FIPS PUB 113 — Computer Data Authentication](https://csrc.nist.gov/pubs/fips/113/final) (withdrawn; the test example of section 6)
- ISO/IEC 9797-1 — Message Authentication Codes (MACs), Part 1: Mechanisms using a block cipher (MAC Algorithm 1)
- [NIST SP 800-38B — The CMAC Mode for Authentication](https://csrc.nist.gov/pubs/sp/800/38/b/upd1/final)

**Related articles:**
- [MAC — Message Authentication Codes for Payment Systems](https://github.com/Mr-Alireza82/MAC) *(the gateway this article belongs to)*
- [ANSI X9.19 — Retail MAC Algorithm](ansi-x9.19-retail.md) *(this chain plus a final step)*
- [DES and Triple DES — Data Encryption Standard](https://github.com/Mr-Alireza82/DES) *(CBC mode is its section 20)*
- [XOR — Exclusive OR](https://github.com/Mr-Alireza82/XOR)
- [Base Conversion — Bits, Bytes and the Four Number Bases](https://github.com/Mr-Alireza82/Base-Conversion)
