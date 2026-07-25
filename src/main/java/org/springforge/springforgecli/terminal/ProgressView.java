package org.springforge.springforgecli.terminal;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ProgressView {

    private final Map<String, ProgressStep> steps = new LinkedHashMap<>();

    public ProgressView step(String label, ProgressStep step) {
        steps.put(label, step);
        return this;
    }

    public void run(TerminalController terminal) {
        terminal.writeLine(Theme.divider(terminal.width()));
        for (Map.Entry<String, ProgressStep> entry : steps.entrySet()) {
            String label = entry.getKey();
            try {
                entry.getValue().execute();
                terminal.writeLine(Theme.success(label));
            } catch (Exception e) {
                terminal.writeLine(Theme.error(label + "  (" + e.getMessage() + ")"));
                throw new ProjectGenerationException(label, e);
            }
        }

        terminal.writeLine(Theme.divider(terminal.width()));
    }

    public static final class ProjectGenerationException extends RuntimeException {
        public ProjectGenerationException(String stepLabel, Throwable cause) {
            super("Failed at step: " + stepLabel, cause);
        }
    }
}
