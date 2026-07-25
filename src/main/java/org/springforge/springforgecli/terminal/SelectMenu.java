package org.springforge.springforgecli.terminal;

import java.util.List;

public final class SelectMenu<T> implements Prompt<T> {

    private final String title;
    private final List<SelectOption<T>> options;

    public SelectMenu(String title, List<SelectOption<T>> options) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("SelectMenu requires at least one option: " + title);
        }
        this.title = title;
        this.options = options;
    }

    @Override
    public T run(TerminalController terminal) {
        int selected = 0;

        while (true) {
            render(terminal, selected);

            var event = terminal.readInput();
            switch (event.action()) {
                case UP -> selected = (selected - 1 + options.size()) % options.size();
                case DOWN -> selected = (selected + 1) % options.size();
                case ENTER -> {
                    finalize(terminal, options.get(selected).label());
                    return options.get(selected).value();
                }
                case ESCAPE -> throw new WizardCancelledException(title);
                default -> { /* ignore */ }
            }
        }
    }

    private void render(TerminalController terminal, int selected) {
        StringBuilder out = new StringBuilder();
        out.append(Theme.divider(terminal.width())).append('\n');
        out.append(Theme.label(title)).append('\n');

        for (int i = 0; i < options.size(); i++) {
            String label = options.get(i).label();
            out.append(i == selected ? Theme.pointerLine(label) : Theme.plainLine(label)).append('\n');
        }

        terminal.render(out.toString());
    }

    private void finalize(TerminalController terminal, String chosenLabel) {
        StringBuilder out = new StringBuilder();

        out.append(Theme.label(title)).append('\n');
        out.append(Theme.success(chosenLabel));

        terminal.commit(out.toString());
    }
}

