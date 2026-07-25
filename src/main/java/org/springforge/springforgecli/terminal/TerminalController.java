package org.springforge.springforgecli.terminal;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.util.EnumSet;

public final class TerminalController implements AutoCloseable {

    private final Terminal terminal;
    private final Screen screen;
    private final StringBuilder history = new StringBuilder();

    public TerminalController() {
        try {
            terminal = new DefaultTerminalFactory().createTerminal();
            screen = new TerminalScreen(terminal);
            screen.startScreen();
            screen.setCursorPosition(null);
        } catch (IOException e) {
            throw new TerminalInitializationException("Unable to start terminal", e);
        }
    }

    public InputEvent readInput() {
        try {
            KeyStroke stroke = terminal.readInput();
            return InputEvent.from(stroke);
        } catch (IOException e) {
            return new InputEvent(KeyAction.UNKNOWN, '\0');
        }
    }

    public void render(String frame) {
        redraw(frame);
    }

    public void commit(String frame) {
        history.append(frame.endsWith("\n") ? frame : frame + "\n");
        redraw("");
    }

    private void redraw(String liveFrame) {
        try {
            screen.doResizeIfNecessary();
            screen.clear();

            String full = history + liveFrame;
            String[] lines = full.split("\n", -1);

            int maxRows = screen.getTerminalSize().getRows();
            int maxCols = screen.getTerminalSize().getColumns();
            int startLine = Math.max(0, lines.length - maxRows);

            int row = 0;
            for (int i = startLine; i < lines.length; i++) {
                drawStyledLine(lines[i], row, maxCols);
                row++;
            }
            screen.refresh();
        } catch (IOException ignored) {
        }
    }

    /** Walks a line, translating embedded ANSI SGR codes into styled Lanterna TextCharacters. */
    private void drawStyledLine(String line, int row, int maxCols) {
        TextColor currentColor = TextColor.ANSI.DEFAULT;
        boolean bold = false;
        int col = 0;

        int i = 0;
        while (i < line.length() && col < maxCols) {
            char c = line.charAt(i);

            if (c == '\u001B' && i + 1 < line.length() && line.charAt(i + 1) == '[') {
                int end = line.indexOf('m', i);
                if (end != -1) {
                    String code = line.substring(i + 2, end);
                    switch (code) {
                        case "0" -> { currentColor = TextColor.ANSI.DEFAULT; bold = false; }
                        case "1" -> bold = true;
                        case "2" -> bold = false;
                        case "31" -> currentColor = TextColor.ANSI.RED;
                        case "32" -> currentColor = TextColor.ANSI.GREEN;
                        case "33" -> currentColor = TextColor.ANSI.YELLOW;
                        case "36" -> currentColor = TextColor.ANSI.CYAN;
                        case "90" -> { currentColor = new TextColor.RGB(120, 120, 120); bold = false; }
                        case "97" -> { currentColor = TextColor.ANSI.WHITE; bold = true; } // bright white
                        default -> { /* ignore unrecognized codes */ }
                    }
                    i = end + 1;
                    continue;
                }
            }

            EnumSet<SGR> sgr = bold ? EnumSet.of(SGR.BOLD) : EnumSet.noneOf(SGR.class);
            screen.setCharacter(col, row,
                    new TextCharacter(c, currentColor, TextColor.ANSI.DEFAULT, sgr));
            col++;
            i++;
        }
    }

    public void write(String text) {
        commit(text);
    }

    public void writeLine(String text) {
        commit(text.endsWith("\n") ? text : text + "\n");
    }

    public int width() {
        return Math.max(20, screen.getTerminalSize().getColumns() - 1);
    }

    public int height() {
        return Math.max(10, screen.getTerminalSize().getRows());
    }

    @Override
    public void close() {
        try {
            screen.stopScreen();
        } catch (IOException ignored) {
        }
    }

    public static final class TerminalInitializationException extends RuntimeException {
        public TerminalInitializationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}