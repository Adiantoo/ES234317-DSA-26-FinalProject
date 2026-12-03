/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #10
 * 1 - 5026251034 - Damayanti Erry Putri (damayantierry)
 * 2 - 5026251198 - Adianto Baskoro (Adiantoo)
 * 3 - 5026251214 - Aditya Chandra (kanggendong419-coder)
 */

package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Tampilan game bergaya retro/pixel. Semua bagian (header, tombol, papan, footer)
 * digambar sendiri lewat paintComponent supaya bebas dari gaya bawaan OS.
 * Logika game tetap di GameState; kelas ini cuma membaca state lalu menggambar.
 */
public final class MazeApp extends JPanel {
    static final Maze DEMO = new Maze("S..#...", ".#.#.#.", "...#.#.", ".#...#E", ".......");

    // ===== Palet warna =====
    static final Color BG = new Color(0x121118);
    static final Color CARD = new Color(0x17161D);
    static final Color HEADER = new Color(0x262531);
    static final Color FRAME = new Color(0xA3A1B3);
    static final Color PANEL = new Color(0x1B1A22);
    static final Color PANEL_LINE = new Color(0x373542);
    static final Color BOARD = new Color(0x0E0D13);
    static final Color TILE = new Color(0x1E1D26);
    static final Color TILE_LINE = new Color(0x363441);
    static final Color WALL = new Color(0x2F2D3B);
    static final Color WALL_LINE = new Color(0xB3B1C2);
    static final Color WALL_SEAM = new Color(0x22202B);
    static final Color TEXT = new Color(0xECEBF2);
    static final Color MUTED = new Color(0xA8A6B6);
    static final Color ORANGE = new Color(0xF2A444);
    static final Color CYAN = new Color(0x68E0F8);
    static final Color TEAL = new Color(0x5EC2DA);
    static final Color PINK = new Color(0xEF5B7E);
    static final Color INK = new Color(0x15131B);

    // ===== Ukuran =====
    static final int TILE_W = 120;
    static final int TILE_H = 88;
    static final int GAP = 8;
    static final int BOARD_PAD = 18;

    // ===== Sprite piksel (K hitam, C cyan, S kulit, P pink, W putih) =====
    static final String[] PLAYER_SPRITE = {
        "..KKKKKK..",
        "..KKKKKK..",
        ".KKKKKKKK.",
        "..CCCCCC..",
        "..CWCCWC..",
        "..SSSSSS..",
        ".KKPPPPKK.",
        ".KKPPPPKK.",
        ".KKPPPPKK.",
        "..KK..KK..",
        "..KK..KK..",
    };
    static final String[] FLAG_SPRITE = {
        "KKWKWKW",
        "KWKWKWK",
        "KKWKWKW",
        "KWKWKWK",
        "K......",
        "K......",
        "K......",
        "KK.....",
    };

    static final String[] TROPHY_SPRITE = {
        "..KKKKKKK..",
        "KKKKKKKKKKK",
        "K.KKWKKKK.K",
        "K.KKWKKKK.K",
        ".KKKKKKKKK.",
        "...KKKKK...",
        "....KKK....",
        ".....K.....",
        "....KKK....",
        "...KKKKK...",
        "..KKKKKKK..",
    };

    // ===== Layar =====
    private static final String TITLE = "title";
    private static final String PLAY = "play";
    private static final String CLEAR = "clear";

    private final GameState game;
    private final BoardView board = new BoardView();
    private final FooterView footer = new FooterView();
    private final CardLayout screens = new CardLayout();
    private final JPanel screenHolder = new JPanel(screens);
    private final Timer clearDelay;
    private final int bestMoves;
    private boolean bestKnown;
    private String screen = TITLE;
    private Cell hint;
    private String feedback = "";

    public MazeApp(GameState game) {
        super(new BorderLayout());
        this.game = game;
        this.bestMoves = shortestMoves();
        setBackground(BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = new CardPanel();
        card.add(new HeaderView(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(26, 30, 26, 30));

        JPanel controls = new BoxPanel(new BorderLayout(24, 0));
        controls.setBorder(new EmptyBorder(18, 20, 18, 20));
        JPanel arrows = row();
        direction(arrows, "Up", '\u2191', -1, 0, "UP", "W");
        direction(arrows, "Down", '\u2193', 1, 0, "DOWN", "S");
        direction(arrows, "Left", '\u2190', 0, -1, "LEFT", "A");
        direction(arrows, "Right", '\u2192', 0, 1, "RIGHT", "D");
        JPanel actions = row();
        actions.add(new PixelButton("Hint", PixelFont.BULB, TEAL, INK, e -> showHint()));
        actions.add(new PixelButton("Restart", PixelFont.RESTART, PINK, INK, e -> {
            game.reset();
            hint = null;
            draw("Restarted.");
        }));
        controls.add(arrows, BorderLayout.WEST);
        controls.add(actions, BorderLayout.EAST);

        JPanel boardHolder = new JPanel(new GridBagLayout());
        boardHolder.setOpaque(false);
        boardHolder.add(board);

        body.add(controls, BorderLayout.NORTH);
        body.add(boardHolder, BorderLayout.CENTER);
        body.add(footer, BorderLayout.SOUTH);

        screenHolder.setOpaque(false);
        screenHolder.add(new TitleScreen(), TITLE);
        screenHolder.add(body, PLAY);
        screenHolder.add(new ClearScreen(), CLEAR);
        card.add(screenHolder, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        // Setelah sampai exit, tunggu sebentar baru pindah ke layar Stage Clear.
        clearDelay = new Timer(700, e -> showScreen(CLEAR));
        clearDelay.setRepeats(false);

        // Enter / Spasi: mulai dari title screen, atau main lagi dari layar Stage Clear.
        Action confirm = new AbstractAction() {
            public void actionPerformed(ActionEvent event) {
                if (screen.equals(TITLE) || screen.equals(CLEAR)) startGame();
            }
        };
        bindKeys(confirm, "CONFIRM", "ENTER", "SPACE");

        showScreen(TITLE);
    }

    private static JPanel row() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setOpaque(false);
        return p;
    }

    private void bindKeys(Action action, String name, String... keys) {
        for (String key : keys) {
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        }
        getActionMap().put(name, action);
    }

/** Tombol arah, panah keyboard, dan WASD menjalankan Action yang sama. */
private void direction(JPanel bar, String label, char icon, int dr, int dc, String arrowKey, String letterKey) {
    Action action = new AbstractAction(label) {
        public void actionPerformed(ActionEvent event) {
            if (!screen.equals(PLAY)) return;

            if (game.won()) {
                draw("Exit reached. Restart to play again.");
                return;
            }

            boolean moved = game.move(dr, dc);

            if (moved) {
                hint = null;

                if (game.won()) {
                    SoundEffects.play("victory.wav");
                } else {
                    SoundEffects.play("move.wav");
                }
            } else {
                SoundEffects.play("wall.wav");
            }

            draw(game.won() ? "Exit reached!" : moved ? "Keep exploring." : "No move.");

            if (game.won()) clearDelay.restart();
        }
    };

    bar.add(new PixelButton(label, icon, null, TEXT, action));
    bindKeys(action, arrowKey, arrowKey, letterKey);
}


    /** Mulai (ulang) permainan dari entrance. */
    void startGame() {
        clearDelay.stop();
        game.reset();
        hint = null;
        draw("Guide P to E. Use the arrow keys or buttons.");
        showScreen(PLAY);
    }

    void showScreen(String name) {
        if (!name.equals(PLAY)) clearDelay.stop();
        screen = name;
        screens.show(screenHolder, name);
        repaint();
    }

    /**
     * Langkah minimum dari S ke E untuk menghitung rank. Memakai BFS dari Week 2;
     * selama BFS belum jadi, pakai jarak Manhattan sebagai perkiraan.
     */
    private int shortestMoves() {
        try {
            game.reset();
            List<Cell> route = game.route();
            if (!route.isEmpty()) {
                bestKnown = true;
                return route.size() - 1;
            }
        } catch (UnsupportedOperationException unfinished) {
            // BFS belum diimplementasikan.
        }
        Cell s = game.maze().start();
        Cell e = game.maze().exit();
        return Math.abs(s.row() - e.row()) + Math.abs(s.col() - e.col());
    }

    String rank() {
        int moves = game.moves();
        if (moves <= bestMoves) return "S";
        if (moves <= bestMoves * 1.25) return "A";
        if (moves <= bestMoves * 1.6) return "B";
        return "C";
    }

    private void showHint() {
        if (game.won()) { draw("Already at the exit."); return; }
        try {
            List<Cell> route = game.route();
            hint = route.size() > 1 ? route.get(1) : null;
            draw(hint == null ? "No route to the exit." : "Try the tile marked +.");
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    /** Simpan pesan lalu gambar ulang papan dan footer. */
    private void draw(String feedback) {
        this.feedback = feedback;
        board.repaint();
        footer.repaint();
    }

    // =====================================================================
    // Helper gambar
    // =====================================================================

    private static Graphics2D pixels(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    private static Color mix(Color a, Color b, float t) {
        return new Color(
            Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
            Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    /** Kotak dengan garis tepi setebal {@code line} yang digambar ke dalam. */
    private static void box(Graphics2D g2, float x, float y, float w, float h, Color fill, Color edge, float line) {
        if (fill != null) {
            g2.setColor(fill);
            g2.fill(new Rectangle2D.Float(x, y, w, h));
        }
        if (edge != null) {
            g2.setColor(edge);
            g2.fill(new Rectangle2D.Float(x, y, w, line));
            g2.fill(new Rectangle2D.Float(x, y + h - line, w, line));
            g2.fill(new Rectangle2D.Float(x, y, line, h));
            g2.fill(new Rectangle2D.Float(x + w - line, y, line, h));
        }
    }

    private static void sprite(Graphics2D g2, String[] rows, float x, float y, float s) {
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length(); c++) {
                Color color = switch (rows[r].charAt(c)) {
                    case 'K' -> INK;
                    case 'C' -> CYAN;
                    case 'S' -> new Color(0xF1C38E);
                    case 'P' -> PINK;
                    case 'W' -> Color.WHITE;
                    default -> null;
                };
                if (color != null) {
                    g2.setColor(color);
                    g2.fill(new Rectangle2D.Float(x + c * s, y + r * s, s, s));
                }
            }
        }
    }

    /** Pendaran (glow) tipis di sekeliling kotak. */
    private static void glow(Graphics2D g2, float x, float y, float w, float h, Color color) {
        for (int i = 1; i <= 4; i++) {
            float grow = i * 2.5f;
            box(g2, x - grow, y - grow, w + 2 * grow, h + 2 * grow, null, alpha(color, 70 / i), 2.5f);
        }
    }

    /** Sprite di tengah kotak dengan label kecil di bawahnya. */
    private static void iconContent(Graphics2D g2, float x, float y, float w, float h,
                                    String[] art, float s, String label, Color ink) {
        float labelScale = 1.5f;
        float labelTrack = 1.5f;
        float labelH = PixelFont.height(labelScale);
        float artW = art == null ? 0 : art[0].length() * s;
        float artH = art == null ? 0 : art.length * s;
        float gap = 8;
        float total = artH + gap + labelH;
        float top = y + (h - total) / 2f;
        if (art != null) sprite(g2, art, x + (w - artW) / 2f, top, s);
        centeredText(g2, label, x + w / 2f, top + artH + gap, labelScale, ink, labelTrack);
    }

    /** Latar kotak-kotak halus ala arcade. */
    private static void gridBackground(Graphics2D g2, int w, int h) {
        g2.setColor(BOARD);
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(255, 255, 255, 12));
        for (int x = 0; x < w; x += 26) g2.fillRect(x, 0, 1, h);
        for (int y = 0; y < h; y += 26) g2.fillRect(0, y, w, 1);
    }

    /** Badge kecil berisi teks, dengan atau tanpa isi warna. */
    private static float badge(Graphics2D g2, String text, float cx, float y, Color fill, Color edge, Color ink) {
        float s = 1.5f;
        float bw = PixelFont.width(text, s, 1.5f) + 30;
        float bh = PixelFont.height(s) + 20;
        box(g2, cx - bw / 2f, y, bw, bh, fill, edge, 2);
        centeredText(g2, text, cx, y + 10, s, ink, 1.5f);
        return bh;
    }

    /** Judul besar dengan bayangan piksel. */
    private static void bigTitle(Graphics2D g2, String text, float cx, float y, Color color) {
        float s = 6;
        float x = cx - PixelFont.width(text, s, 6) / 2f;
        PixelFont.drawBold(g2, text, x + 4, y + 4, s, mix(color, BOARD, 0.75f), 6);
        PixelFont.drawBold(g2, text, x, y, s, color, 6);
    }

    private static void centeredLines(Graphics2D g2, String[] lines, float cx, float y, Color color) {
        float s = 1.5f;
        for (int i = 0; i < lines.length; i++) {
            centeredText(g2, lines[i], cx, y + i * (PixelFont.height(s) + 9), s, color, 1.5f);
        }
    }

    private static float linesHeight(int count) {
        return count * PixelFont.height(1.5f) + (count - 1) * 9;
    }

    private static void centeredText(Graphics2D g2, String text, float cx, float y, float s, Color color, float tracking) {
        PixelFont.drawBold(g2, text, cx - PixelFont.width(text, s, tracking) / 2f, y, s, color, tracking);
    }

    // =====================================================================
    // Komponen
    // =====================================================================

    /** Bingkai luar kartu game. */
    private static final class CardPanel extends JPanel {
        CardPanel() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(new EmptyBorder(3, 3, 3, 3));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(FRAME);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            g2.setColor(CARD);
            g2.fill(new RoundRectangle2D.Float(3, 3, getWidth() - 6, getHeight() - 6, 8, 8));
            g2.dispose();
        }
    }

    /** Panel kotak gelap untuk baris tombol dan footer. */
    private static class BoxPanel extends JPanel {
        BoxPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            box(g2, 0, 0, getWidth(), getHeight(), PANEL, PANEL_LINE, 2);
            g2.dispose();
        }
    }

    /** Judul "Maze Escape" + badge kode mata kuliah. */
    private static final class HeaderView extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(600, 76); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(HEADER);
            g2.fillRect(0, 0, w, h);
            g2.setColor(FRAME);
            g2.fillRect(0, h - 3, w, 3);

            float mid = (h - 3) / 2f;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ORANGE);
            g2.fillOval(30, Math.round(mid - 7), 14, 14);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            PixelFont.drawBold(g2, "Maze Escape", 54, mid - PixelFont.height(3) / 2f, 3, TEXT, 3);

            String badge = "ES234317";
            float s = 2;
            float bw = PixelFont.width(badge, s, 2) + 28;
            float bh = PixelFont.height(s) + 24;
            float bx = w - 30 - bw;
            float by = mid - bh / 2f;
            box(g2, bx, by, bw, bh, INK, CYAN, 2);
            PixelFont.draw(g2, badge, bx + 14, by + 12, s, CYAN, 2);
            g2.dispose();
        }
    }

    /** Tombol retro: bayangan kotak, ikon piksel, dan efek hover/tekan. */
    private static final class PixelButton extends JButton {
        private static final int SHADOW = 4;
        private static final float SCALE = 2;
        private static final float TRACK = 2;
        private final String label;
        private final char icon;
        private final Color fill;
        private final Color ink;
        private Color outline = MUTED;
        private boolean hover;

        PixelButton(String label, char icon, Color fill, Color ink, Action action) {
            super(action);
            this.label = label;
            this.icon = icon;
            this.fill = fill;
            this.ink = ink;
            setup();
        }

        /** Warna garis tepi untuk tombol tanpa isi (outline). */
        PixelButton outline(Color color) {
            this.outline = color;
            return this;
        }

        PixelButton(String label, char icon, Color fill, Color ink, ActionListener listener) {
            this(label, icon, fill, ink, (Action) null);
            addActionListener(listener);
        }

        private void setup() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        private float contentWidth() {
            String iconText = String.valueOf(icon);
            return PixelFont.width(iconText, SCALE) + 12 + PixelFont.width(label, SCALE, TRACK);
        }

        @Override public Dimension getPreferredSize() {
            int w = Math.round(contentWidth()) + 2 * 18 + SHADOW;
            int h = Math.round(PixelFont.height(SCALE)) + 2 * 14 + SHADOW;
            return new Dimension(w, h);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            boolean down = getModel().isPressed() && getModel().isArmed();
            int off = down ? SHADOW - 1 : 0;
            int w = getWidth() - SHADOW;
            int h = getHeight() - SHADOW;

            g2.setColor(Color.BLACK);
            g2.fillRect(SHADOW, SHADOW, w, h);

            Color base;
            Color edge;
            if (fill != null) {
                base = hover ? mix(fill, Color.WHITE, 0.18f) : fill;
                edge = mix(fill, Color.WHITE, 0.35f);
            } else {
                base = hover ? new Color(0x2C2A37) : new Color(0x1E1D26);
                edge = hover ? mix(outline, Color.WHITE, 0.4f) : outline;
            }
            box(g2, off, off, w, h, base, edge, 2);

            float x = off + (w - contentWidth()) / 2f;
            float y = off + (h - PixelFont.height(SCALE)) / 2f;
            String iconText = String.valueOf(icon);
            PixelFont.drawBold(g2, iconText, x, y, SCALE, ink, 0);
            PixelFont.drawBold(g2, label, x + PixelFont.width(iconText, SCALE) + 12, y, SCALE, ink, TRACK);
            g2.dispose();
        }
    }

    /** Papan labirin. */
    private final class BoardView extends JComponent {
        @Override public Dimension getPreferredSize() {
            Maze maze = game.maze();
            int w = maze.width() * (TILE_W + GAP) - GAP + 2 * BOARD_PAD;
            int h = maze.height() * (TILE_H + GAP) - GAP + 2 * BOARD_PAD;
            return new Dimension(w, h);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            box(g2, 0, 0, getWidth(), getHeight(), BOARD, FRAME, 2);
            Maze maze = game.maze();
            for (int r = 0; r < maze.height(); r++) {
                for (int c = 0; c < maze.width(); c++) {
                    float x = BOARD_PAD + c * (TILE_W + GAP);
                    float y = BOARD_PAD + r * (TILE_H + GAP);
                    drawTile(g2, new Cell(r, c), x, y);
                }
            }
            g2.dispose();
        }

        private void drawTile(Graphics2D g2, Cell p, float x, float y) {
            Maze maze = game.maze();
            boolean isPlayer = p.equals(game.player());
            boolean isExit = p.equals(maze.exit());
            boolean isStart = p.equals(maze.start());

            if (!maze.open(p)) {
                drawWall(g2, x, y);
            } else if (isPlayer) {
                Color bg = isExit ? CYAN : ORANGE;
                glow(g2, x, y, TILE_W, TILE_H, bg);
                box(g2, x, y, TILE_W, TILE_H, bg, mix(bg, Color.WHITE, 0.45f), 2);
                String label = isExit ? "P \u00B7 End" : isStart ? "P \u00B7 Start" : "P";
                drawIconTile(g2, x, y, PLAYER_SPRITE, 3.6f, label, INK);
            } else if (isExit) {
                glow(g2, x, y, TILE_W, TILE_H, CYAN);
                box(g2, x, y, TILE_W, TILE_H, CYAN, mix(CYAN, Color.WHITE, 0.5f), 2);
                drawIconTile(g2, x, y, FLAG_SPRITE, 4f, "E \u00B7 End", INK);
            } else if (p.equals(hint)) {
                box(g2, x, y, TILE_W, TILE_H, alpha(CYAN, 40), null, 0);
                dashedBox(g2, x, y, TILE_W, TILE_H, CYAN);
                centeredText(g2, "+", x + TILE_W / 2f, y + TILE_H / 2f - 18, 3, CYAN, 0);
                centeredText(g2, "Hint", x + TILE_W / 2f, y + TILE_H - 22, 1.5f, CYAN, 1.5f);
            } else if (isStart) {
                box(g2, x, y, TILE_W, TILE_H, TILE, null, 0);
                dashedBox(g2, x, y, TILE_W, TILE_H, alpha(ORANGE, 200));
                centeredText(g2, "S \u00B7 Start", x + TILE_W / 2f, y + (TILE_H - PixelFont.height(1.5f)) / 2f,
                        1.5f, ORANGE, 1.5f);
            } else {
                box(g2, x, y, TILE_W, TILE_H, TILE, TILE_LINE, 2);
            }
        }

        private void drawWall(Graphics2D g2, float x, float y) {
            box(g2, x, y, TILE_W, TILE_H, WALL, WALL_LINE, 2);
            g2.setColor(WALL_SEAM);
            g2.fill(new Rectangle2D.Float(x + TILE_W / 2f - 1, y + 2, 2, TILE_H - 4));
            g2.fill(new Rectangle2D.Float(x + 2, y + TILE_H / 2f - 1, TILE_W - 4, 2));
            float s = 2.4f;
            float gw = PixelFont.width("#", s);
            float gh = PixelFont.height(s);
            box(g2, x + TILE_W / 2f - gw / 2f - 3, y + TILE_H / 2f - gh / 2f - 3, gw + 6, gh + 6, WALL, null, 0);
            PixelFont.draw(g2, "#", x + TILE_W / 2f - gw / 2f, y + TILE_H / 2f - gh / 2f, s, new Color(0xD6D4E0));
        }

        private void drawIconTile(Graphics2D g2, float x, float y, String[] art, float s, String label, Color ink) {
            iconContent(g2, x, y, TILE_W, TILE_H, art, s, label, ink);
        }

        private void dashedBox(Graphics2D g2, float x, float y, float w, float h, Color color) {
            g2.setColor(color);
            float dash = 8;
            float line = 2;
            for (float i = 0; i < w; i += dash * 2) {
                float len = Math.min(dash, w - i);
                g2.fill(new Rectangle2D.Float(x + i, y, len, line));
                g2.fill(new Rectangle2D.Float(x + i, y + h - line, len, line));
            }
            for (float i = 0; i < h; i += dash * 2) {
                float len = Math.min(dash, h - i);
                g2.fill(new Rectangle2D.Float(x, y + i, line, len));
                g2.fill(new Rectangle2D.Float(x + w - line, y + i, line, len));
            }
        }
    }

    /** Footer: jumlah langkah, pesan, dan keterangan simbol. */
    private final class FooterView extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(600, 58); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            int w = getWidth();
            int h = getHeight();
            box(g2, 0, 0, w, h, PANEL, PANEL_LINE, 2);

            float s = 1.5f;
            float track = 1.5f;
            float textH = PixelFont.height(s);

            String movesLabel = "Moves";
            String movesValue = String.valueOf(game.moves());
            float labelW = PixelFont.width(movesLabel, s, track);
            float valueW = PixelFont.width(movesValue, s, track);
            float bw = labelW + 8 + valueW + 24;
            float bh = textH + 18;
            float bx = 20;
            float by = (h - bh) / 2f;
            box(g2, bx, by, bw, bh, INK, MUTED, 1.5f);
            PixelFont.drawBold(g2, movesLabel, bx + 12, by + 9, s, CYAN, track);
            PixelFont.drawBold(g2, movesValue, bx + 12 + labelW + 8, by + 9, s, ORANGE, track);

            Color msgColor = game.won() ? CYAN : TEXT;
            float msgX = bx + bw + 20;
            PixelFont.draw(g2, feedback, msgX, (h - textH) / 2f, s, msgColor, track);

            String legend = "P: Player \u00B7 #: Wall \u00B7 E: End";
            float ls = 1.25f;
            float lw = PixelFont.width(legend, ls, 1);
            float msgEnd = msgX + PixelFont.width(feedback, s, track);
            if (w - 20 - lw > msgEnd + 24) {
                PixelFont.draw(g2, legend, w - 20 - lw, (h - PixelFont.height(ls)) / 2f, ls, MUTED, 1);
            }
            g2.dispose();
        }
    }

    // =====================================================================
    // Layar judul & layar Stage Clear
    // =====================================================================

    /** Layar awal: judul, preview simbol, dan tombol Press Start. */
    private final class TitleScreen extends JPanel {
        private static final float STRIP_W = 640;
        private static final float STRIP_H = 150;
        private static final float TILE = 112;
        private final PixelButton start;

        TitleScreen() {
            super(null);
            setOpaque(false);
            start = new PixelButton("Press Start", PixelFont.PLAY, ORANGE, INK, e -> startGame());
            add(start);
        }

        private float stackHeight() {
            return 30 + 22 + 42 + 22 + linesHeight(2) + 26 + STRIP_H + 28 + start.getPreferredSize().height;
        }

        private float top() { return Math.max(24, (getHeight() - 70 - stackHeight()) / 2f); }

        @Override public void doLayout() {
            Dimension d = start.getPreferredSize();
            float y = top() + 30 + 22 + 42 + 22 + linesHeight(2) + 26 + STRIP_H + 28;
            start.setBounds(Math.round((getWidth() - d.width) / 2f), Math.round(y), d.width, d.height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            int w = getWidth();
            int h = getHeight();
            gridBackground(g2, w, h);
            float cx = w / 2f;
            float y = top();

            Maze maze = game.maze();
            String stage = "Stage 01 \u00B7 " + maze.width() + "x" + maze.height() + " Neon Grid";
            y += badge(g2, stage, cx, y, INK, CYAN, CYAN) + 22;
            bigTitle(g2, "Maze Escape", cx, y, ORANGE);
            y += 42 + 22;
            centeredLines(g2, new String[] {
                "Guide the neon runner from start to the checkered end flag. Avoid",
                "the brick walls and escape in the fewest moves."
            }, cx, y, TEXT);
            y += linesHeight(2) + 26;

            float sx = cx - STRIP_W / 2f;
            box(g2, sx, y, STRIP_W, STRIP_H, INK, FRAME, 2);
            float ty = y + (STRIP_H - TILE) / 2f;
            float leftX = sx + 40;
            float midX = cx - TILE / 2f;
            float rightX = sx + STRIP_W - 40 - TILE;

            glow(g2, leftX, ty, TILE, TILE, ORANGE);
            box(g2, leftX, ty, TILE, TILE, ORANGE, mix(ORANGE, Color.WHITE, 0.45f), 2);
            iconContent(g2, leftX, ty, TILE, TILE, PLAYER_SPRITE, 3.6f, "P \u00B7 Start", INK);

            box(g2, midX, ty, TILE, TILE, WALL, WALL_LINE, 2);
            iconContent(g2, midX, ty, TILE, TILE, new String[] {
                ".W.W.", ".W.W.", "WWWWW", ".W.W.", "WWWWW", ".W.W.", ".W.W."
            }, 3, "Wall", MUTED);

            glow(g2, rightX, ty, TILE, TILE, CYAN);
            box(g2, rightX, ty, TILE, TILE, CYAN, mix(CYAN, Color.WHITE, 0.5f), 2);
            iconContent(g2, rightX, ty, TILE, TILE, FLAG_SPRITE, 4f, "E \u00B7 End", INK);

            float arrowY = ty + TILE / 2f - PixelFont.height(2) / 2f;
            centeredText(g2, "\u2192", (leftX + TILE + midX) / 2f, arrowY, 2, ORANGE, 0);
            centeredText(g2, "\u2192", (midX + TILE + rightX) / 2f, arrowY, 2, CYAN, 0);

            float fy = h - 26 - 44;
            box(g2, 30, fy, w - 60, 44, PANEL, PANEL_LINE, 2);
            float ts = 1.25f;
            float textY = fy + (44 - PixelFont.height(ts)) / 2f;
            PixelFont.draw(g2, "Controls: Arrow keys / WASD / Buttons", 50, textY, ts, MUTED, 1.25f);
            String coin = "Insert coin \u00B7 Ready player 1";
            PixelFont.draw(g2, coin, w - 50 - PixelFont.width(coin, ts, 1.25f), textY, ts, CYAN, 1.25f);
            g2.dispose();
        }
    }

    /** Layar setelah menang: rank, jumlah langkah, dan tombol main lagi. */
    private final class ClearScreen extends JPanel {
        private static final float TROPHY = 92;
        private static final float STAT_W = 250;
        private static final float STAT_H = 104;
        private static final float STAT_GAP = 20;
        private final PixelButton again;
        private final PixelButton title;

        ClearScreen() {
            super(null);
            setOpaque(false);
            again = new PixelButton("Play Again", PixelFont.RESTART, ORANGE, INK, e -> startGame());
            title = new PixelButton("Title Screen", PixelFont.HOME, null, CYAN, e -> showScreen(TITLE))
                    .outline(CYAN);
            add(again);
            add(title);
        }

        private float stackHeight() {
            return TROPHY + 26 + 30 + 18 + 42 + 22 + linesHeight(2) + 30 + STAT_H + 30
                    + again.getPreferredSize().height;
        }

        private float top() { return Math.max(24, (getHeight() - stackHeight()) / 2f); }

        @Override public void doLayout() {
            Dimension a = again.getPreferredSize();
            Dimension t = title.getPreferredSize();
            float y = top() + stackHeight() - a.height;
            float total = a.width + 18 + t.width;
            float x = (getWidth() - total) / 2f;
            again.setBounds(Math.round(x), Math.round(y), a.width, a.height);
            title.setBounds(Math.round(x + a.width + 18), Math.round(y), t.width, t.height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            int w = getWidth();
            int h = getHeight();
            gridBackground(g2, w, h);
            float cx = w / 2f;
            float y = top();

            float tx = cx - TROPHY / 2f;
            glow(g2, tx, y, TROPHY, TROPHY, CYAN);
            box(g2, tx, y, TROPHY, TROPHY, CYAN, mix(CYAN, Color.WHITE, 0.5f), 2);
            float ts = 4;
            sprite(g2, TROPHY_SPRITE, cx - TROPHY_SPRITE[0].length() * ts / 2f,
                    y + (TROPHY - TROPHY_SPRITE.length * ts) / 2f, ts);
            y += TROPHY + 26;

            y += badge(g2, "Mission Passed", cx, y, ORANGE, mix(ORANGE, Color.WHITE, 0.35f), INK) + 18;
            bigTitle(g2, "Stage Clear!", cx, y, CYAN);
            y += 42 + 22;

            String rank = rank();
            String second = rank.equals("S")
                    ? "Clean run through the Liberty City maze."
                    : bestKnown
                        ? "Shortest route is " + bestMoves + " moves. Can you go cleaner?"
                        : "Can you escape in fewer moves?";
            centeredLines(g2, new String[] {"Player P reached the checkered end flag.", second}, cx, y, TEXT);
            y += linesHeight(2) + 30;

            float sx = cx - (3 * STAT_W + 2 * STAT_GAP) / 2f;
            stat(g2, sx, y, "Total Moves", String.valueOf(game.moves()), ORANGE, MUTED);
            stat(g2, sx + STAT_W + STAT_GAP, y, "Arcade Rank", rank, CYAN, CYAN);
            stat(g2, sx + 2 * (STAT_W + STAT_GAP), y, "Status", "Escaped", PINK, MUTED);
            g2.dispose();
        }

        private void stat(Graphics2D g2, float x, float y, String label, String value, Color valueColor, Color edge) {
            box(g2, x, y, STAT_W, STAT_H, INK, edge, 2);
            centeredText(g2, label, x + STAT_W / 2f, y + 24, 1.25f, MUTED, 1.25f);
            centeredText(g2, value, x + STAT_W / 2f, y + 52, 3.5f, valueColor, 3.5f);
        }
    }

    
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        JFrame frame = new JFrame("Maze Escape | ES234317");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(BG);
        frame.add(new MazeApp(new GameState(DEMO, new BfsFinder())));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Play opening sound when application starts
        SoundEffects.play("start.wav");
    });
}

}