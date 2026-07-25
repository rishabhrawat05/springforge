package org.springforge.springforgecli.terminal;

public final class WizardCancelledException extends RuntimeException {
    public WizardCancelledException(String stepTitle) {
        super("Cancelled at step: " + stepTitle);
    }
}