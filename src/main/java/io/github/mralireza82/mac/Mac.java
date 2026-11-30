package io.github.mralireza82.mac;

import io.github.mralireza82.des.BlockMode;
import io.github.mralireza82.des.Des;
import io.github.mralireza82.des.DesAlgorithm;
import io.github.mralireza82.des.DesCipher;
import io.github.mralireza82.des.Padding;

import java.util.Arrays;

/**
 * The MAC gateway, the standard way: one entry point for ANSI X9.9, ANSI X9.19 (Retail MAC) and Triple DES
 * CBC-MAC, built on {@link DesCipher} (Java's {@code javax.crypto}). Use this one in real code.
 * {@link SimpleMac} computes the same values with every step visible.
 *
 * <pre>{@code
 * Mac mac = Mac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1);
 * byte[] value = mac.calculate(key, message);        // 8 bytes
 * byte[] field = mac.calculate(key, message, 4);     // leftmost 4 bytes, if the protocol truncates
 * boolean ok   = mac.verify(key, message, received); // constant-time, 4 to 8 bytes
 * }</pre>
 *
 * The IV is always eight zero bytes, as the MAC standards require. Instances are immutable and thread-safe.
 */
public final class Mac {
    private static final byte[] ZERO_IV = new byte[8];

    private final MacAlgorithm algorithm;
    private final Padding padding;

    private Mac(MacAlgorithm algorithm, Padding padding) {
        MacChecks.requireSettings(algorithm, padding);
        this.algorithm = algorithm;
        this.padding = padding;
    }

    public static Mac of(MacAlgorithm algorithm, Padding padding) {
        return new Mac(algorithm, padding);
    }

    public MacAlgorithm algorithm() {
        return algorithm;
    }

    public Padding padding() {
        return padding;
    }

    /** The full 8-byte MAC of the message. */
    public byte[] calculate(byte[] key, byte[] message) {
        algorithm.requireKey(key);
        byte[] blocks = MacChecks.padded(padding, message);
        switch (algorithm) {
            case ANSI_X9_9_WHOLESALE:
                return lastBlock(DesCipher.of(DesAlgorithm.DES, BlockMode.CBC, Padding.NONE).encrypt(key, ZERO_IV, blocks));
            case TRIPLE_DES_CBC_MAC:
                return lastBlock(DesCipher.of(DesAlgorithm.TRIPLE_DES, BlockMode.CBC, Padding.NONE).encrypt(key, ZERO_IV, blocks));
            case ANSI_X9_19_RETAIL: {
                byte[] k1 = Arrays.copyOfRange(key, 0, 8);
                byte[] k2 = Arrays.copyOfRange(key, 8, 16);
                byte[] hn = lastBlock(DesCipher.of(DesAlgorithm.DES, BlockMode.CBC, Padding.NONE).encrypt(k1, ZERO_IV, blocks));
                return Des.encrypt(k1, Des.decrypt(k2, hn));
            }
            default:
                throw new IllegalStateException("unknown MAC algorithm " + algorithm);
        }
    }

    /** The leftmost {@code length} bytes (4 to 8) of the MAC, for protocols that send a shorter MAC. */
    public byte[] calculate(byte[] key, byte[] message, int length) {
        return MacChecks.leftmost(calculate(key, message), length);
    }

    /**
     * True if {@code received} (4 to 8 bytes) equals the same number of leftmost bytes of the calculated MAC.
     * The comparison takes the same time wherever the first difference is.
     */
    public boolean verify(byte[] key, byte[] message, byte[] received) {
        return MacChecks.matches(calculate(key, message), received);
    }

    private static byte[] lastBlock(byte[] encrypted) {
        return Arrays.copyOfRange(encrypted, encrypted.length - 8, encrypted.length);
    }
}
