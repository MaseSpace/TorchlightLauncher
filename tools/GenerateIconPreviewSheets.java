import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;

public final class GenerateIconPreviewSheets {
    private static final Path ROOT = Paths.get("").toAbsolutePath();
    private static final Path ASSETS_ROOT = ROOT.resolve("app/src/main/assets/iconpacks");
    private static final Path OUTPUT_ROOT = ROOT.resolve("app/build/reports/icon-previews");

    private static final int ICON_SIZE = 192;
    private static final int CELL_WIDTH = 220;
    private static final int CELL_HEIGHT = 250;
    private static final int COLUMNS = 4;
    private static final int OUTER_PADDING = 36;
    private static final int HEADER_HEIGHT = 96;

    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 34);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 20);

    public static void main(String[] args) throws IOException {
        Files.createDirectories(OUTPUT_ROOT);

        generateSheet(
            "Torchlight Slate",
            ASSETS_ROOT.resolve("blackberry10/icons"),
            OUTPUT_ROOT.resolve("torchlight-slate-sheet.png"),
            new Color(0xF5, 0xF7, 0xFA),
            new Color(0xE6, 0xEA, 0xF0)
        );

        generateSheet(
            "Torchlight Gloss",
            ASSETS_ROOT.resolve("blackberry7/icons"),
            OUTPUT_ROOT.resolve("torchlight-gloss-sheet.png"),
            new Color(0x18, 0x1B, 0x20),
            new Color(0x2A, 0x2F, 0x37)
        );
    }

    private static void generateSheet(
        String title,
        Path iconsDir,
        Path output,
        Color backgroundTop,
        Color backgroundBottom
    ) throws IOException {
        List<Path> icons = Files.list(iconsDir)
            .filter(path -> path.getFileName().toString().endsWith(".png"))
            .sorted(Comparator.comparing(path -> path.getFileName().toString()))
            .collect(Collectors.toList());

        int rows = (int) Math.ceil(icons.size() / (double) COLUMNS);
        int width = OUTER_PADDING * 2 + CELL_WIDTH * COLUMNS;
        int height = OUTER_PADDING * 2 + HEADER_HEIGHT + CELL_HEIGHT * rows;

        BufferedImage sheet = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        prepare(g);
        boolean lightTheme = backgroundTop.getRed() > 100;

        g.setPaint(new GradientPaint(0, 0, backgroundTop, 0, height, backgroundBottom));
        g.fillRect(0, 0, width, height);

        paintTitle(g, title, width, lightTheme);

        FontMetrics labelMetrics = g.getFontMetrics(LABEL_FONT);
        for (int index = 0; index < icons.size(); index++) {
            int row = index / COLUMNS;
            int column = index % COLUMNS;
            int x = OUTER_PADDING + column * CELL_WIDTH;
            int y = OUTER_PADDING + HEADER_HEIGHT + row * CELL_HEIGHT;
            paintCell(g, icons.get(index), x, y, labelMetrics, lightTheme);
        }

        g.dispose();
        ImageIO.write(sheet, "png", output.toFile());
    }

    private static void paintTitle(Graphics2D g, String title, int width, boolean lightTheme) {
        g.setFont(TITLE_FONT);
        FontMetrics metrics = g.getFontMetrics();
        int textWidth = metrics.stringWidth(title);
        int x = (width - textWidth) / 2;
        int y = OUTER_PADDING + metrics.getAscent();

        g.setColor(lightTheme ? new Color(255, 255, 255, 180) : new Color(0, 0, 0, 90));
        g.drawString(title, x, y + 2);
        g.setColor(lightTheme ? new Color(54, 63, 73) : new Color(244, 247, 250));
        g.drawString(title, x, y);
    }

    private static void paintCell(
        Graphics2D g,
        Path iconPath,
        int x,
        int y,
        FontMetrics labelMetrics,
        boolean lightTheme
    ) throws IOException {
        Color card = lightTheme ? new Color(255, 255, 255, 182) : new Color(255, 255, 255, 24);
        Color border = lightTheme ? new Color(112, 124, 138, 52) : new Color(255, 255, 255, 38);
        Color text = lightTheme ? new Color(52, 60, 69) : new Color(242, 245, 248);

        RoundRectangle2D cardShape = new RoundRectangle2D.Double(x + 6, y + 6, CELL_WIDTH - 12, CELL_HEIGHT - 12, 26, 26);
        g.setColor(new Color(0, 0, 0, lightTheme ? 18 : 28));
        g.fill(new RoundRectangle2D.Double(x + 10, y + 14, CELL_WIDTH - 20, CELL_HEIGHT - 20, 26, 26));
        g.setColor(card);
        g.fill(cardShape);
        g.setColor(border);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(cardShape);

        BufferedImage icon = ImageIO.read(iconPath.toFile());
        int iconX = x + (CELL_WIDTH - ICON_SIZE) / 2;
        int iconY = y + 12;
        g.drawImage(icon, iconX, iconY, null);

        String label = toLabel(iconPath.getFileName().toString());
        g.setFont(LABEL_FONT);
        g.setColor(text);
        drawCenteredWrappedText(g, label, x + 16, y + 206, CELL_WIDTH - 32, labelMetrics);
    }

    private static void drawCenteredWrappedText(Graphics2D g, String text, int x, int y, int width, FontMetrics metrics) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineY = y;

        for (String word : words) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (metrics.stringWidth(candidate) <= width) {
                line.setLength(0);
                line.append(candidate);
                continue;
            }
            drawCenteredLine(g, line.toString(), x, lineY, width, metrics);
            line.setLength(0);
            line.append(word);
            lineY += metrics.getHeight();
        }

        if (line.length() > 0) {
            drawCenteredLine(g, line.toString(), x, lineY, width, metrics);
        }
    }

    private static void drawCenteredLine(Graphics2D g, String text, int x, int y, int width, FontMetrics metrics) {
        int drawX = x + (width - metrics.stringWidth(text)) / 2;
        g.drawString(text, drawX, y + metrics.getAscent());
    }

    private static String toLabel(String fileName) {
        String normalized = fileName
            .replace(".png", "")
            .replace("ic_bb10_icon_pack_", "")
            .replace("ic_bb7_icon_pack_", "")
            .replace('_', ' ')
            .trim();

        return switch (normalized) {
            case "bb launcher" -> "Launcher";
            case "bbm" -> "Messages";
            case "device transfer" -> "Transfer";
            case "dtek" -> "Shield";
            case "file manager", "files manager" -> "Files";
            case "hub plus", "hubplus" -> "Hub Plus";
            case "jolt" -> "Spark";
            case "notable" -> "Notable";
            case "notes" -> "Notes";
            case "phone" -> "Phone";
            case "power center" -> "Power";
            case "pw keeper" -> "Password";
            case "search" -> "Search";
            case "task", "tasks" -> "Tasks";
            case "calendar" -> "Calendar";
            case "camera" -> "Camera";
            case "contacts" -> "Contacts";
            case "help" -> "Help";
            case "hub" -> "Hub";
            default -> capitalizeWords(normalized);
        };
    }

    private static String capitalizeWords(String input) {
        String[] words = input.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.isBlank()) {
                continue;
            }
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                result.append(word.substring(1));
            }
        }
        return result.toString();
    }

    private static void prepare(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }
}
