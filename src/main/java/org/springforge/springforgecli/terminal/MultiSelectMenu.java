package org.springforge.springforgecli.terminal;

import java.util.ArrayList;
import java.util.List;

public final class MultiSelectMenu<T> implements Prompt<List<T>> {

    private final String title;
    private final List<SelectOption<T>> options;
    private final boolean[] checked;

    public MultiSelectMenu(String title, List<SelectOption<T>> options, List<T> preselected) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("MultiSelectMenu requires at least one option: " + title);
        }
        this.title = title;
        this.options = options;
        this.checked = new boolean[options.size()];
        for (int i = 0; i < options.size(); i++) {
            checked[i] = preselected.contains(options.get(i).value());
        }
    }

    public MultiSelectMenu(String title, List<SelectOption<T>> options) {
        this(title, options, List.of());
    }

    @Override
    public List<T> run(TerminalController terminal) {
        int cursor = 0;

        while (true) {
            render(terminal, cursor);

            var event = terminal.readInput();
            switch (event.action()) {
                case UP -> cursor = (cursor - 1 + options.size()) % options.size();
                case DOWN -> cursor = (cursor + 1) % options.size();
                case SPACE -> checked[cursor] = !checked[cursor];
                case ENTER -> {
                    List<T> result = collectSelected();
                    finalize(terminal, result);
                    return result;
                }
                case ESCAPE -> throw new WizardCancelledException(title);
                default -> { }
            }
        }
    }

    private List<T> collectSelected() {
        List<T> result = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            if (checked[i]) result.add(options.get(i).value());
        }
        return result;
    }

    private void render(TerminalController terminal, int cursor) {
        StringBuilder out = new StringBuilder();

        out.append(Theme.divider(terminal.width())).append('\n');
        out.append(Theme.label(title)).append('\n');

        for (int i = 0; i < options.size(); i++) {
            String box = checked[i] ? Theme.CHECKBOX_ON : Theme.CHECKBOX_OFF;
            String line = box + " " + options.get(i).label();

            out.append(i == cursor
                            ? Theme.CYAN + Theme.POINTER + Theme.RESET + " " + line
                            : "  " + line)
                    .append('\n');
        }

        out.append(Theme.muted("↑↓ move   space toggle   enter confirm"));

        terminal.render(out.toString());
    }

    private void finalize(TerminalController terminal, List<T> selected) {
        StringBuilder out = new StringBuilder();

        out.append(Theme.label(title)).append('\n');

        if (selected.isEmpty()) {
            out.append(Theme.muted("  none selected"));
        } else {
            for (T value : selected) {
                options.stream()
                        .filter(option -> option.value().equals(value))
                        .findFirst()
                        .ifPresent(option ->
                                out.append(Theme.success(option.label())).append('\n'));
            }

            if (out.charAt(out.length() - 1) == '\n') {
                out.setLength(out.length() - 1);
            }
        }

        terminal.commit(out.toString());
    }
}