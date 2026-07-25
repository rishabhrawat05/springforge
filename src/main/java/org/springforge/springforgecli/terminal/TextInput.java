package org.springforge.springforgecli.terminal;

import java.util.function.Function;

public final class TextInput implements Prompt<String> {

    private final String title;
    private final String placeholder;
    private final Function<String, String> validator; // returns error message, or null when valid

    private TextInput(String title, String placeholder, Function<String, String> validator) {
        this.title = title;
        this.placeholder = placeholder;
        this.validator = validator;
    }

    public static TextInput of(String title) {
        return new TextInput(title, "", value -> null);
    }

    public TextInput withPlaceholder(String placeholder) {
        return new TextInput(title, placeholder, validator);
    }

    /** validator returns an error message string, or null when the value is valid. */
    public TextInput withValidator(Function<String, String> validator) {
        return new TextInput(title, placeholder, validator);
    }

    @Override
    public String run(TerminalController terminal) {
        StringBuilder buffer = new StringBuilder();
        String error = null;

        while (true) {
            render(terminal, buffer, error);
            var event = terminal.readInput();
            switch (event.action()) {
                case ENTER -> {
                    String value = buffer.isEmpty() ? placeholder : buffer.toString();
                    error = validator.apply(value);
                    if (error == null) {
                        finalize(terminal, value);
                        return value;
                    }
                }
                case BACKSPACE -> {
                    if (!buffer.isEmpty()) buffer.deleteCharAt(buffer.length() - 1);
                }
                case ESCAPE -> throw new WizardCancelledException(title);
                case CHARACTER, SPACE -> {
                    buffer.append(event.character());
                }
                default -> { }
            }
        }
    }

    private int render(TerminalController terminal, StringBuilder buffer, String error) {
        StringBuilder out = new StringBuilder();
        out.append(Theme.divider(terminal.width())).append('\n');
        out.append(Theme.label(title)).append('\n');

        String shown = buffer.isEmpty()
                ? Theme.muted(placeholder.isEmpty() ? "…" : placeholder)
                : buffer.toString();
        out.append(Theme.CYAN).append(Theme.POINTER).append(Theme.RESET).append(' ').append(shown).append('\n');

        int lines = 3;
        if (error != null) {
            out.append(Theme.error(error)).append('\n');
            lines++;
        }

        terminal.render(out.toString());
        return lines;
    }

    private void finalize(TerminalController terminal, String value) {
        StringBuilder out = new StringBuilder();

        out.append(Theme.label(title)).append('\n');
        out.append(Theme.success(value));

        terminal.commit(out.toString());
    }
}