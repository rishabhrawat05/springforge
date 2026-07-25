package org.springforge.springforgecli.terminal;

public interface Prompt<T> {
    T run(TerminalController terminal);
}