package io.github.mralireza82.mac;

import java.util.List;
import java.util.Optional;

/**
 * Every intermediate value of one MAC calculation, in hexadecimal, laid out like the tables of the
 * ANSI X9.19 article. Produced by {@link SimpleMac#calculateWithSteps(byte[], byte[])}.
 *
 * @param blocks       the padded message cut into 8-byte blocks M1 .. Mn
 * @param mixed        Mi XOR H(i-1), the input of each encryption (H0 = IV = zeros)
 * @param chaining     H1 .. Hn, the output of each encryption
 * @param finalDecrypt for ANSI X9.19 only: D(K2, Hn)
 * @param mac          the 8-byte MAC
 */
public record MacSteps(List<String> blocks, List<String> mixed, List<String> chaining,
                       Optional<String> finalDecrypt, String mac) {
}
