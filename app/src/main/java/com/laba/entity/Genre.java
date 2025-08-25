package com.laba.entity;

/**
 * Genre enum.
 * Represents genre constants.
 */
public enum Genre {
    ROCK,
    RAP,
    CLASSIC,
    POP;

    /**
     * Checks if given string matches any enum constant.
     * @param value string value
     * @return enum constant Genre or null if not found
     */
    public static Genre fromString(String value) {
        if (value == null) return null;
        try {
            return Genre.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
