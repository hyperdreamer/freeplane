package org.freeplane.plugin.graph.canvas.title;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.Objects;

import org.freeplane.plugin.graph.projection.input.TitleText;

/** Degraded-text construction and the character truncation shared with plain titles. */
public final class TitleTruncation {
    private static final String ELLIPSIS = "\u2026";
    private static final double RASTER_SCALE = 3.0;
    private static final double MAX_GAP_SEARCH_PIXELS = 24.0;

    private TitleTruncation() {
    }

    /** The text a degraded title displays: plain runs verbatim, formulas as their raw source. */
    public static String degradedPlainText(final TitleText title) {
        Objects.requireNonNull(title, "title");
        final StringBuilder text = new StringBuilder();
        for (final TitleText.Run run : title.runs()) {
            text.append(run instanceof TitleText.Math ? ((TitleText.Math) run).rawSource()
                : ((TitleText.Plain) run).text());
        }
        return text.toString();
    }

    public static boolean fits(final String text, final Font font, final double limit) {
        return width(text, font) <= limit;
    }

    /** Mirrors {@code ScreenLabelPlacement.truncateTo}; equality is asserted from a canvas-package test. */
    public static String truncated(final String text, final Font font, final double limit) {
        if (width(text, font) <= limit) {
            return text;
        }
        for (int cut = text.length() - 1; cut > 2; cut--) {
            final String candidate = stripTrailing(text.substring(0, cut)) + ELLIPSIS;
            if (width(candidate, font) <= limit) {
                return candidate;
            }
        }
        return text.substring(0, Math.min(3, text.length())) + ELLIPSIS;
    }

    static double renderedPrefixWidth(final TitleRow row, final double maxWidth, final double zoom) {
        if (!(maxWidth > 0.0)) {
            return 0.0;
        }
        final double scale = zoom * RASTER_SCALE;
        final int columns = (int) Math.floor(maxWidth * scale);
        final BufferedImage image = new BufferedImage(columns + 1,
            Math.max(1, (int) Math.ceil(row.height() * scale) + 1), BufferedImage.TYPE_INT_ARGB);
        final Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            graphics.scale(scale, scale);
            TitlePainter.paint(graphics, row, row.width() * 0.5, row.height() * 0.5, zoom, Color.BLACK,
                AffineTransform.getScaleInstance(RASTER_SCALE, RASTER_SCALE));
        }
        finally {
            graphics.dispose();
        }
        final int firstColumn = Math.max(1, columns - (int) (MAX_GAP_SEARCH_PIXELS * RASTER_SCALE));
        for (int column = columns; column >= firstColumn; column--) {
            boolean clear = true;
            for (int y = 0; y < image.getHeight(); y++) {
                if ((image.getRGB(column, y) >>> 24) > 4 || (image.getRGB(column - 1, y) >>> 24) > 4) {
                    clear = false;
                    break;
                }
            }
            if (clear) {
                return column / scale;
            }
        }
        return maxWidth;
    }

    private static double width(final String text, final Font font) {
        final Rectangle2D bounds = font.getStringBounds(text, TitleMetrics.SCREEN_FRC);
        return bounds.getWidth();
    }

    private static String stripTrailing(final String value) {
        int end = value.length();
        while (end > 0 && Character.isWhitespace(value.charAt(end - 1))) {
            end--;
        }
        return value.substring(0, end);
    }
}
