package io.github.mralireza82.mac;

import io.github.mralireza82.des.Padding;

import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Objects;

/** Rules shared by {@link Mac} and {@link SimpleMac}, so both accept and reject exactly the same inputs. */
final class MacChecks {
    static final int FULL_LENGTH = 8;
    static final int SHORTEST = 4;

    private MacChecks() {
    }

    static void requireSettings(MacAlgorithm algorithm, Padding padding) {
        Objects.requireNonNull(algorithm, "algorithm");
        Objects.requireNonNull(padding, "padding");
    }

    /** Pads the message and checks there is at least one block to authenticate. */
    static byte[] padded(Padding padding, byte[] message) {
        byte[] padded = padding.pad(Objects.requireNonNull(message, "message"));
        if (padded.length == 0) {
            throw new IllegalArgumentException("an empty message without padding has no block to authenticate");
        }
        return padded;
    }

    static void requireLength(int length) {
        if (length < SHORTEST || length > FULL_LENGTH) {
            throw new IllegalArgumentException("a MAC is 4 to 8 bytes, got " + length);
        }
    }

    /** The leftmost {@code length} bytes, as payment protocols truncate MACs. */
    static byte[] leftmost(byte[] mac, int length) {
        requireLength(length);
        return Arrays.copyOf(mac, length);
    }

    /** Constant-time comparison of the received MAC with the same number of leftmost calculated bytes. */
    static boolean matches(byte[] calculated, byte[] received) {
        Objects.requireNonNull(received, "received");
        requireLength(received.length);
        return MessageDigest.isEqual(Arrays.copyOf(calculated, received.length), received);
    }
}
