package com.ecoreno.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EncryptDecryptUtilTests {
    private final EncryptDecryptUtil util = new EncryptDecryptUtil();

    @ParameterizedTest
    @ValueSource(strings = {"Hello World", ""})
    void givenString_whenEncryptDecrypt_thenReturnOriginal() {
        String original = "Hello World";
        String encrypted = util.encrypt(original);
        String decrypted = util.decrypt(encrypted);

        assertThat(decrypted).isEqualTo(original);
    }

    @Test
    void givenNull_whenDecrypt_thenThrowException() {
        assertThatThrownBy(() -> util.decrypt(null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void givenEncryptedValue_whenDecryptTwice_thenSameResult() {
        String original = "Test value for encryption";
        String encrypted = util.encrypt(original);
        String decrypted1 = util.decrypt(encrypted);
        String decrypted2 = util.decrypt(util.encrypt(decrypted1));

        assertThat(decrypted1).isEqualTo(original);
        assertThat(decrypted2).isEqualTo(original);
    }

    @Test
    void givenSpecialCharacters_whenEncryptDecrypt_thenReturnOriginal() {
        String original = "!@#$%^&*()_+-=[]{}|;':\",./<>?`~";
        String encrypted = util.encrypt(original);
        String decrypted = util.decrypt(encrypted);

        assertThat(decrypted).isEqualTo(original);
    }
}