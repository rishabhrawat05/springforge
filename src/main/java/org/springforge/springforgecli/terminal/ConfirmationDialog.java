package org.springforge.springforgecli.terminal;

public final class ConfirmationDialog implements Prompt<Boolean> {

    private final String message;
    private final boolean defaultValue;

    public ConfirmationDialog(String message, boolean defaultValue) {
        this.message = message;
        this.defaultValue = defaultValue;
    }

    @Override
    public Boolean run(TerminalController terminal) {
        boolean value = defaultValue;

        while (true) {
            render(terminal, value);

            var event = terminal.readInput();
            switch (event.action()) {
                case LEFT, RIGHT, UP, DOWN -> value = !value;

                case ENTER -> {
                    finalize(terminal, value);
                    return value;
                }

                case CHARACTER -> {
                    char c = Character.toLowerCase(event.character());

                    if (c == 'y') {
                        finalize(terminal, true);
                        return true;
                    }

                    if (c == 'n') {
                        finalize(terminal, false);
                        return false;
                    }
                }

                case ESCAPE -> throw new WizardCancelledException(message);

                default -> {
                }
            }
        }
    }

    private void render(TerminalController terminal, boolean value) {

        String yes = value
                ? Theme.BOLD + Theme.GREEN + "Yes" + Theme.RESET
                : Theme.muted("Yes");

        String no = !value
                ? Theme.BOLD + Theme.RED + "No" + Theme.RESET
                : Theme.muted("No");

        StringBuilder out = new StringBuilder();

        out.append(Theme.divider(terminal.width())).append('\n');
        out.append(Theme.label(message))
                .append("  ")
                .append(yes)
                .append(Theme.muted(" / "))
                .append(no);

        terminal.render(out.toString());
    }

    private void finalize(TerminalController terminal, boolean value) {

        StringBuilder out = new StringBuilder();

        out.append(Theme.label(message)).append('\n');
        out.append(value
                ? Theme.success("Yes")
                : Theme.error("No"));

        terminal.commit(out.toString());
    }
}