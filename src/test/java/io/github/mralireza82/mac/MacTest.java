package io.github.mralireza82.mac;

import io.github.mralireza82.des.Padding;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static io.github.mralireza82.baseconversion.ByteEncoding.fromHex;
import static io.github.mralireza82.baseconversion.ByteEncoding.toHex;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MacTest {
    private static final byte[] PAYMENT = "PAYMENT123".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] K1_K2 = fromHex("0123456789ABCDEFFEDCBA9876543210");
    private static final byte[] K1 = fromHex("0123456789ABCDEF");

    @Test
    void retailMacArticleExample() {
        Mac mac = Mac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1);
        SimpleMac paper = SimpleMac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1);

        assertEquals("89FA1AAA2C6E27ED", toHex(mac.calculate(K1_K2, PAYMENT)));
        assertEquals("89FA1AAA2C6E27ED", toHex(paper.calculate(K1_K2, PAYMENT)));
    }

    @Test
    void stepsMatchTheArticleTables() {
        MacSteps steps = SimpleMac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1)
                .calculateWithSteps(K1_K2, PAYMENT);

        assertEquals(List.of("5041594D454E5431", "3233000000000000"), steps.blocks());
        assertEquals(List.of("5041594D454E5431", "076127E11D967D54"), steps.mixed());
        assertEquals(List.of("355227E11D967D54", "775332C133888CD3"), steps.chaining());
        assertEquals(Optional.of("5686442BF278651D"), steps.finalDecrypt());
        assertEquals("89FA1AAA2C6E27ED", steps.mac());
    }

    @Test
    void wholesaleMacIsTheLastChainingValue() {
        assertEquals("775332C133888CD3",
                toHex(Mac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.ISO_9797_1_METHOD_1).calculate(K1, PAYMENT)));
        assertEquals(Optional.empty(), SimpleMac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.ISO_9797_1_METHOD_1)
                .calculateWithSteps(K1, PAYMENT).finalDecrypt());
    }

    @Test
    void fips113Example() {
        // FIPS PUB 113 / ANSI X9.9 test: "7654321 Now is the time for " under 0123456789ABCDEF.
        byte[] text = "7654321 Now is the time for ".getBytes(StandardCharsets.US_ASCII);
        assertEquals("F1D30F68", toHex(Mac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.ISO_9797_1_METHOD_1)
                .calculate(K1, text, 4)));

        MacSteps steps = SimpleMac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.ISO_9797_1_METHOD_1)
                .calculateWithSteps(K1, text);
        assertEquals(List.of("3736353433323120", "4E6F772069732074", "68652074696D6520", "666F722000000000"),
                steps.blocks());
        assertEquals(List.of("3736353433323120", "6F946E16FAD24C5C", "04231F78DE7B1F4F", "F3019AB1E889D91E"),
                steps.mixed());
        assertEquals(List.of("21FB193693A16C28", "6C463F0CB7167A6F", "956EE891E889D91E", "F1D30F6849312CA4"),
                steps.chaining());
    }

    @Test
    void wholesaleForgeryFromTheX99Article() {
        // Known: the X9.9 MAC T of one block M1. Forged: M1 || (M1 xor T) has the same MAC T.
        byte[] m1 = fromHex("5041594D454E5431");
        Mac wholesale = Mac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.NONE);
        assertEquals("355227E11D967D54", toHex(wholesale.calculate(K1, m1)));
        assertTrue(wholesale.verify(K1, fromHex("5041594D454E543165137EAC58D82965"), fromHex("355227E11D967D54")));

        // The same trick against X9.19 fails: the sent MAC is not the last chaining value.
        Mac retail = Mac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.NONE);
        assertEquals("818CC978EC2BCBD2", toHex(retail.calculate(K1_K2, m1)));
        assertEquals("AD6D1BD1073559C4", toHex(retail.calculate(K1_K2, fromHex("5041594D454E5431D1CD9035A9659FE3"))));
    }

    @Test
    void retailWithEqualKeysIsWholesale() {
        byte[] same = fromHex("0123456789ABCDEF0123456789ABCDEF");
        assertArrayEquals(Mac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.ISO_9797_1_METHOD_2).calculate(K1, PAYMENT),
                Mac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_2).calculate(same, PAYMENT));
        assertArrayEquals(Mac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.ISO_9797_1_METHOD_2).calculate(K1, PAYMENT),
                Mac.of(MacAlgorithm.TRIPLE_DES_CBC_MAC, Padding.ISO_9797_1_METHOD_2).calculate(same, PAYMENT));
    }

    @Test
    void truncationAndVerification() {
        Mac mac = Mac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1);

        assertEquals("89FA1AAA", toHex(mac.calculate(K1_K2, PAYMENT, 4)));
        assertTrue(mac.verify(K1_K2, PAYMENT, fromHex("89FA1AAA2C6E27ED")));
        assertTrue(mac.verify(K1_K2, PAYMENT, fromHex("89FA1AAA")));
        assertFalse(mac.verify(K1_K2, "PAYMENT923".getBytes(StandardCharsets.US_ASCII), fromHex("89FA1AAA")));
        assertFalse(mac.verify(K1_K2, PAYMENT, fromHex("89FA1AAB")));
        assertFalse(SimpleMac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1)
                .verify(fromHex("0123456789ABCDEFFEDCBA9876543230"), PAYMENT, fromHex("89FA1AAA2C6E27ED")));
        // Only a parity bit differs (10 -> 11): DES ignores parity bits, so it is the same key.
        assertTrue(mac.verify(fromHex("0123456789ABCDEFFEDCBA9876543211"), PAYMENT, fromHex("89FA1AAA2C6E27ED")));
    }

    @Test
    void bothWaysAgreeOnRandomData() {
        Random random = new Random(919);
        for (MacAlgorithm algorithm : MacAlgorithm.values()) {
            for (Padding padding : Padding.values()) {
                for (int round = 0; round < 25; round++) {
                    int keyLength = algorithm == MacAlgorithm.ANSI_X9_9_WHOLESALE ? 8
                            : algorithm == MacAlgorithm.ANSI_X9_19_RETAIL ? 16 : (round % 2 == 0 ? 16 : 24);
                    byte[] key = bytes(random, keyLength);
                    byte[] message = bytes(random, padding == Padding.NONE ? 8 * (1 + random.nextInt(6)) : random.nextInt(60));
                    byte[] standard = Mac.of(algorithm, padding).calculate(key, message);

                    assertArrayEquals(standard, SimpleMac.of(algorithm, padding).calculate(key, message),
                            algorithm + "/" + padding);
                    assertTrue(Mac.of(algorithm, padding).verify(key, message, standard));
                }
            }
        }
    }

    @Test
    void wrongInputsAreRejected() {
        Mac retail = Mac.of(MacAlgorithm.ANSI_X9_19_RETAIL, Padding.ISO_9797_1_METHOD_1);
        Mac none = Mac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.NONE);

        assertThrows(IllegalArgumentException.class, () -> retail.calculate(K1, PAYMENT));
        assertThrows(IllegalArgumentException.class, () -> Mac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.PKCS7).calculate(K1_K2, PAYMENT));
        assertThrows(IllegalArgumentException.class, () -> Mac.of(MacAlgorithm.TRIPLE_DES_CBC_MAC, Padding.PKCS7).calculate(K1, PAYMENT));
        assertThrows(IllegalArgumentException.class, () -> retail.calculate(K1_K2, PAYMENT, 3));
        assertThrows(IllegalArgumentException.class, () -> retail.calculate(K1_K2, PAYMENT, 9));
        assertThrows(IllegalArgumentException.class, () -> retail.verify(K1_K2, PAYMENT, new byte[2]));
        assertThrows(IllegalArgumentException.class, () -> none.calculate(K1, PAYMENT));
        assertThrows(IllegalArgumentException.class, () -> none.calculate(K1, new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> SimpleMac.of(MacAlgorithm.ANSI_X9_9_WHOLESALE, Padding.NONE).calculate(K1, new byte[0]));
    }

    private static byte[] bytes(Random random, int length) {
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return bytes;
    }
}
