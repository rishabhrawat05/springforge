package org.springforge.springforgecli.terminal;


import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;

public record InputEvent(KeyAction action, char character) {

    public static InputEvent from(KeyStroke stroke) {
        KeyType type = stroke.getKeyType();
        return switch (type) {
            case ArrowUp -> new InputEvent(KeyAction.UP, '\0');
            case ArrowDown -> new InputEvent(KeyAction.DOWN, '\0');
            case ArrowLeft -> new InputEvent(KeyAction.LEFT, '\0');
            case ArrowRight -> new InputEvent(KeyAction.RIGHT, '\0');
            case Enter -> new InputEvent(KeyAction.ENTER, '\0');
            case Escape -> new InputEvent(KeyAction.ESCAPE, '\0');
            case Backspace -> new InputEvent(KeyAction.BACKSPACE, '\0');
            case Tab -> new InputEvent(KeyAction.TAB, '\0');
            case Character -> {
                char c = stroke.getCharacter();
                yield c == ' '
                        ? new InputEvent(KeyAction.SPACE, ' ')
                        : new InputEvent(KeyAction.CHARACTER, c);
            }
            default -> new InputEvent(KeyAction.UNKNOWN, '\0');
        };
    }
}
