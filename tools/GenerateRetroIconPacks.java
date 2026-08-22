import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

public final class GenerateRetroIconPacks {
    private static final int SIZE = 192;
    private static final Path ROOT = Paths.get("").toAbsolutePath();
    private static final Path ICON_PACKS_ROOT = ROOT.resolve("app/src/main/assets/iconpacks");

    private static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 36);
    private static final Font NUMBER_FONT = new Font("SansSerif", Font.BOLD, 92);
    private static final Font QUESTION_FONT = new Font("SansSerif", Font.BOLD, 116);

    private enum Theme {
        SLATE,
        GLOSS
    }

    private enum Glyph {
        HOME,
        CHAT,
        CALENDAR,
        CAMERA,
        CONTACTS,
        TRANSFER,
        SHIELD,
        FOLDER,
        HELP,
        HUB,
        HUB_PLUS,
        SPARK,
        PEN,
        NOTES,
        PHONE,
        GAUGE,
        LOCK,
        SEARCH,
        TASKS
    }

    private record IconSpec(String fileName, Glyph glyph, Color accent) {}

    private record PackSpec(
        String label,
        Path directory,
        Theme theme,
        List<IconSpec> icons,
        String readmeBody
    ) {}

    public static void main(String[] args) throws IOException {
        generatePack(slaterPack());
        generatePack(glossPack());
        System.out.println("Generated retro icon packs in " + ICON_PACKS_ROOT);
    }

    private static PackSpec slaterPack() {
        return new PackSpec(
            "Torchlight Slate",
            ICON_PACKS_ROOT.resolve("blackberry10"),
            Theme.SLATE,
            List.of(
                new IconSpec("ic_bb10_icon_pack_bb_launcher.png", Glyph.HOME, color("#7BE0C1")),
                new IconSpec("ic_bb10_icon_pack_bbm.png", Glyph.CHAT, color("#6A88FF")),
                new IconSpec("ic_bb10_icon_pack_calendar.png", Glyph.CALENDAR, color("#7CAF17")),
                new IconSpec("ic_bb10_icon_pack_camera.png", Glyph.CAMERA, color("#3EB1E9")),
                new IconSpec("ic_bb10_icon_pack_contacts.png", Glyph.CONTACTS, color("#E08A38")),
                new IconSpec("ic_bb10_icon_pack_device_transfer.png", Glyph.TRANSFER, color("#27BDB0")),
                new IconSpec("ic_bb10_icon_pack_dtek.png", Glyph.SHIELD, color("#3AA866")),
                new IconSpec("ic_bb10_icon_pack_file_manager.png", Glyph.FOLDER, color("#D48B3A")),
                new IconSpec("ic_bb10_icon_pack_help.png", Glyph.HELP, color("#E1A622")),
                new IconSpec("ic_bb10_icon_pack_hub.png", Glyph.HUB, color("#557DBB")),
                new IconSpec("ic_bb10_icon_pack_hubplus.png", Glyph.HUB_PLUS, color("#4E8FD8")),
                new IconSpec("ic_bb10_icon_pack_jolt.png", Glyph.SPARK, color("#F0C84C")),
                new IconSpec("ic_bb10_icon_pack_notable.png", Glyph.PEN, color("#DD7461")),
                new IconSpec("ic_bb10_icon_pack_notes.png", Glyph.NOTES, color("#5A9BE1")),
                new IconSpec("ic_bb10_icon_pack_phone.png", Glyph.PHONE, color("#59B947")),
                new IconSpec("ic_bb10_icon_pack_power_center.png", Glyph.GAUGE, color("#E58D40")),
                new IconSpec("ic_bb10_icon_pack_pw_keeper.png", Glyph.LOCK, color("#CBA33A")),
                new IconSpec("ic_bb10_icon_pack_search.png", Glyph.SEARCH, color("#4FB6DB")),
                new IconSpec("ic_bb10_icon_pack_tasks.png", Glyph.TASKS, color("#6CBD58"))
            ),
            """
            Torchlight Slate

            Original matte icon pack generated for Torchlight Launcher.
            Inspired by early smartphone productivity iconography, but redrawn from scratch
            with new silhouettes, new lighting, and a unified slate-paper style.
            """
        );
    }

    private static PackSpec glossPack() {
        return new PackSpec(
            "Torchlight Gloss",
            ICON_PACKS_ROOT.resolve("blackberry7"),
            Theme.GLOSS,
            List.of(
                new IconSpec("ic_bb7_icon_pack_bb_launcher.png", Glyph.HOME, color("#89E2C6")),
                new IconSpec("ic_bb7_icon_pack_bbm.png", Glyph.CHAT, color("#70C661")),
                new IconSpec("ic_bb7_icon_pack_calendar.png", Glyph.CALENDAR, color("#86C12E")),
                new IconSpec("ic_bb7_icon_pack_camera.png", Glyph.CAMERA, color("#52B7F2")),
                new IconSpec("ic_bb7_icon_pack_contacts.png", Glyph.CONTACTS, color("#F1A54B")),
                new IconSpec("ic_bb7_icon_pack_device_transfer.png", Glyph.TRANSFER, color("#5BC7C2")),
                new IconSpec("ic_bb7_icon_pack_dtek.png", Glyph.SHIELD, color("#5BC072")),
                new IconSpec("ic_bb7_icon_pack_files_manager.png", Glyph.FOLDER, color("#F2A13F")),
                new IconSpec("ic_bb7_icon_pack_help.png", Glyph.HELP, color("#F4C449")),
                new IconSpec("ic_bb7_icon_pack_hub.png", Glyph.HUB, color("#7FA2DD")),
                new IconSpec("ic_bb7_icon_pack_hub_plus.png", Glyph.HUB_PLUS, color("#66B5F2")),
                new IconSpec("ic_bb7_icon_pack_jolt.png", Glyph.SPARK, color("#F7D84D")),
                new IconSpec("ic_bb7_icon_pack_notable.png", Glyph.PEN, color("#F28775")),
                new IconSpec("ic_bb7_icon_pack_notes.png", Glyph.NOTES, color("#8DB5F4")),
                new IconSpec("ic_bb7_icon_pack_phone.png", Glyph.PHONE, color("#76CF59")),
                new IconSpec("ic_bb7_icon_pack_power_center.png", Glyph.GAUGE, color("#F59D55")),
                new IconSpec("ic_bb7_icon_pack_pw_keeper.png", Glyph.LOCK, color("#E8C55B")),
                new IconSpec("ic_bb7_icon_pack_search.png", Glyph.SEARCH, color("#6BCBF7")),
                new IconSpec("ic_bb7_icon_pack_task.png", Glyph.TASKS, color("#8CCD64"))
            ),
            """
            Torchlight Gloss

            Original glossy icon pack generated for Torchlight Launcher.
            Inspired by classic circular launcher buttons, but redrawn from scratch
            with a new glossy shell, new glyphs, and a cleaner modern contrast pass.
            """
        );
    }

    private static void generatePack(PackSpec pack) throws IOException {
        Files.createDirectories(pack.directory());
        Files.createDirectories(pack.directory().resolve("icons"));

        for (IconSpec icon : pack.icons()) {
            writePng(pack.directory().resolve("icons").resolve(icon.fileName()), renderIcon(pack.theme(), icon));
        }

        writePng(pack.directory().resolve("preview.png"), renderPreview(pack.theme()));
        writeReadme(pack);
    }

    private static void writeReadme(PackSpec pack) throws IOException {
        Files.writeString(
            pack.directory().resolve("README.txt"),
            pack.readmeBody().trim() + System.lineSeparator(),
            StandardCharsets.UTF_8
        );
    }

    private static BufferedImage renderIcon(Theme theme, IconSpec icon) {
        BufferedImage image = blank();
        Graphics2D g = image.createGraphics();
        prepare(g);

        if (theme == Theme.SLATE) {
            paintSlateBase(g);
            paintGlyph(g, icon.glyph(), icon.accent(), theme);
        } else {
            paintGlossBase(g);
            paintGlyph(g, icon.glyph(), icon.accent(), theme);
        }

        g.dispose();
        return image;
    }

    private static BufferedImage renderPreview(Theme theme) {
        BufferedImage image = blank();
        Graphics2D g = image.createGraphics();
        prepare(g);

        if (theme == Theme.SLATE) {
            paintSlatePreview(g);
        } else {
            paintGlossPreview(g);
        }

        g.dispose();
        return image;
    }

    private static void paintSlateBase(Graphics2D g) {
        Shape shadow = new RoundRectangle2D.Double(22, 24, 148, 148, 34, 34);
        g.setPaint(new Color(0, 0, 0, 28));
        g.translate(0, 6);
        g.fill(shadow);
        g.translate(0, -6);

        Shape card = new RoundRectangle2D.Double(20, 18, 152, 152, 34, 34);
        g.setPaint(new LinearGradientPaint(
            20f, 18f, 20f, 170f,
            new float[] {0f, 0.5f, 1f},
            new Color[] {color("#FAFAFA"), color("#F0F1F3"), color("#D9DDE3")}
        ));
        g.fill(card);

        g.setPaint(new Color(255, 255, 255, 170));
        g.fill(new RoundRectangle2D.Double(30, 28, 132, 38, 22, 22));

        g.setPaint(new Color(102, 112, 126, 42));
        g.setStroke(new BasicStroke(2.2f));
        g.draw(card);

        g.setPaint(new LinearGradientPaint(
            30f, 125f, 142f, 170f,
            new float[] {0f, 1f},
            new Color[] {new Color(0, 0, 0, 0), new Color(72, 80, 92, 36)}
        ));
        g.fill(new RoundRectangle2D.Double(30, 118, 120, 40, 28, 28));
    }

    private static void paintGlossBase(Graphics2D g) {
        Shape shadow = new Ellipse2D.Double(18, 24, 156, 156);
        g.setPaint(new RadialGradientPaint(
            96f, 112f, 82f,
            new float[] {0.5f, 1f},
            new Color[] {new Color(0, 0, 0, 0), new Color(0, 0, 0, 54)}
        ));
        g.fill(shadow);

        Shape outer = new Ellipse2D.Double(18, 18, 156, 156);
        g.setPaint(new LinearGradientPaint(
            18f, 18f, 18f, 174f,
            new float[] {0f, 0.25f, 1f},
            new Color[] {color("#B4B7BC"), color("#DEE1E6"), color("#6D7178")}
        ));
        g.fill(outer);

        Shape inner = new Ellipse2D.Double(26, 26, 140, 140);
        g.setPaint(new LinearGradientPaint(
            26f, 26f, 166f, 166f,
            new float[] {0f, 0.55f, 1f},
            new Color[] {color("#4E525B"), color("#2D3137"), color("#111418")}
        ));
        g.fill(inner);

        g.setClip(inner);
        g.setPaint(new GradientPaint(42, 36, new Color(255, 255, 255, 72), 124, 96, new Color(255, 255, 255, 0)));
        g.fill(new RoundRectangle2D.Double(42, 36, 96, 40, 20, 20));
        Path2D sheen = new Path2D.Double();
        sheen.moveTo(70, 34);
        sheen.lineTo(164, 128);
        sheen.lineTo(164, 164);
        sheen.lineTo(108, 164);
        sheen.closePath();
        g.setPaint(new Color(255, 255, 255, 16));
        g.fill(sheen);
        g.setClip(null);

        g.setPaint(new Color(255, 255, 255, 46));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Ellipse2D.Double(27, 27, 138, 138));
    }

    private static void paintSlatePreview(Graphics2D g) {
        Shape tile = new RoundRectangle2D.Double(22, 22, 148, 148, 18, 18);
        g.setPaint(new LinearGradientPaint(
            22f, 22f, 170f, 170f,
            new float[] {0f, 1f},
            new Color[] {color("#575B61"), color("#2C2F34")}
        ));
        g.fill(tile);
        g.setPaint(new Color(255, 255, 255, 50));
        g.setStroke(new BasicStroke(2f));
        g.draw(tile);
        drawTorchMark(g, 96, 88, 68, color("#F5F7FA"), color("#86E0C2"));
    }

    private static void paintGlossPreview(Graphics2D g) {
        paintGlossBase(g);
        drawTorchMark(g, 96, 92, 72, color("#F2F5F9"), color("#A4E4CE"));
    }

    private static void drawTorchMark(Graphics2D g, double centerX, double centerY, double size, Color stroke, Color accent) {
        Stroke oldStroke = g.getStroke();
        g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D roof = new Path2D.Double();
        roof.moveTo(centerX - size * 0.42, centerY - size * 0.02);
        roof.lineTo(centerX, centerY - size * 0.38);
        roof.lineTo(centerX + size * 0.42, centerY - size * 0.02);
        roof.lineTo(centerX + size * 0.42, centerY + size * 0.34);
        g.setPaint(stroke);
        g.draw(roof);
        g.draw(new Line2D.Double(centerX - size * 0.42, centerY + size * 0.34, centerX - size * 0.42, centerY - size * 0.02));

        g.setPaint(accent);
        double dot = size * 0.08;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3 - row; col++) {
                double x = centerX - size * 0.14 + col * dot * 1.35 + row * dot * 0.55;
                double y = centerY + size * 0.12 + row * dot * 1.18;
                g.fill(new RoundRectangle2D.Double(x, y, dot, dot, dot * 0.45, dot * 0.45));
            }
        }
        g.setStroke(oldStroke);
    }

    private static void paintGlyph(Graphics2D g, Glyph glyph, Color accent, Theme theme) {
        Color ink = theme == Theme.SLATE ? color("#30343A") : color("#F1F5F8");
        Color shadow = theme == Theme.SLATE ? new Color(255, 255, 255, 72) : new Color(0, 0, 0, 58);
        int strokeWidth = theme == Theme.SLATE ? 10 : 9;

        switch (glyph) {
            case HOME -> drawHomeGlyph(g, ink, accent, theme);
            case CHAT -> drawChatGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case CALENDAR -> drawCalendarGlyph(g, ink, accent, theme);
            case CAMERA -> drawCameraGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case CONTACTS -> drawContactsGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case TRANSFER -> drawTransferGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case SHIELD -> drawShieldGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case FOLDER -> drawFolderGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case HELP -> drawHelpGlyph(g, ink, accent, theme);
            case HUB -> drawHubGlyph(g, ink, accent, shadow, strokeWidth, false, theme);
            case HUB_PLUS -> drawHubGlyph(g, ink, accent, shadow, strokeWidth, true, theme);
            case SPARK -> drawSparkGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case PEN -> drawPenGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case NOTES -> drawNotesGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case PHONE -> drawPhoneGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case GAUGE -> drawGaugeGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case LOCK -> drawLockGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case SEARCH -> drawSearchGlyph(g, ink, accent, shadow, strokeWidth, theme);
            case TASKS -> drawTasksGlyph(g, ink, accent, shadow, strokeWidth, theme);
        }
    }

    private static void drawHomeGlyph(Graphics2D g, Color ink, Color accent, Theme theme) {
        drawTorchMark(g, 96, theme == Theme.SLATE ? 98 : 100, theme == Theme.SLATE ? 64 : 70, ink, accent);
    }

    private static void drawChatGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        drawBubble(g, 58, 72, 72, 46, 16, accent, shadow, true);
        drawBubble(g, 84, 92, 52, 36, 14, ink, shadow, false);
    }

    private static void drawBubble(Graphics2D g, double x, double y, double w, double h, double radius, Color fill, Color shadow, boolean leftTail) {
        g.setPaint(shadow);
        g.fill(new RoundRectangle2D.Double(x + 3, y + 5, w, h, radius, radius));
        g.setPaint(fill);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, radius, radius));
        Path2D tail = new Path2D.Double();
        if (leftTail) {
            tail.moveTo(x + 18, y + h - 2);
            tail.lineTo(x + 4, y + h + 14);
            tail.lineTo(x + 26, y + h + 2);
        } else {
            tail.moveTo(x + w - 18, y + h - 2);
            tail.lineTo(x + w + 6, y + h + 12);
            tail.lineTo(x + w - 2, y + h - 8);
        }
        tail.closePath();
        g.fill(tail);
    }

    private static void drawCalendarGlyph(Graphics2D g, Color ink, Color accent, Theme theme) {
        double x = 42;
        double y = theme == Theme.SLATE ? 44 : 52;
        double w = 108;
        double h = 100;
        Shape page = new RoundRectangle2D.Double(x, y, w, h, 18, 18);
        g.setPaint(new Color(255, 255, 255, theme == Theme.SLATE ? 245 : 238));
        g.fill(page);
        g.setPaint(accent);
        g.fill(new RoundRectangle2D.Double(x, y, w, 28, 18, 18));
        g.fill(new Rectangle2D.Double(x, y + 16, w, 12));
        g.setPaint(theme == Theme.SLATE ? new Color(48, 56, 64, 54) : new Color(33, 40, 48, 70));
        for (int i = 0; i < 5; i++) {
            double cx = x + 18 + i * 18;
            g.fill(new RoundRectangle2D.Double(cx, y + 22, 8, 8, 4, 4));
        }
        g.setPaint(theme == Theme.SLATE ? color("#394047") : color("#28313B"));
        g.setFont(NUMBER_FONT);
        drawCenteredText(g, "31", new Rectangle2D.Double(x, y + 28, w, 68), 0);
        g.setPaint(theme == Theme.SLATE ? color("#F3F7FA") : new Color(255, 255, 255, 210));
        g.setFont(LABEL_FONT);
        drawCenteredText(g, "MAR", new Rectangle2D.Double(x, y, w, 28), 0);
        g.setPaint(theme == Theme.SLATE ? new Color(0, 0, 0, 18) : new Color(0, 0, 0, 30));
        g.draw(page);
    }

    private static void drawCameraGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        double x = 46;
        double y = 70;
        double w = 100;
        double h = 64;
        g.setPaint(shadow);
        g.fill(new RoundRectangle2D.Double(x + 3, y + 4, w, h, 24, 24));
        g.setPaint(theme == Theme.SLATE ? color("#3A3F46") : color("#E8EEF5"));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 24, 24));
        g.setPaint(accent);
        g.fill(new RoundRectangle2D.Double(x + 15, y + 12, 20, 10, 6, 6));
        g.setPaint(theme == Theme.SLATE ? color("#EAF2F7") : color("#40464E"));
        g.fill(new Ellipse2D.Double(71, 81, 50, 50));
        g.setPaint(accent);
        g.fill(new Ellipse2D.Double(82, 92, 28, 28));
        g.setPaint(new Color(255, 255, 255, 92));
        g.fill(new Ellipse2D.Double(89, 98, 10, 10));
    }

    private static void drawContactsGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        g.setPaint(shadow);
        g.fill(new Ellipse2D.Double(52, 62, 42, 42));
        g.fill(new Ellipse2D.Double(94, 74, 32, 32));
        g.setPaint(accent);
        g.fill(new Ellipse2D.Double(50, 58, 42, 42));
        g.setPaint(theme == Theme.SLATE ? ink : color("#F2F6FA"));
        g.fill(new Ellipse2D.Double(98, 70, 30, 30));
        g.setPaint(theme == Theme.SLATE ? color("#353B42") : color("#F1F5F8"));
        g.fill(new RoundRectangle2D.Double(42, 102, 60, 34, 18, 18));
        g.fill(new RoundRectangle2D.Double(92, 108, 38, 24, 14, 14));
    }

    private static void drawTransferGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        drawDevice(g, 38, 60, 42, 78, theme == Theme.SLATE ? color("#31363D") : color("#EAF1F7"));
        drawDevice(g, 112, 60, 42, 78, theme == Theme.SLATE ? color("#31363D") : color("#EAF1F7"));

        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setPaint(accent);
        g.draw(new Line2D.Double(76, 92, 114, 92));
        g.draw(new Line2D.Double(116, 92, 104, 82));
        g.draw(new Line2D.Double(116, 92, 104, 102));
        g.setPaint(theme == Theme.SLATE ? color("#59636D") : color("#EFF3F7"));
        g.draw(new Line2D.Double(116, 112, 78, 112));
        g.draw(new Line2D.Double(76, 112, 88, 102));
        g.draw(new Line2D.Double(76, 112, 88, 122));
        g.setStroke(old);
    }

    private static void drawDevice(Graphics2D g, double x, double y, double w, double h, Color fill) {
        g.setPaint(fill);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 12, 12));
        g.setPaint(new Color(0, 0, 0, 40));
        g.fill(new RoundRectangle2D.Double(x + 6, y + 8, w - 12, h - 18, 8, 8));
        g.setPaint(new Color(255, 255, 255, 145));
        g.fill(new Ellipse2D.Double(x + w / 2 - 2, y + h - 8, 4, 4));
    }

    private static void drawShieldGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        Path2D shield = new Path2D.Double();
        shield.moveTo(96, 48);
        shield.lineTo(142, 68);
        shield.lineTo(134, 114);
        shield.curveTo(128, 142, 110, 154, 96, 160);
        shield.curveTo(82, 154, 64, 142, 58, 114);
        shield.lineTo(50, 68);
        shield.closePath();
        g.setPaint(theme == Theme.SLATE ? color("#343940") : color("#F4F7FA"));
        g.fill(shield);
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setPaint(accent);
        g.draw(new Line2D.Double(70, 102, 88, 120));
        g.draw(new Line2D.Double(88, 120, 122, 86));
        g.setStroke(old);
    }

    private static void drawFolderGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        g.setPaint(accent);
        g.fill(new RoundRectangle2D.Double(40, 74, 112, 66, 18, 18));
        g.setPaint(theme == Theme.SLATE ? color("#F7F2E9") : color("#2B3139"));
        g.fill(new RoundRectangle2D.Double(40, 60, 48, 24, 12, 12));
        g.setPaint(theme == Theme.SLATE ? color("#363C44") : color("#F3F7FA"));
        g.fill(new RoundRectangle2D.Double(48, 84, 96, 44, 14, 14));
        g.setPaint(accent);
        g.fill(new Rectangle2D.Double(60, 96, 56, 6));
        g.fill(new Rectangle2D.Double(60, 108, 40, 6));
    }

    private static void drawHelpGlyph(Graphics2D g, Color ink, Color accent, Theme theme) {
        Shape bubble = new Ellipse2D.Double(42, 42, 108, 108);
        g.setPaint(accent);
        g.fill(bubble);
        g.setPaint(theme == Theme.SLATE ? color("#F9FAFC") : color("#FDFEFF"));
        g.setFont(QUESTION_FONT);
        drawCenteredText(g, "?", new Rectangle2D.Double(42, 36, 108, 110), 2);
        g.setPaint(new Color(255, 255, 255, theme == Theme.SLATE ? 72 : 54));
        g.setStroke(new BasicStroke(4f));
        g.draw(new Ellipse2D.Double(46, 46, 100, 100));
    }

    private static void drawHubGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, boolean plus, Theme theme) {
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setPaint(accent);
        RoundRectangle2D bubble = new RoundRectangle2D.Double(42, 88, 108, 46, 20, 20);
        g.draw(bubble);
        Path2D tail = new Path2D.Double();
        tail.moveTo(70, 132);
        tail.lineTo(60, 150);
        tail.lineTo(84, 134);
        g.draw(tail);
        Path2D flap = new Path2D.Double();
        flap.moveTo(48, 74);
        flap.lineTo(96, 106);
        flap.lineTo(144, 74);
        g.setPaint(theme == Theme.SLATE ? ink : color("#F6FAFE"));
        g.fill(new RoundRectangle2D.Double(40, 52, 112, 64, 18, 18));
        g.setPaint(accent);
        g.draw(new Line2D.Double(48, 74, 96, 106));
        g.draw(new Line2D.Double(144, 74, 96, 106));
        g.draw(new Line2D.Double(40, 52, 40, 116));
        g.draw(new Line2D.Double(152, 52, 152, 116));
        g.draw(new Line2D.Double(40, 52, 152, 52));
        if (plus) {
            g.setPaint(accent);
            g.fill(new Ellipse2D.Double(118, 108, 28, 28));
            g.setPaint(theme == Theme.SLATE ? color("#FAFCFE") : color("#172028"));
            g.fill(new RoundRectangle2D.Double(130, 114, 4, 16, 2, 2));
            g.fill(new RoundRectangle2D.Double(124, 120, 16, 4, 2, 2));
        }
        g.setStroke(old);
    }

    private static void drawSparkGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        Path2D bolt = new Path2D.Double();
        bolt.moveTo(98, 42);
        bolt.lineTo(64, 102);
        bolt.lineTo(90, 102);
        bolt.lineTo(78, 150);
        bolt.lineTo(128, 82);
        bolt.lineTo(100, 82);
        bolt.closePath();
        g.setPaint(accent);
        g.fill(bolt);
        g.setPaint(theme == Theme.SLATE ? new Color(255, 255, 255, 78) : new Color(255, 255, 255, 46));
        g.fill(new RoundRectangle2D.Double(78, 52, 20, 34, 8, 8));
    }

    private static void drawPenGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        Path2D nib = new Path2D.Double();
        nib.moveTo(96, 48);
        nib.lineTo(134, 86);
        nib.lineTo(96, 146);
        nib.lineTo(58, 86);
        nib.closePath();
        g.setPaint(accent);
        g.fill(nib);
        g.setPaint(theme == Theme.SLATE ? color("#FAFCFE") : color("#232A32"));
        g.fill(new Ellipse2D.Double(84, 88, 24, 24));
        g.fill(new RoundRectangle2D.Double(92, 70, 8, 64, 4, 4));
    }

    private static void drawNotesGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        Shape page = new RoundRectangle2D.Double(50, 42, 92, 108, 16, 16);
        g.setPaint(theme == Theme.SLATE ? color("#FAFCFF") : color("#EAF2FA"));
        g.fill(page);
        g.setPaint(accent);
        g.fill(new Rectangle2D.Double(62, 62, 56, 7));
        g.fill(new Rectangle2D.Double(62, 82, 68, 7));
        g.fill(new Rectangle2D.Double(62, 102, 60, 7));
        g.fill(new Rectangle2D.Double(62, 122, 44, 7));
        g.setPaint(new Color(0, 0, 0, 24));
        g.draw(page);
    }

    private static void drawPhoneGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        AffineTransform tx = AffineTransform.getRotateInstance(Math.toRadians(18), 96, 96);

        Area receiver = new Area(tx.createTransformedShape(new RoundRectangle2D.Double(54, 50, 34, 18, 10, 10)));
        receiver.add(new Area(tx.createTransformedShape(new RoundRectangle2D.Double(108, 124, 34, 18, 10, 10))));

        Path2D bridge = new Path2D.Double();
        bridge.moveTo(76, 64);
        bridge.curveTo(68, 80, 72, 100, 90, 116);
        bridge.curveTo(102, 126, 114, 130, 124, 128);
        receiver.add(new Area(tx.createTransformedShape(new BasicStroke(21f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(bridge))));

        g.setPaint(accent);
        g.fill(receiver);

        g.setPaint(theme == Theme.SLATE ? new Color(255, 255, 255, 56) : new Color(255, 255, 255, 38));
        g.fill(tx.createTransformedShape(new RoundRectangle2D.Double(60, 54, 14, 5, 4, 4)));
        g.fill(tx.createTransformedShape(new RoundRectangle2D.Double(114, 128, 14, 5, 4, 4)));
    }

    private static void drawGaugeGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setPaint(theme == Theme.SLATE ? color("#343B43") : color("#F0F4F8"));
        g.draw(new Arc2D.Double(54, 52, 84, 84, 42, 276, Arc2D.OPEN));
        g.setPaint(accent);
        g.draw(new Arc2D.Double(54, 52, 84, 84, 132, 186, Arc2D.OPEN));
        g.setPaint(theme == Theme.SLATE ? color("#343B43") : color("#F0F4F8"));
        g.draw(new Line2D.Double(96, 38, 96, 76));
        g.setStroke(old);
    }

    private static void drawLockGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        g.setPaint(accent);
        g.fill(new RoundRectangle2D.Double(50, 88, 92, 56, 18, 18));
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setPaint(theme == Theme.SLATE ? color("#32383F") : color("#FAFCFE"));
        g.draw(new Arc2D.Double(64, 46, 64, 64, 30, 120, Arc2D.OPEN));
        g.setStroke(old);
        g.fill(new Ellipse2D.Double(88, 104, 16, 16));
        g.fill(new RoundRectangle2D.Double(94, 118, 4, 16, 2, 2));
    }

    private static void drawSearchGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        g.setPaint(theme == Theme.SLATE ? new Color(255, 255, 255, 180) : new Color(18, 24, 30, 40));
        g.fill(new Ellipse2D.Double(55, 55, 52, 52));
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setPaint(theme == Theme.SLATE ? color("#353B43") : color("#F2F6FA"));
        g.draw(new Ellipse2D.Double(50, 50, 62, 62));
        g.setPaint(accent);
        g.draw(new Line2D.Double(106, 108, 136, 138));
        g.fill(new Ellipse2D.Double(72, 72, 18, 18));
        g.setStroke(old);
    }

    private static void drawTasksGlyph(Graphics2D g, Color ink, Color accent, Color shadow, int strokeWidth, Theme theme) {
        Shape page = new RoundRectangle2D.Double(48, 42, 96, 108, 18, 18);
        g.setPaint(theme == Theme.SLATE ? color("#FBFCFE") : color("#EEF3F7"));
        g.fill(page);
        g.setPaint(new Color(0, 0, 0, 20));
        g.draw(page);
        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            double y = 74 + i * 24;
            g.setPaint(accent);
            g.draw(new Line2D.Double(62, y, 70, y + 8));
            g.draw(new Line2D.Double(70, y + 8, 84, y - 8));
            g.setPaint(theme == Theme.SLATE ? color("#5A6470") : color("#3F4750"));
            g.draw(new Line2D.Double(94, y, 126, y));
        }
        g.setStroke(old);
    }

    private static void drawCenteredText(Graphics2D g, String text, Rectangle2D bounds, int yAdjust) {
        FontMetrics metrics = g.getFontMetrics();
        int textWidth = metrics.stringWidth(text);
        int x = (int) Math.round(bounds.getX() + (bounds.getWidth() - textWidth) / 2d);
        int y = (int) Math.round(bounds.getY() + (bounds.getHeight() - metrics.getHeight()) / 2d + metrics.getAscent()) + yAdjust;
        g.drawString(text, x, y);
    }

    private static BufferedImage blank() {
        return new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    }

    private static void prepare(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setComposite(AlphaComposite.SrcOver);
    }

    private static void writePng(Path path, BufferedImage image) throws IOException {
        Files.createDirectories(path.getParent());
        ImageIO.write(image, "png", path.toFile());
    }

    private static Color color(String hex) {
        return Color.decode(hex);
    }
}
