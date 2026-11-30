package io.github.mralireza82.mac;

import io.github.mralireza82.baseconversion.ByteEncoding;
import io.github.mralireza82.des.Padding;
import io.github.mralireza82.des.SimpleDes;
import io.github.mralireza82.xor.Xor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The same gateway as {@link Mac}, the paper way: the CBC chain is written out block by block with
 * {@link Xor} and {@link SimpleDes}, exactly as in the ANSI X9.19 article. Slow and not hardened; for
 * learning and as a second opinion in tests. Both give identical results.
 */
public final class SimpleMac {
    private static final int BLOCK = 8;

    private final MacAlgorithm algorithm;
    private final Padding padding;

    private SimpleMac(MacAlgorithm algorithm, Padding padding) {
        MacChecks.requireSettings(algorithm, padding);
        this.algorithm = algorithm;
        this.padding = padding;
    }

    public static SimpleMac of(MacAlgorithm algorithm, Padding padding) {
        return new SimpleMac(algorithm, padding);
    }

    /** The full 8-byte MAC of the message. */
    public byte[] calculate(byte[] key, byte[] message) {
        return ByteEncoding.fromHex(calculateWithSteps(key, message).mac());
    }

    /** The leftmost {@code length} bytes (4 to 8) of the MAC. */
    public byte[] calculate(byte[] key, byte[] message, int length) {
        return MacChecks.leftmost(calculate(key, message), length);
    }

    /** True if {@code received} (4 to 8 bytes) matches the leftmost bytes of the calculated MAC. */
    public boolean verify(byte[] key, byte[] message, byte[] received) {
        return MacChecks.matches(calculate(key, message), received);
    }

    /**
     * Calculates the MAC and records every step: {@code Hi = E(Mi XOR H(i-1))} with {@code H0} = zeros, then
     * for ANSI X9.19 {@code MAC = E(K1, D(K2, Hn))}.
     */
    public MacSteps calculateWithSteps(byte[] key, byte[] message) {
        algorithm.requireKey(key);
        byte[] padded = MacChecks.padded(padding, message);
        byte[] chainKey = algorithm == MacAlgorithm.ANSI_X9_19_RETAIL ? Arrays.copyOf(key, 8) : key;

        List<String> blocks = new ArrayList<>();
        List<String> mixed = new ArrayList<>();
        List<String> chaining = new ArrayList<>();
        byte[] h = new byte[BLOCK];
        for (int at = 0; at < padded.length; at += BLOCK) {
            byte[] block = Arrays.copyOfRange(padded, at, at + BLOCK);
            byte[] x = Xor.xor(block, h);
            h = algorithm == MacAlgorithm.TRIPLE_DES_CBC_MAC ? SimpleDes.encryptTriple(chainKey, x) : SimpleDes.encrypt(chainKey, x);
            blocks.add(ByteEncoding.toHex(block));
            mixed.add(ByteEncoding.toHex(x));
            chaining.add(ByteEncoding.toHex(h));
        }

        Optional<String> finalDecrypt = Optional.empty();
        byte[] mac = h;
        if (algorithm == MacAlgorithm.ANSI_X9_19_RETAIL) {
            byte[] y = SimpleDes.decrypt(Arrays.copyOfRange(key, 8, 16), h);
            finalDecrypt = Optional.of(ByteEncoding.toHex(y));
            mac = SimpleDes.encrypt(chainKey, y);
        }
        return new MacSteps(List.copyOf(blocks), List.copyOf(mixed), List.copyOf(chaining), finalDecrypt,
                ByteEncoding.toHex(mac));
    }
}
