package com.rapid.framework.data.document;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class IndexerCached implements Indexer, Document.DocumentListener {

    private final Document document;
    private final Position startPosition = new Position();
    private final Position endPosition = new Position();
    private final List<Position> cachedPositions = new ArrayList<>();
    private final int thresholdLine = 50;
    private int thresholdIndex = 50;
    private int maxCacheCount = 50;

    IndexerCached(Document document) {
        this.document = document;
        updateEnd();
    }

    public void setThresholdIndex(int s) {
        thresholdIndex = s;
    }

    /**
     * Update the end position
     */
    private void updateEnd() {
        endPosition.index = document.length();
        endPosition.line = document.getLineCount() - 1;
        endPosition.character = document.getColumnCount(endPosition.line);
    }

    private synchronized Position findNearestByIndex(int index) {
        int min = index, dis = index;
        Position nearestCharPosition = startPosition;
        int targetIndex = 0;
        for (int i = 0; i < cachedPositions.size(); i++) {
            Position pos = cachedPositions.get(i);
            dis = Math.abs(pos.index - index);
            if (dis < min) {
                min = dis;
                nearestCharPosition = pos;
                targetIndex = i;
            }
            if (dis <= thresholdIndex) {
                break;
            }
        }
        if (Math.abs(endPosition.index - index) < dis) {
            nearestCharPosition = endPosition;
        }
        if (nearestCharPosition != startPosition && nearestCharPosition != endPosition) {
            Collections.swap(cachedPositions, targetIndex, 0);
        }
        return nearestCharPosition;
    }

    /**
     * Get the nearest cache for the given line
     *
     * @param line Querying line
     * @return Nearest cache
     */
    private synchronized Position findNearestByLine(int line) {
        int min = line, dis = line;
        Position nearestCharPosition = startPosition;
        int targetIndex = 0;
        for (int i = 0; i < cachedPositions.size(); i++) {
            Position pos = cachedPositions.get(i);
            dis = Math.abs(pos.line - line);
            if (dis < min) {
                min = dis;
                nearestCharPosition = pos;
                targetIndex = i;
            }
            if (min <= thresholdLine) {
                break;
            }
        }
        if (Math.abs(endPosition.line - line) < dis) {
            nearestCharPosition = endPosition;
        }
        if (nearestCharPosition != startPosition && nearestCharPosition != endPosition) {
            Collections.swap(cachedPositions, 0, targetIndex);
        }
        return nearestCharPosition;
    }

    private void findIndexForward(Position start, int index, Position dest) {
        if (start.index > index) {
            throw new IllegalArgumentException("Unable to find backward from method findIndexForward()");
        }
        int workLine = start.line;
        int workColumn = start.character;
        int workIndex = start.index;
        //Move the column to the line end
        {
            int addition = Math.max(document.getLineSeparator(workLine).getLength() - 1, 0);
            int column = document.getColumnCount(workLine) + addition;
            workIndex += column - workColumn;
            workColumn = column;
        }
        while (workIndex < index) {
            workLine++;
            int addition = Math.max(document.getLineSeparator(workLine).getLength() - 1, 0);
            workColumn = document.getColumnCount(workLine) + addition;
            workIndex += workColumn + 1;
        }
        if (workIndex > index) {
            workColumn -= workIndex - index;
        }
        dest.character = workColumn;
        dest.line = workLine;
        dest.index = index;
    }

    private void findIndexBackward(Position start, int index, Position dest) {
        if (start.index < index) {
            throw new IllegalArgumentException("Unable to find forward from method findIndexBackward()");
        }
        int workLine = start.line;
        int workColumn = start.character;
        int workIndex = start.index;
        while (workIndex > index) {
            workIndex -= workColumn + 1;
            workLine--;
            if (workLine != -1) {
                int addition = Math.max(document.getLineSeparator(workLine).getLength() - 1, 0);
                workColumn = document.getColumnCount(workLine) + addition;
            } else {
                // Reached the start of text,we have to use findIndexForward() as this method can not handle it
                findIndexForward(startPosition, index, dest);
                return;
            }
        }
        int dColumn = index - workIndex;
        if (dColumn > 0) {
            workLine++;
            workColumn = dColumn - 1;
        }
        dest.character = workColumn;
        dest.line = workLine;
        dest.index = index;
    }

    private void findLiCoForward(Position start, int line, int column, Position dest) {
        if (start.line > line) {
            throw new IllegalArgumentException("can not find backward from findLiCoForward()");
        }
        int workLine = start.line;
        int workIndex = start.index;
        {
            //Make index to left of line
            workIndex = workIndex - start.character;
        }
        while (workLine < line) {
            workIndex += document.getColumnCount(workLine) + document.getLineSeparator(workLine).getLength();
            workLine++;
        }
        dest.character = 0;
        dest.line = workLine;
        dest.index = workIndex;
        findInLine(dest, line, column);
    }

    private void findLiCoBackward(Position start, int line, int column, Position dest) {
        if (start.line < line) {
            throw new IllegalArgumentException("can not find forward from findLiCoBackward()");
        }
        int workLine = start.line;
        int workIndex = start.index;
        {
            //Make index to the left of line
            workIndex = workIndex - start.character;
        }
        while (workLine > line) {
            workIndex -= document.getColumnCount(workLine - 1) + document.getLineSeparator(workLine - 1).getLength();
            workLine--;
        }
        dest.character = 0;
        dest.line = workLine;
        dest.index = workIndex;
        findInLine(dest, line, column);
    }

    private void findInLine(Position pos, int line, int column) {
        if (pos.line != line) {
            throw new IllegalArgumentException("can not find other lines with findInLine()");
        }
        pos.index = pos.index - pos.character + column;
        pos.character = column;
    }

    private synchronized void push(Position pos) {
        if (maxCacheCount <= 0) {
            return;
        }
        cachedPositions.add(pos);
        if (cachedPositions.size() > maxCacheCount) {
            cachedPositions.remove(0);
        }
    }

    /**
     * Get max cache size
     *
     * @return max cache size
     */
    protected int getMaxCacheCount() {
        return maxCacheCount;
    }

    /**
     * Set max cache size
     *
     * @param maxSize max cache size
     */
    protected void setMaxCacheCount(int maxSize) {
        maxCacheCount = maxSize;
    }

    @Override
    public int getCharIndex(int line, int column) {
        return getCharPosition(line, column).index;
    }

    @Override
    public int getCharLine(int index) {
        return getCharPosition(index).line;
    }

    @Override
    public int getCharColumn(int index) {
        return getCharPosition(index).character;
    }

    @Override
    public Position getCharPosition(int index) {
        Position pos = new Position();
        getCharPosition(index, pos);
        return pos;
    }

    @Override
    public void getCharPosition(int index, Position dest) {
        Position pos = findNearestByIndex(index);
        if (pos.index == index) {
            dest.set(pos);
        } else if (pos.index < index) {
            findIndexForward(pos, index, dest);
        } else {
            findIndexBackward(pos, index, dest);
        }
        if (Math.abs(index - pos.index) >= thresholdIndex) {
            push(dest.copy());
        }
    }

    @Override
    public Position getCharPosition(int line, int column) {
        Position pos = new Position();
        getCharPosition(line, column, pos);
        return pos;
    }

    @Override
    public void getCharPosition(int line, int column, Position dest) {
        Position pos = findNearestByLine(line);
        if (pos.line == line) {
            dest.set(pos);
            if (pos.character == column) {
                return;
            }
            findInLine(dest, line, column);
        } else if (pos.line < line) {
            findLiCoForward(pos, line, column, dest);
        } else {
            findLiCoBackward(pos, line, column, dest);
        }
        if (Math.abs(pos.line - line) > thresholdLine) {
            push(dest.copy());
        }
    }

    @Override
    public void onInsert(Document document, Position start, Position end, CharSequence insertedContent) {
        for (Position pos : cachedPositions) {
            if (pos.line == start.line) {
                if (pos.character >= start.character) {
                    pos.index += insertedContent.length();
                    pos.line += end.line - start.line;
                    pos.character = end.character + pos.character - start.character;
                }
            } else if (pos.line > start.line) {
                pos.index += insertedContent.length();
                pos.line += end.line - start.line;
            }
        }
        updateEnd();
    }

    @Override
    public void onDelete(Document document, Position start, Position end, CharSequence deletedContent) {
        List<Position> garbage = new ArrayList<>();
        for (Position pos : cachedPositions) {
            if (pos.line == start.line) {
                if (pos.character >= start.character)
                    garbage.add(pos);
            } else if (pos.line > start.line) {
                if (pos.line < end.line) {
                    garbage.add(pos);
                } else if (pos.line == end.line) {
                    garbage.add(pos);
                } else {
                    pos.index -= deletedContent.length();
                    pos.line -= end.line - start.line;
                }
            }
        }
        cachedPositions.removeAll(garbage);
        updateEnd();
    }
}

