package org.freeplane.plugin.graph.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import org.freeplane.features.map.NodeModel;
import org.freeplane.features.nodestyle.NodeStyleModel;
import org.freeplane.plugin.graph.projection.input.SafeNodeLabel;
import org.freeplane.plugin.graph.projection.input.TitleText;
import org.junit.Test;

public class DelimitedNodeTitleShould {
    private final SafeNodeLabelExtractor extractor = new SafeNodeLabelExtractor();

    @Test
    public void preservesWordsOutsideDollarPairs() {
        SafeNodeLabel label = extractor.extract(new NodeModel(
            "\\latex Theorem: $ON$ is transitive and is well-ordered by $\\in$", null));

        assertThat(label.title().runs()).containsExactly(new TitleText.Plain("Theorem: "),
            new TitleText.Math("ON", "$ON$"),
            new TitleText.Plain(" is transitive and is well-ordered by "),
            new TitleText.Math("\\in", "$\\in$"));
    }

    @Test
    public void parsesTheCompleteDoubleDollarFormulaBeyondTheDisplayCap() {
        String body = "Theorem: $$\\forall n\\in\\omega\\left(x\\text{ is transitive}"
            + "\\to\\bigcup^{}^n x\\subseteq x\\right)$$";
        SafeNodeLabel label = extractor.extract(new NodeModel("\\latex " + body, null));

        assertThat(label.displayText()).hasSize(80).endsWith("...");
        assertThat(label.fullText()).isEqualTo(body);
        assertThat(label.title().runs()).containsExactly(new TitleText.Plain("Theorem: "),
            new TitleText.Math("\\forall n\\in\\omega\\left(x\\text{ is transitive}"
                + "\\to\\bigcup^{}^n x\\subseteq x\\right)", body.substring(9)));
        assertThat(label.title().plainSource()).isEqualTo(body);
    }

    @Test
    public void parsesLongOrdinaryTitlesBeforeApplyingTheDisplayCap() {
        String prefix = new String(new char[78]).replace('\0', 'a');
        SafeNodeLabel label = extractor.extract(new NodeModel(prefix + " $\\alpha$", null));

        assertThat(label.displayText()).hasSize(80);
        assertThat(label.title().runs()).containsExactly(new TitleText.Plain(prefix + " "),
            new TitleText.Math("\\alpha", "$\\alpha$"));
    }

    @Test
    public void patternFormatsAlsoRequireDollarDelimitersForMath() {
        for (String format : new String[] {"latexPatternFormat", "unparsedLatexPatternFormat",
                "markdownPatternFormat"}) {
            NodeModel node = new NodeModel("\\latex Theorem: $x$ holds", null);
            NodeStyleModel.setNodeFormat(node, format);
            SafeNodeLabel label = extractor.extract(node);

            assertThat(label.fullText()).isEqualTo("\\latex Theorem: $x$ holds");
            assertThat(label.title().runs()).containsExactly(new TitleText.Plain("Theorem: "),
                new TitleText.Math("x", "$x$"), new TitleText.Plain(" holds"));
        }
    }

    @Test
    public void leavesUndelimitedLatexCommandsAsOrdinaryText() {
        SafeNodeLabel label = extractor.extract(new NodeModel("\\latex Theorem: \\alpha", null));

        assertThat(label.title().hasMath()).isFalse();
        assertThat(label.title().plainSource()).isEqualTo("Theorem: \\alpha");
    }

    @Test
    public void stripsOnlyOneDeclarationWithLeadingWhitespace() {
        SafeNodeLabel label = extractor.extract(new NodeModel("  \\latex \\latex $a$", null));

        assertThat(label.title().runs()).containsExactly(new TitleText.Plain("\\latex "),
            new TitleText.Math("a", "$a$"));
    }

    @Test
    public void preservesEscapedDollarsAndSpacesAroundMath() {
        SafeNodeLabel label = extractor.extract(new NodeModel("\\latex costs \\$5 and $\\alpha$", null));

        assertThat(label.title().runs()).containsExactly(new TitleText.Plain("costs $5 and "),
            new TitleText.Math("\\alpha", "$\\alpha$"));
    }
}
