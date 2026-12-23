package com.rapid.framework.data.document;

/**
 * The class for storing a range that contains start position and end position
 * @author Scave
 */
public class Range {

    /**
     * none of range
     */
    public static final Range NONE = new Range(Position.NONE, Position.NONE);

    /**
     * the start position
     */
    public Position start;

    /**
     * the end position
     */
    public Position end;

    public Range() {
    }

    public Range(Position start, Position end) {
        this.start = start;
        this.end = end;
    }

    public boolean isIntersection(Range other) {
        if (other == null || other == Range.NONE || this == Range.NONE) {
            return false;
        }
        boolean isLeftOfOther = this.end.compareTo(other.start) < 0;
        boolean isRightOfOther = this.start.compareTo(other.end) > 0;
        return !(isLeftOfOther || isRightOfOther);
    }

    public Range intersection(Range other) {
        if (!isIntersection(other)) {
            return Range.NONE;
        }
        Position maxStart = (this.start.compareTo(other.start) >= 0) ? this.start : other.start;
        Position minEnd = (this.end.compareTo(other.end) <= 0) ? this.end : other.end;
        return new Range(maxStart, minEnd);
    }
}
