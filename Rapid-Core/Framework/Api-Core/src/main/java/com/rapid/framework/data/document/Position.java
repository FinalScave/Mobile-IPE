package com.rapid.framework.data.document;

import java.util.Objects;

/**
 * The class for storing a position that contains line and character column
 * @author Scave
 */
public class Position implements Comparable<Position> {

    /**
     * none of position
     */
    public static final Position NONE = new Position(-1, -1, -1);

    /**
     * line number
     */
    public int line;

    /**
     * character column number
     */
    public int character;

    /**
     * The index of current position in document
     */
    public int index = -1;

    public Position() {
    }

    public Position(int index) {
        this.index = index;
    }

    public Position(int line, int character) {
        this.line = line;
        this.character = character;
    }

    public Position(int line, int character, int index) {
        this.line = line;
        this.character = character;
        this.index = index;
    }

    public Position(Position position) {
        this.line = position.line;
        this.character = position.character;
        this.index = position.index;
    }

    public void set(Position position) {
        this.line = position.line;
        this.character = position.character;
        this.index = position.index;
    }

    public Position copy() {
        Position position = new Position(this);
        return position;
    }

    @Override
    public String toString() {
        return "Position{" +
                "line=" + line +
                ", character=" + character +
                ", index=" + index +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return line == position.line && character == position.character && index == position.index;
    }

    @Override
    public int hashCode() {
        return Objects.hash(line, character, index);
    }

    @Override
    public int compareTo(Position other) {
        if (this.line != other.line) {
            return this.line - other.line;
        }
        return this.character - other.character;
    }
}
