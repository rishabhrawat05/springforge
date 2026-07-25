package org.springforge.springforgecli.terminal;

public record SelectOption<T>(String label, T value) {

    public static <T> SelectOption<T> of(String label, T value) {
        return new SelectOption<>(label, value);
    }
}