package com.example.pet_care.core.service;

import java.util.Locale;

//Cleans the text that users type, before it is checked or saved.
//Used by all the service classes, so the same input is always stored in the same form.
public final class InputNormalizer {

    private InputNormalizer() {
    }

    //For text that is shown to people (names, addresses). Keeps upper and lower case.
    //- tabs, new lines and repeated spaces become one space
    //- invisible characters (control characters, zero-width spaces) are removed
    //- spaces at the start and the end are removed
    //Letters of every language, digits and symbols are kept.
    //Returns null for null, so it is safe for optional fields.
    public static String clean(String value) {
        if (value == null) {
            return null;
        }
        return value
                .replaceAll("[\\s\\p{Z}]+", " ")
                .replaceAll("[\\p{Cc}\\p{Cf}]", "")
                .strip();
    }

    //Same as clean(), and also lowercase. For text that is compared (usernames, emails),
    //so "Nikos" and "nikos", or "GGG@gmail.com" and "ggg@gmail.com", count as the same.
    //Use the same method at login, so users can type them in any case.
    public static String normalize(String value) {
        String cleaned = clean(value);
        return cleaned == null ? null : cleaned.toLowerCase(Locale.ROOT);
    }
}
