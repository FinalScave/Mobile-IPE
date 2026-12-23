package com.fluid.afm.markdown;

import org.commonmark.ext.gfm.strikethrough.Strikethrough;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.commonmark.ext.gfm.tables.TableBlock;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.BulletList;
import org.commonmark.node.Emphasis;
import org.commonmark.node.FencedCodeBlock;
import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.node.OrderedList;
import org.commonmark.node.Paragraph;
import org.commonmark.node.StrongEmphasis;
import org.commonmark.parser.Parser;
import org.junit.Test;

import java.util.Arrays;

import io.noties.markwon.ext.tasklist.TaskListItem;
import io.noties.markwon.ext.tasklist.TaskListPlugin;
import io.noties.markwon.inlineparser.MarkwonInlineParser;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MarkdownSyntaxTest {

    private Parser createParser() {
        Parser.Builder builder = new Parser.Builder()
                .extensions(Arrays.asList(
                        TablesExtension.create(),
                        StrikethroughExtension.create()
                ))
                .inlineParserFactory(MarkwonInlineParser.factoryBuilder().build());

        TaskListPlugin.create((android.graphics.drawable.Drawable) null)
                .configureParser(builder);

        return builder.build();
    }

    private void assertParses(String markdown, Class<? extends Node> expectedNode) {
        Parser parser = createParser();
        Node document = parser.parse(markdown);
        assertNotNull(document);
        
        boolean found = findNode(document, expectedNode);
        
        assertTrue("Expected node type " + expectedNode.getSimpleName() + " not found in parsing result of: " + markdown, found);
    }

    private boolean findNode(Node parent, Class<? extends Node> target) {
        Node child = parent.getFirstChild();
        while (child != null) {
            if (target.isInstance(child)) {
                return true;
            }
            if (findNode(child, target)) {
                return true;
            }
            child = child.getNext();
        }
        return false;
    }

    @Test
    public void testHeading() {
        assertParses("# Heading 1", Heading.class);
        assertParses("## Heading 2", Heading.class);
    }

    @Test
    public void testLists() {
        assertParses("- Item 1", BulletList.class);
        assertParses("1. Item 1", OrderedList.class);
    }

    @Test
    public void testEmphasis() {
        assertParses("*Italic*", Emphasis.class);
        assertParses("**Bold**", StrongEmphasis.class);
    }

    @Test
    public void testCodeBlock() {
        assertParses("```\ncode\n```", FencedCodeBlock.class);
    }

    @Test
    public void testJavaCodeBlock() {
        String markdown = "```java\nSystem.out.println(\"Hello\");\n```";
        Parser parser = createParser();
        Node document = parser.parse(markdown);
        
        Node child = document.getFirstChild();
        assertTrue(child instanceof FencedCodeBlock);
        FencedCodeBlock codeBlock = (FencedCodeBlock) child;
        
        // 验证语言标识是否被正确解析
        org.junit.Assert.assertEquals("java", codeBlock.getInfo());
        assertTrue(codeBlock.getLiteral().contains("System.out.println"));
    }

    @Test
    public void testTable() {
        String table = "| Header | Header |\n| --- | --- |\n| Cell | Cell |";
        assertParses(table, TableBlock.class);
    }

    @Test
    public void testStrikethrough() {
        assertParses("~~Strike~~", Strikethrough.class);
    }

    @Test
    public void testTaskList() {
        assertParses("- [ ] Task", TaskListItem.class);
        assertParses("- [x] Done", TaskListItem.class);
    }

    @Test
    public void testMathBm() {
        String input = "$ \\bm{test} $";
        // Simulate the plugin logic
        String regex = "\\${1,2}\\s*\\\\bm\\{([A-Za-z]{1,9})\\}\\s*\\${1,2}";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(input);
        StringBuffer output = new StringBuffer();
        while (matcher.find()) {
            String content = matcher.group(1);
            matcher.appendReplacement(output, "***" + content + "***");
        }
        matcher.appendTail(output);
        String processed = output.toString();

        // "***test***" should be StrongEmphasis AND Emphasis
        assertParses(processed, StrongEmphasis.class);
        assertParses(processed, Emphasis.class);
    }

    @Test
    public void testDefinitionList() {
        String input = "Term\n: Definition";
        com.fluid.afm.markdown.list.DefinitionListPlugin plugin = com.fluid.afm.markdown.list.DefinitionListPlugin.create();
        String processed = plugin.processMarkdown(input);
        
        assertTrue(processed.contains("<dl>"));
        assertTrue(processed.contains("<dt>Term</dt>"));
        assertTrue(processed.contains("<dd>Definition</dd>"));
    }

    @Test
    public void testMalformedHeading() {
        // Case 1: Malformed input (no newline before ##)
        String malformed = "Some text## Heading";
        Parser parser = createParser();
        Node document = parser.parse(malformed);
        
        // Should NOT find a Heading node, it should be just text/paragraph
        boolean foundHeading = findNode(document, Heading.class);
        org.junit.Assert.assertFalse("Malformed text 'text## Heading' should NOT be parsed as Heading", foundHeading);

        // Case 2: Fixed input (with newline)
        String fixed = "Some text\n## Heading";
        document = parser.parse(fixed);
        foundHeading = findNode(document, Heading.class);
        assertTrue("Fixed text 'text\\n## Heading' SHOULD be parsed as Heading", foundHeading);
        
        // Case 3: Simulate a fix using Regex
        // Replace "non-newline" followed by "## " with "newline ## "
        // Note: This is a simple heuristic, might need refinement to avoid code blocks etc.
        String regex = "(?<!\\n)(#{1,6}\\s)";
        String simulatedFix = malformed.replaceAll(regex, "\n$1");
        // "Some text\n## Heading"
        document = parser.parse(simulatedFix);
        foundHeading = findNode(document, Heading.class);
        assertTrue("Simulated fix should result in a Heading", foundHeading);
    }
}