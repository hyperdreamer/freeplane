package org.freeplane.plugin.graph.canvas.title;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

import org.freeplane.plugin.graph.projection.input.TitleTextParser;
import org.junit.Test;

public class RenderedTitleTruncationShould {
    private static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final String[] TITLES = {
        "Theorem: $$\\forall n\\in\\omega\\left(x\\text{ is transitive}"
            + "\\to\\bigcup^{}^n x\\subseteq x\\right)$$",
        "Theorem: $ON$ is transitive and is well-ordered by $\\in$",
        "$\\overline{abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwxyz}$"
    };

    @Test
    public void shortenedRowsKeepTheirRenderedPrefixAndEllipsisInsideTheWidthLimit() {
        FormulaIcons icons = new FormulaIcons();
        TitleMeasurer measurer = new TitleMeasurer(icons, 100);
        measurer.beginPass(1L);
        for (String source : TITLES) {
            MeasuredTitle measured = measurer.measure(TitleTextParser.parse(source, false), FONT);
            for (double zoom : new double[] {0.5, 1.0, 1.6, 2.0}) {
                TitleRow full = TitleRow.resolve(measured, icons, FONT, zoom);
                for (double limit : new double[] {130.0, 150.0, 200.0}) {
                    TitleRow shortened = full.shortenedTo(limit / zoom, icons, FONT, zoom);
                    assertThat(shortened.form()).isEqualTo(TitleRow.Form.RENDERED);
                    assertThat(shortened.truncated()).isTrue();
                    assertThat(shortened.width() * zoom).isLessThanOrEqualTo(limit + 1.0e-9);
                    assertThat(shortened.runs()).isEqualTo(full.runs());
                    for (double displayScale : new double[] {1.0, 1.5}) {
                        BufferedImage image = paint(shortened, zoom, displayScale);
                        assertWithinWidth(image, shortened, zoom, displayScale);
                        assertPrefixMatches(paint(full, zoom, displayScale), image, shortened, zoom,
                            displayScale);
                        int ellipsisLeft = (int) Math.ceil(12.0
                            + (20.0 + shortened.ellipsis().x() * zoom) * displayScale);
                        int ellipsisRight = (int) Math.floor(12.0
                            + (20.0 + shortened.width() * zoom) * displayScale);
                        assertThat(ink(image, ellipsisLeft, ellipsisRight)).isGreaterThan(3);
                    }
                }
            }
        }
    }

    @Test
    public void rowsThatFitKeepTheirOriginalGeometryAndRuns() {
        FormulaIcons icons = new FormulaIcons();
        TitleMeasurer measurer = new TitleMeasurer(icons, 10);
        measurer.beginPass(1L);
        TitleRow row = TitleRow.resolve(measurer.measure(TitleTextParser.parse("text $x$", false), FONT),
            icons, FONT, 1.0);

        assertThat(row.shortenedTo(200.0, icons, FONT, 1.0)).isSameAs(row);
        assertThat(row.truncated()).isFalse();
    }

    private static BufferedImage paint(TitleRow row, double zoom, double displayScale) {
        BufferedImage image = new BufferedImage((int) Math.ceil(640.0 * displayScale),
            (int) Math.ceil(120.0 * displayScale), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            AffineTransform base = AffineTransform.getTranslateInstance(12.0, 8.0);
            base.scale(displayScale, displayScale);
            graphics.setTransform(base);
            graphics.scale(zoom, zoom);
            graphics.setClip(new Rectangle2D.Double(0.0, 0.0, 620.0 / zoom, 110.0 / zoom));
            AffineTransform originalTransform = graphics.getTransform();
            Rectangle2D originalClip = graphics.getClip().getBounds2D();
            TitlePainter.paint(graphics, row, 20.0 / zoom + row.width() * 0.5, 40.0 / zoom,
                zoom, Color.BLACK, base);
            assertThat(graphics.getTransform()).isEqualTo(originalTransform);
            assertThat(graphics.getClip().getBounds2D()).isEqualTo(originalClip);
        }
        finally {
            graphics.dispose();
        }
        return image;
    }

    private static void assertWithinWidth(BufferedImage image, TitleRow row, double zoom,
            double displayScale) {
        int left = (int) Math.floor(12.0 + 20.0 * displayScale) - 1;
        int right = (int) Math.ceil(12.0 + (20.0 + row.width() * zoom) * displayScale) + 1;
        assertThat(ink(image, 0, left)).isZero();
        assertThat(ink(image, right, image.getWidth())).isZero();
    }

    private static void assertPrefixMatches(BufferedImage full, BufferedImage shortened, TitleRow row,
            double zoom, double displayScale) {
        int left = (int) Math.ceil(12.0 + 20.0 * displayScale) + 2;
        int right = (int) Math.floor(12.0 + (20.0 + row.contentWidth() * zoom) * displayScale) - 2;
        assertThat(ink(shortened, left, right)).isGreaterThan(20);
        for (int x = left; x < right; x++) {
            for (int y = 0; y < shortened.getHeight(); y++) {
                assertThat(shortened.getRGB(x, y)).as("prefix pixel (%s, %s)", x, y)
                    .isEqualTo(full.getRGB(x, y));
            }
        }
    }

    private static int ink(BufferedImage image, int left, int right) {
        int count = 0;
        for (int x = Math.max(0, left); x < Math.min(right, image.getWidth()); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if ((image.getRGB(x, y) >>> 24) > 4) {
                    count++;
                }
            }
        }
        return count;
    }
}
