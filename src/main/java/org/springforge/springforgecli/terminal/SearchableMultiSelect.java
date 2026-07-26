package org.springforge.springforgecli.terminal;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class SearchableMultiSelect<T> implements Prompt<List<T>> {


    private final String title;
    private final List<T> allItems;
    private final Function<T, String> labelFn;
    private final Set<T> selected = new LinkedHashSet<>();


    public SearchableMultiSelect(String title, List<T> items, Function<T, String> labelFn) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("SearchableMultiSelect requires at least one item: " + title);
        }
        this.title = title;
        this.allItems = items;
        this.labelFn = labelFn;
    }

    public SearchableMultiSelect(String title, List<T> items, Function<T, String> labelFn, List<T> preselected) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("SearchableMultiSelect requires at least one item: " + title);
        }
        this.title = title;
        this.allItems = items;
        this.labelFn = labelFn;
        this.selected.addAll(preselected);
    }

    @Override
    public List<T> run(TerminalController terminal) {
        StringBuilder query = new StringBuilder();
        int cursor = 0;

        while (true) {
            List<T> visible = filter(query.toString());

            if (cursor >= visible.size()) {
                cursor = Math.max(0, visible.size() - 1);
            }

            render(terminal, query.toString(), visible, cursor);

            var event = terminal.readInput();
            switch (event.action()) {
                case UP -> {
                    if (!visible.isEmpty())
                        cursor = (cursor - 1 + visible.size()) % visible.size();
                }
                case DOWN -> {
                    if (!visible.isEmpty())
                        cursor = (cursor + 1) % visible.size();
                }
                case SPACE -> {
                    if (!visible.isEmpty()) {
                        T item = visible.get(cursor);
                        if (!selected.remove(item)) {
                            selected.add(item);
                        }
                    }
                }
                case BACKSPACE -> {
                    if (!query.isEmpty()) {
                        query.deleteCharAt(query.length() - 1);
                    }
                }
                case CHARACTER -> query.append(event.character());

                case ENTER -> {
                    List<T> result = new ArrayList<>(selected);
                    finalize(terminal, result);
                    return result;
                }

                case ESCAPE -> throw new WizardCancelledException(title);

                default -> {
                }
            }
        }
    }

    private List<T> filter(String query) {
        if (query.isBlank()) return allItems;
        String needle = query.toLowerCase();
        return allItems.stream()
                .filter(item -> labelFn.apply(item).toLowerCase().contains(needle))
                .collect(Collectors.toList());
    }

    private void render(
            TerminalController terminal,
            String query,
            List<T> visible,
            int cursor) {

        StringBuilder out = new StringBuilder();

        out.append(Theme.divider(terminal.width())).append('\n');
        out.append(Theme.label(title)).append('\n');
        out.append(Theme.muted("Press SPACEBAR to select/unselect")).append('\n');

        int shown = Math.min(visible.size(), maxVisibleRows(terminal) - 1);

        // Scroll the visible window so it always includes the cursor.
        int windowStart = 0;
        if (visible.size() > shown) {
            windowStart = Math.max(0, Math.min(cursor - shown / 2, visible.size() - shown));
        }

        for (int i = windowStart; i < windowStart + shown; i++) {
            T item = visible.get(i);

            String box = selected.contains(item)
                    ? Theme.CHECKBOX_ON
                    : Theme.CHECKBOX_OFF;

            String line = box + " " + labelFn.apply(item);

            out.append(i == cursor
                            ? Theme.CYAN + Theme.POINTER + Theme.RESET + " " + line
                            : "  " + line)
                    .append('\n');
        }

        if (visible.isEmpty()) {
            out.append(Theme.muted("  no matches")).append('\n');
        } else if (visible.size() > shown) {
            int hiddenAbove = windowStart;
            int hiddenBelow = visible.size() - (windowStart + shown);
            out.append(
                            Theme.muted("  ↑" + hiddenAbove + " above · ↓" + hiddenBelow
                                    + " below, keep typing to narrow down"))
                    .append('\n');
        }

        out.append(Theme.CYAN)
                .append(Theme.POINTER)
                .append(Theme.RESET)
                .append(' ')
                .append(query.isEmpty()
                        ? Theme.muted("Type to search...")
                        : query);

        terminal.render(out.toString());
    }

    private void finalize(TerminalController terminal, List<T> result) {
        StringBuilder out = new StringBuilder();

        out.append(Theme.label(title)).append('\n');

        if (result.isEmpty()) {
            out.append(Theme.muted("  none selected"));
        } else {
            for (T item : result) {
                out.append(Theme.success(labelFn.apply(item))).append('\n');
            }
            out.setLength(out.length() - 1);
        }

        terminal.commit(out.toString());
    }

    private int maxVisibleRows(TerminalController terminal) {
        int reserved = 4;
        return Math.max(3, terminal.height() - reserved);
    }
}
