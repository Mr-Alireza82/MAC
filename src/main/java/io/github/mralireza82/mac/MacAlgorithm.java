package io.github.mralireza82.mac;

import java.util.Objects;

/**
 * The MAC algorithms of the gateway. All three are CBC-MACs from ISO/IEC 9797-1: the message is encrypted
 * in CBC mode with an IV of zeros and only the last block is kept.
 */
public enum MacAlgorithm {
    /**
     * ANSI X9.9 (wholesale), ISO/IEC 9797-1 MAC algorithm 1 with single DES: the last CBC block is the MAC.
     * 8-byte key. Legacy only: single DES is broken.
     */
    ANSI_X9_9_WHOLESALE(8),
    /**
     * ANSI X9.19 (retail), ISO/IEC 9797-1 MAC algorithm 3: CBC with K1, then the last block is decrypted
     * with K2 and encrypted with K1 again. 16-byte key K1 K2. The common ISO 8583 MAC.
     */
    ANSI_X9_19_RETAIL(16),
    /**
     * ISO/IEC 9797-1 MAC algorithm 1 with Triple DES: every CBC step is Triple DES. 16- or 24-byte key.
     */
    TRIPLE_DES_CBC_MAC(16, 24);

    private final int[] keyLengths;

    MacAlgorithm(int... keyLengths) {
        this.keyLengths = keyLengths;
    }

    void requireKey(byte[] key) {
        Objects.requireNonNull(key, "key");
        for (int length : keyLengths) {
            if (key.length == length) {
                return;
            }
        }
        throw new IllegalArgumentException(this + " needs a key of "
                + (keyLengths.length == 1 ? keyLengths[0] : keyLengths[0] + " or " + keyLengths[1])
                + " bytes, got " + key.length);
    }
}
