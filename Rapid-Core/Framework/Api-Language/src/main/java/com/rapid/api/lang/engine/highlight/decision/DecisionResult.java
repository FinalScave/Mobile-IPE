package com.rapid.api.lang.engine.highlight.decision;

import android.graphics.drawable.Drawable;

public final class DecisionResult {
    public ResultKind kind;
    public Content content;

    public DecisionResult() {
    }

    public DecisionResult(ResultKind kind, Content content) {
        this.kind = kind;
        this.content = content;
    }

    public <T extends Content> T getContent() {
        return (T) content;
    }

    public static class Content {}

    public static class StyleContent extends Content {
        public int foregroundId;
        public int backgroundId;
        public boolean bold;
        public boolean italic;

        public StyleContent() {
        }

        public StyleContent(int foregroundId) {
            this.foregroundId = foregroundId;
        }

        public StyleContent(int foregroundId, boolean bold, boolean italic) {
            this.foregroundId = foregroundId;
            this.bold = bold;
            this.italic = italic;
        }
    }

    public static class IconContent extends Content{
        public Drawable drawable;
        public IconContent(Drawable drawable) {
            this.drawable = drawable;
        }
    }

    public static class BlockContent extends Content {
        public boolean keepHeadAlign;
        public boolean overLine;

        public BlockContent() {
        }

        public BlockContent(boolean keepHeadAlign) {
            this.keepHeadAlign = keepHeadAlign;
        }

        public BlockContent(boolean keepHeadAlign, boolean overLine) {
            this.keepHeadAlign = keepHeadAlign;
            this.overLine = overLine;
        }
    }

    public static class BracketContent extends Content {
        public int leftIndex;
        public int leftLength = 1;
        public int rightIndex;
        public int rightLength = 1;

        public BracketContent() {
        }

        public BracketContent(int leftIndex, int rightIndex) {
            this.leftIndex = leftIndex;
            this.rightIndex = rightIndex;
        }

        public BracketContent(int leftIndex, int leftLength, int rightIndex, int rightLength) {
            this.leftIndex = leftIndex;
            this.leftLength = leftLength;
            this.rightIndex = rightIndex;
            this.rightLength = rightLength;
        }
    }

    public enum ResultKind {
        ACCEPT,
        REFUSE,
        BLOCK_HEAD,
        BLOCK_TAIL,
        ICON
    }
}
