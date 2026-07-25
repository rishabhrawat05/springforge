package org.springforge.springforgecli.terminal;

@FunctionalInterface
public interface ProgressStep {
    void execute() throws Exception;
}

