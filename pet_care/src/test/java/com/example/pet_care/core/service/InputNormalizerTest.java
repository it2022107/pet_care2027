package com.example.pet_care.core.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InputNormalizerTest {

    @Test
    void clean_removesExtraSpacesAndKeepsCase() {
        assertThat(InputNormalizer.clean("  Maria \t\n  Georgiou ")).isEqualTo("Maria Georgiou");
    }

    @Test
    void clean_removesInvisibleCharacters() {
        assertThat(InputNormalizer.clean("Ni\u200Bkos\u0000")).isEqualTo("Nikos");
    }

    @Test
    void clean_keepsGreekLetters() {
        assertThat(InputNormalizer.clean(" Νίκος  Παπαδόπουλος ")).isEqualTo("Νίκος Παπαδόπουλος");
    }

    @Test
    void normalize_alsoMakesLowercase() {
        assertThat(InputNormalizer.normalize(" GGG@Gmail.com ")).isEqualTo("ggg@gmail.com");
    }

    @Test
    void nullStaysNull() {
        assertThat(InputNormalizer.clean(null)).isNull();
        assertThat(InputNormalizer.normalize(null)).isNull();
    }
}
