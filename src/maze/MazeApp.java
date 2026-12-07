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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    // Dua frame jalan: kaki bergantian melangkah.
    static final String[] PLAYER_WALK_A = {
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
        ".KK....KK.",
    };
    static final String[] PLAYER_WALK_B = {
        "..KKKKKK..",
        "..KKKKKK..",
        ".KKKKKKKK.",
        "..CCCCCC..",
        "..CWCCWC..",
        "..SSSSSS..",
        ".KKPPPPKK.",
        ".KKPPPPKK.",
        ".KKPPPPKK.",
        "...KKKK...",
        "...KK.KK..",
    };
    // Pose memegang tiang (tangan kanan menyentuh tiang).
    static final String[] PLAYER_GRAB = {
        "..KKKKKK..",
        "..KKKKKK..",
        ".KKKKKKKK.",
        "..CCCCCC..",
        "..CWCCWC..",
        "..SSSSSS.S",
        ".KKPPPPKKS",
        ".KKPPPPKK.",
        ".KKPPPPKK.",
        "...KKKK...",
        "...KK.KK..",
    };
    // Pose senang: kedua tangan diangkat.
    static final String[] PLAYER_CHEER = {
        "S.KKKKKK.S",
        "S.KKKKKK.S",
        "SKKKKKKKKS",
        ".KCCCCCCK.",
        "..CWCCWC..",
        "..SSSSSS..",
        "..KPPPPK..",
        "..KPPPPK..",
        "..KPPPPK..",
        "..KK..KK..",
        ".KK....KK.",
    };
    // Emote nangis saat nabrak tembok (2 frame: air mata menetes).
    // K garis, Y muka kuning, C air mata, . transparan.
    static final String[] CRY_EMOTE_A = {
        "....KKKKK....",
        "..KKYYYYYKK..",
        ".KYYYYYYYYYK.",
        ".KYKYYYYYKYK.",
        "KYYYKYYYKYYYK",
        "KYKKKYYYKKKYK",
        "KYCYYYYYYYCYK",
        "KYCYYYYYYYCYK",
        "KYCYYKKKYYCYK",
        ".KCYKYYYKYCK.",
        ".KCYYYYYYYCK.",
        "..KKYYYYYKK..",
        "....KKKKK....",
        "..C.......C..",
        ".............",
    };
    static final String[] CRY_EMOTE_B = {
        "....KKKKK....",
        "..KKYYYYYKK..",
        ".KYYYYYYYYYK.",
        ".KYKYYYYYKYK.",
        "KYYYKYYYKYYYK",
        "KYKKKYYYKKKYK",
        "KYCYYYYYYYCYK",
        "KYCYYYYYYYCYK",
        "KYCYYKKKYYCYK",
        ".KCYKYYYKYCK.",
        ".KCYYYYYYYCK.",
        "..KKYYYYYKK..",
        "....KKKKK....",
        ".............",
        "..C.......C..",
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
            board.snap();
            Sound.play(Sound.Effect.RESTART);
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

        // Setelah sampai exit, tunggu animasi tiang bendera selesai baru pindah ke layar Stage Clear.
        clearDelay = new Timer(BoardView.WIN_TOTAL_MS + 350, e -> showScreen(CLEAR));
        clearDelay.setRepeats(false);

        // Enter / Spasi: mulai dari title screen, atau main lagi dari layar Stage Clear.
        Action confirm = new AbstractAction() {
            public void actionPerformed(ActionEvent event) {
                if (screen.equals(TITLE) || screen.equals(CLEAR)) startGame();
            }
        };
        bindKeys(confirm, "CONFIRM", "ENTER", "SPACE");

        // M: nyalakan / matikan suara.
        Action mute = new AbstractAction() {
            public void actionPerformed(ActionEvent event) {
                boolean on = Sound.toggle();
                if (screen.equals(PLAY)) draw(on ? "Sound on." : "Sound off.");
            }
        };
        bindKeys(mute, "MUTE", "M");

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
                if (game.won()) { draw("Exit reached. Restart to play again."); return; }
                Cell before = game.player();
                boolean moved = game.move(dr, dc);
                if (moved) {
                    hint = null;
                    board.animateMove(before, dc);
                } else {
                    board.animateBump(dr, dc);
                }
                if (game.won()) Sound.play(Sound.Effect.WIN);
                else Sound.play(moved ? Sound.Effect.MOVE : Sound.Effect.BUMP);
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
        board.snap();
        Sound.play(Sound.Effect.START);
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
            Sound.play(hint == null ? Sound.Effect.BUMP : Sound.Effect.HINT);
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
        sprite(g2, rows, x, y, s, false);
    }

    /** Gambar sprite; {@code flip} = cerminkan horizontal (menghadap kiri). */
    private static void sprite(Graphics2D g2, String[] rows, float x, float y, float s, boolean flip) {
        for (int r = 0; r < rows.length; r++) {
            int w = rows[r].length();
            for (int c = 0; c < w; c++) {
                Color color = switch (rows[r].charAt(flip ? w - 1 - c : c)) {
                    case 'K' -> INK;
                    case 'C' -> CYAN;
                    case 'S' -> new Color(0xF1C38E);
                    case 'P' -> PINK;
                    case 'W' -> Color.WHITE;
                    case 'B' -> new Color(0x54A4DE);
                    case 'N' -> new Color(0x241E70);
                    case 'Y' -> new Color(0xF5E128);
                    case 'G' -> new Color(0x96989E);
                    case 'D' -> new Color(0x46484F);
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
        private static final int SLIDE_MS = 170;   // lama jalan satu kotak
        private static final int BUMP_MS = 170;    // efek mental saat nabrak
        private static final int STEP_MS = 70;     // ganti frame kaki
        private static final int FLASH_MS = 450;   // kotak berkedip terang saat diinjak
        private static final int JUMP_MS = 240;    // lompat ke tiang bendera
        private static final int POLE_MS = 700;    // meluncur turun di tiang
        private static final int CHEER_MS = 450;   // loncat senang di bawah tiang
        private static final int POPUP_MS = 950;   // lama emote nangis muncul
        private static final int CELEBRATE_MS = 2600; // kembang api + tulisan SUCCESS
        private static final int RISE_MS = 320;       // roket naik sebelum meledak
        private static final int SPARK_MS = 850;      // lama percikan kembang api
        static final int WIN_TOTAL_MS = SLIDE_MS + JUMP_MS + POLE_MS + CELEBRATE_MS;

        // Jadwal kembang api: {jeda ms sejak perayaan mulai, posisi x (0-1), posisi y (0-1)}.
        private static final float[][] BURSTS = {
            {0, 0.22f, 0.30f}, {220, 0.72f, 0.24f}, {450, 0.48f, 0.18f}, {700, 0.12f, 0.50f},
            {900, 0.88f, 0.45f}, {1150, 0.58f, 0.34f}, {1400, 0.32f, 0.20f}, {1650, 0.80f, 0.28f},
        };
        private static final Color[] SPARK = {ORANGE, CYAN, PINK, new Color(0xF5E128), TEAL, Color.WHITE};

        private static final float SPRITE_S = 4.4f;
        private static final float SPRITE_W = 10 * SPRITE_S;
        private static final float SPRITE_H = 11 * SPRITE_S;
        private static final float FEET_GAP = 14;  // jarak telapak kaki ke bawah kotak
        private static final Color POLE = new Color(0xD6D4E0);

        private float fromX;
        private float fromY;
        private long slideStart = -1;
        private int bumpDr;
        private int bumpDc;
        private long bumpStart = -1;
        private long winStart = -1;
        private long popupStart = -1;
        private int facing = 1;
        // Kotak yang sudah diinjak beserta waktu kapan diinjak (untuk efek nyala).
        private final Map<Cell, Long> visited = new HashMap<>();
        private final boolean[] popped = new boolean[BURSTS.length];
        private final Timer ticker = new Timer(16, e -> {
            popFireworks();
            repaint();
            if (!busy()) ((Timer) e.getSource()).stop();
        });

        @Override public Dimension getPreferredSize() {
            Maze maze = game.maze();
            int w = maze.width() * (TILE_W + GAP) - GAP + 2 * BOARD_PAD;
            int h = maze.height() * (TILE_H + GAP) - GAP + 2 * BOARD_PAD;
            return new Dimension(w, h);
        }

        private float cellX(Cell p) { return BOARD_PAD + p.col() * (TILE_W + GAP); }
        private float cellY(Cell p) { return BOARD_PAD + p.row() * (TILE_H + GAP); }

        private long now() { return System.currentTimeMillis(); }
        private boolean sliding() { return slideStart >= 0 && now() - slideStart < SLIDE_MS; }
        private boolean bumping() { return bumpStart >= 0 && now() - bumpStart < BUMP_MS; }
        private boolean popup() { return popupStart >= 0 && now() - popupStart < POPUP_MS; }
        private boolean winning() { return winStart >= 0 && now() - winStart < JUMP_MS + POLE_MS + CELEBRATE_MS; }
        private long celebrateStart() { return winStart + JUMP_MS + POLE_MS; }

        /** Bunyikan "dor" tiap kali satu kembang api meledak. */
        private void popFireworks() {
            if (winStart < 0) return;
            for (int i = 0; i < BURSTS.length; i++) {
                if (!popped[i] && now() >= celebrateStart() + (long) BURSTS[i][0] + RISE_MS) {
                    popped[i] = true;
                    Sound.play(Sound.Effect.FIREWORK);
                }
            }
        }

        private boolean busy() {
            if (sliding() || bumping() || winning() || popup()) return true;
            for (long t : visited.values()) {
                if (now() - t < FLASH_MS) return true;
            }
            return false;
        }

        /** Pojok kiri atas kotak tempat player berada, termasuk animasi jalan & mental. */
        private float[] playerTile() {
            Cell p = game.player();
            float x = cellX(p);
            float y = cellY(p);
            if (sliding()) {
                float t = (now() - slideStart) / (float) SLIDE_MS;
                x = fromX + (x - fromX) * t;
                y = fromY + (y - fromY) * t;
            }
            if (bumping()) {
                float t = (now() - bumpStart) / (float) BUMP_MS;
                float push = (float) Math.sin(Math.PI * t) * 9;
                x += bumpDc * push;
                y += bumpDr * push;
            }
            return new float[] {x, y};
        }

        void animateMove(Cell from, int dc) {
            float[] start = sliding() ? playerTile() : new float[] {cellX(from), cellY(from)};
            fromX = start[0];
            fromY = start[1];
            if (dc != 0) facing = dc;
            slideStart = now();
            bumpStart = -1;
            visited.put(game.player(), now() + SLIDE_MS / 2);
            if (game.won()) {
                winStart = now() + SLIDE_MS;
                java.util.Arrays.fill(popped, false);
            }
            ticker.restart();
        }

        void animateBump(int dr, int dc) {
            bumpDr = dr;
            bumpDc = dc;
            if (dc != 0) facing = dc;
            bumpStart = now();
            popupStart = now();
            ticker.restart();
        }

        /** Kembali ke keadaan awal: jejak dihapus, player berdiri di start. */
        void snap() {
            slideStart = -1;
            bumpStart = -1;
            winStart = -1;
            popupStart = -1;
            java.util.Arrays.fill(popped, false);
            facing = 1;
            visited.clear();
            visited.put(game.maze().start(), 0L);
            ticker.stop();
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            box(g2, 0, 0, getWidth(), getHeight(), BOARD, FRAME, 2);
            Maze maze = game.maze();
            if (visited.isEmpty()) visited.put(maze.start(), 0L);
            for (int r = 0; r < maze.height(); r++) {
                for (int c = 0; c < maze.width(); c++) {
                    Cell p = new Cell(r, c);
                    drawTile(g2, p, cellX(p), cellY(p));
                }
            }
            drawFlagPole(g2);
            drawPlayer(g2);
            drawCelebration(g2);
            g2.dispose();
        }

        // ---------- tiang bendera ----------

        private float poleX() { return cellX(game.maze().exit()) + 58; }
        private float poleTop() { return Math.max(6, cellY(game.maze().exit()) - TILE_H * 0.75f); }
        private float poleBottom() { return cellY(game.maze().exit()) + TILE_H - 8; }

        /** 0 = bendera di atas tiang, 1 = bendera sudah turun ke bawah. */
        private float flagProgress() {
            if (!game.won()) return 0;
            if (winStart < 0) return 1;
            long t = now() - winStart - JUMP_MS;
            return Math.max(0, Math.min(1, t / (float) POLE_MS));
        }

        private void drawFlagPole(Graphics2D g2) {
            float px = poleX();
            float top = poleTop();
            float bottom = poleBottom();
            g2.setColor(INK);
            g2.fill(new Rectangle2D.Float(px - 1, top, 6, bottom - top));
            g2.setColor(POLE);
            g2.fill(new Rectangle2D.Float(px, top, 4, bottom - top));
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ORANGE);
            g2.fillOval(Math.round(px - 4), Math.round(top - 10), 12, 12);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            // Bendera finish kotak-kotak hitam-putih, berkibar saat animasi finish.
            float fs = 5f;
            int cols = 8;
            int rows = 6;
            float flagH = rows * fs;
            float fy = top + 6 + (bottom - 14 - flagH - (top + 6)) * flagProgress();
            float fx = px + 4;
            boolean waving = winning();
            double phase = now() / 90.0;
            for (int c = 0; c < cols; c++) {
                float wave = waving ? (float) Math.sin(phase - c * 0.6) * 2.5f * (c + 1) / cols : 0;
                float colX = fx + c * fs;
                g2.setColor(INK);
                g2.fill(new Rectangle2D.Float(colX, fy + wave - 1.5f, fs, flagH + 3));
                for (int r = 0; r < rows; r++) {
                    g2.setColor((r + c) % 2 == 0 ? Color.WHITE : INK);
                    g2.fill(new Rectangle2D.Float(colX, fy + wave + r * fs, fs, fs));
                }
            }
        }

        // ---------- player ----------

        private void drawPlayer(Graphics2D g2) {
            float[] tile = playerTile();
            float sx = tile[0] + (TILE_W - SPRITE_W) / 2f;
            float groundY = tile[1] + TILE_H - FEET_GAP - SPRITE_H;
            float sy = groundY;
            String[] art = PLAYER_SPRITE;
            boolean flip = facing < 0;
            boolean grounded = true;

            if (sliding()) {
                boolean stepA = ((now() - slideStart) / STEP_MS) % 2 == 0;
                art = stepA ? PLAYER_WALK_A : PLAYER_WALK_B;
                if (stepA) sy -= 3;
            } else if (game.won()) {
                // Animasi finish: lompat ke tiang -> meluncur turun -> loncat senang.
                float hugX = poleX() - SPRITE_W + 3;
                float hugTop = poleTop() + 4;
                float hugBottom = poleBottom() - SPRITE_H;
                long t = winStart < 0 ? Long.MAX_VALUE : now() - winStart;
                flip = false;
                if (t < JUMP_MS) {
                    float k = t / (float) JUMP_MS;
                    sx = sx + (hugX - sx) * k;
                    sy = groundY + (hugTop - groundY) * k - (float) Math.sin(Math.PI * k) * 26;
                    art = PLAYER_WALK_A;
                    grounded = false;
                } else if (t < JUMP_MS + POLE_MS) {
                    float k = (t - JUMP_MS) / (float) POLE_MS;
                    float eased = k * k * (3 - 2 * k);
                    sx = hugX;
                    sy = hugTop + (hugBottom - hugTop) * eased;
                    art = PLAYER_GRAB;
                    grounded = false;
                } else {
                    // Loncat-loncat senang selama kembang api, lalu berdiri.
                    long tt = t - JUMP_MS - POLE_MS;
                    boolean partying = tt < CELEBRATE_MS - CHEER_MS;
                    float k = partying ? (tt % CHEER_MS) / (float) CHEER_MS : 1;
                    sx = hugX - 6;
                    sy = hugBottom - (float) Math.sin(Math.PI * k) * 16;
                    art = partying ? PLAYER_CHEER : PLAYER_SPRITE;
                    grounded = !partying;
                }
            }

            if (grounded) {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 110));
                g2.fillOval(Math.round(sx + SPRITE_W / 2f - 17), Math.round(sy + SPRITE_H - 3), 34, 8);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            }
            sprite(g2, art, sx, sy, SPRITE_S, flip);
            if (popup()) drawBumpPopup(g2, sx + SPRITE_W / 2f, sy - 8);
        }

        /** Balon ala komik berisi emote nangis yang muncul di atas kepala saat nabrak tembok. */
        private void drawBumpPopup(Graphics2D g2, float cx, float bottom) {
            float t = (now() - popupStart) / (float) POPUP_MS;
            // Muncul membesar sedikit lalu normal, melayang naik, dan memudar di akhir.
            float pop = t < 0.12f ? 0.6f + 0.55f * (t / 0.12f) : t < 0.22f ? 1.15f - 0.15f * ((t - 0.12f) / 0.1f) : 1f;
            float rise = 14 * t;
            float fade = t > 0.75f ? 1 - (t - 0.75f) / 0.25f : 1;
            // Air mata gantian posisi supaya kelihatan menetes.
            String[] face = ((now() - popupStart) / 140) % 2 == 0 ? CRY_EMOTE_A : CRY_EMOTE_B;
            float s = Math.max(2, Math.round(3f * pop));
            float fw = face[0].length() * s;
            float fh = face.length * s;
            float bw = fw + 20 * pop;
            float bh = fh + 14 * pop;
            float bx = Math.max(6, Math.min(getWidth() - 6 - bw, cx - bw / 2f));
            float by = Math.max(6, bottom - bh - 8 - rise);

            Graphics2D g = (Graphics2D) g2.create();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, fade)));
            g.setColor(Color.BLACK);
            g.fill(new Rectangle2D.Float(bx + 4, by + 4, bw, bh));
            box(g, bx, by, bw, bh, Color.WHITE, INK, 2.5f);
            // Ekor balon mengarah ke kepala player.
            float tailX = Math.max(bx + 10, Math.min(bx + bw - 22, cx - 6));
            g.setColor(INK);
            g.fill(new Rectangle2D.Float(tailX - 1, by + bh - 1, 14, 4));
            g.fill(new Rectangle2D.Float(tailX + 2, by + bh + 3, 8, 4));
            g.fill(new Rectangle2D.Float(tailX + 4, by + bh + 7, 4, 4));
            g.setColor(Color.WHITE);
            g.fill(new Rectangle2D.Float(tailX + 1.5f, by + bh - 2.5f, 9, 4));
            g.fill(new Rectangle2D.Float(tailX + 4.5f, by + bh + 1.5f, 3, 4));
            sprite(g, face, Math.round(bx + (bw - fw) / 2f), Math.round(by + (bh - fh) / 2f), s);
            g.dispose();
        }

        // ---------- perayaan finish ----------

        // Variasi acak (tetap sama tiap main) untuk kecepatan & sudut tiap percikan.
        private static final int PARTICLES = 46;
        private static final float[][] SPARK_RANDOM = new float[BURSTS.length * PARTICLES][3];
        static {
            java.util.Random rnd = new java.util.Random(2026);
            for (float[] r : SPARK_RANDOM) {
                r[0] = 0.62f + rnd.nextFloat() * 0.5f;   // kecepatan
                r[1] = (rnd.nextFloat() - 0.5f) * 0.18f; // geser sudut
                r[2] = rnd.nextFloat();                  // fase kedip
            }
        }

        /** Titik bercahaya: inti terang + pendaran lembut. */
        private void glowDot(Graphics2D g, float x, float y, float core, float glow, Color c, float opacity) {
            if (opacity <= 0) return;
            float rad = Math.max(1, glow);
            java.awt.RadialGradientPaint paint = new java.awt.RadialGradientPaint(
                new java.awt.geom.Point2D.Float(x, y), rad, new float[] {0f, 1f},
                new Color[] {alpha(c, Math.round(150 * opacity)), alpha(c, 0)});
            g.setPaint(paint);
            g.fill(new java.awt.geom.Ellipse2D.Float(x - rad, y - rad, rad * 2, rad * 2));
            g.setColor(alpha(mix(c, Color.WHITE, 0.55f), Math.round(255 * opacity)));
            g.fill(new java.awt.geom.Ellipse2D.Float(x - core, y - core, core * 2, core * 2));
        }

        /** Roket naik dengan ekor api yang memudar. */
        private void drawRocket(Graphics2D g, float tx, float ty, int h, float k, Color c) {
            float startY = h - 8;
            float eased = 1 - (1 - k) * (1 - k);
            float y = startY + (ty - startY) * eased;
            float tail = 46 * (1 - k * 0.5f);
            g.setPaint(new GradientPaint(tx, y, alpha(mix(c, Color.WHITE, 0.6f), 230), tx, y + tail, alpha(c, 0)));
            g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new java.awt.geom.Line2D.Float(tx, y, tx + (float) Math.sin(k * 9) * 1.5f, y + tail));
            glowDot(g, tx, y, 2.4f, 10, c, 1);
        }

        /** Ledakan: percikan menyebar, jatuh pelan kena gravitasi, berekor, lalu berkedip dan hilang. */
        private void drawBurst(Graphics2D g, int burst, float tx, float ty, float k, Color a, Color b) {
            if (k < 0.18f) {
                float f = 1 - k / 0.18f;
                glowDot(g, tx, ty, 6 * f, 46 * f + 10, Color.WHITE, f);
            }
            float reach = 105 * (1 - (float) Math.pow(1 - k, 2.4));
            float drop = 46 * k * k;
            float fade = 1 - (float) Math.pow(k, 1.7);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int p = 0; p < PARTICLES; p++) {
                float[] r = SPARK_RANDOM[burst * PARTICLES + p];
                double ang = 2 * Math.PI * p / PARTICLES + r[1] + burst * 0.4;
                float dist = reach * r[0];
                float cos = (float) Math.cos(ang);
                float sin = (float) Math.sin(ang);
                float x = tx + cos * dist;
                float y = ty + sin * dist + drop * r[0];
                // Ekor: dari posisi sedikit sebelumnya ke posisi sekarang.
                float back = Math.min(dist, 26 * (1 - k) + 4);
                float bx = x - cos * back;
                float by = y - sin * back - drop * 0.15f;
                Color c = p % 3 == 0 ? b : a;
                float twinkle = k > 0.55f ? 0.55f + 0.45f * (float) Math.sin(k * 60 + r[2] * 6.28f) : 1;
                float o = Math.max(0, fade * twinkle);
                g.setPaint(new GradientPaint(bx, by, alpha(c, 0), x, y, alpha(c, Math.round(200 * o))));
                g.draw(new java.awt.geom.Line2D.Float(bx, by, x, y));
                glowDot(g, x, y, 1.7f, 6.5f, c, o);
            }
        }

        /** Layar gelap tipis, kembang api, dan tulisan SUCCESS sebelum pindah ke Stage Clear. */
        private void drawCelebration(Graphics2D g2) {
            if (winStart < 0 || now() < celebrateStart()) return;
            long t = now() - celebrateStart();
            int w = getWidth();
            int h = getHeight();

            float dim = Math.min(1, t / 300f) * 0.5f;
            g2.setColor(new Color(0, 0, 0, Math.round(255 * dim)));
            g2.fillRect(2, 2, w - 4, h - 4);

            // Kembang api halus (antialias + glow), bukan kotak piksel.
            Graphics2D fx = (Graphics2D) g2.create();
            fx.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            fx.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            for (int i = 0; i < BURSTS.length; i++) {
                long local = t - (long) BURSTS[i][0];
                if (local < 0) continue;
                float tx = BURSTS[i][1] * w;
                float ty = BURSTS[i][2] * h;
                Color a = SPARK[i % SPARK.length];
                Color b = SPARK[(i + 2) % SPARK.length];
                if (local < RISE_MS) {
                    drawRocket(fx, tx, ty, h, local / (float) RISE_MS, a);
                } else if (local - RISE_MS <= SPARK_MS) {
                    drawBurst(fx, i, tx, ty, (local - RISE_MS) / (float) SPARK_MS, a, b);
                }
            }
            fx.dispose();

            if (t > 150) {
                float k = Math.min(1, (t - 150) / 260f);
                float pop = k < 0.7f ? 0.4f + 0.8f * (k / 0.7f) : 1.2f - 0.2f * ((k - 0.7f) / 0.3f);
                float s = Math.round(9 * pop * 2) / 2f;
                String word = "Success!";
                float tw = PixelFont.width(word, s, s);
                float th = PixelFont.height(s);
                float x = (w - tw) / 2f;
                float y = h / 2f - th / 2f - 18;
                Color main = ((t / 180) % 2 == 0) ? ORANGE : new Color(0xF5E128);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        if (dx != 0 || dy != 0) PixelFont.drawBold(g2, word, x + dx * 4, y + dy * 4, s, INK, s);
                    }
                }
                PixelFont.drawBold(g2, word, x + 6, y + 7, s, mix(main, BOARD, 0.6f), s);
                PixelFont.drawBold(g2, word, x, y, s, main, s);
                if (k >= 1) {
                    String sub = "Exit reached in " + game.moves() + " moves";
                    float ss = 2;
                    float sw = PixelFont.width(sub, ss, 2);
                    box(g2, (w - sw) / 2f - 14, y + th + 22, sw + 28, PixelFont.height(ss) + 18, INK, CYAN, 2);
                    PixelFont.drawBold(g2, sub, (w - sw) / 2f, y + th + 31, ss, CYAN, 2);
                }
            }
        }

        // ---------- kotak ----------

        /** Seberapa terang kotak yang sudah diinjak (0 = belum pernah). */
        private float litLevel(Cell p) {
            Long t = visited.get(p);
            if (t == null) return 0;
            long age = now() - t;
            if (age < 0) return 0;
            float flash = age < FLASH_MS ? 0.45f * (1 - age / (float) FLASH_MS) : 0;
            return 0.32f + flash;
        }

        private void drawTile(Graphics2D g2, Cell p, float x, float y) {
            Maze maze = game.maze();
            boolean isExit = p.equals(maze.exit());
            boolean isStart = p.equals(maze.start());
            float lit = litLevel(p);

            if (!maze.open(p)) {
                drawWall(g2, x, y);
            } else if (isExit) {
                glow(g2, x, y, TILE_W, TILE_H, CYAN);
                box(g2, x, y, TILE_W, TILE_H, CYAN, mix(CYAN, Color.WHITE, 0.5f), 2);
                PixelFont.drawBold(g2, "End", x + TILE_W - 10 - PixelFont.width("End", 1.5f, 1.5f), y + TILE_H - 20, 1.5f, INK, 1.5f);
            } else if (p.equals(hint)) {
                box(g2, x, y, TILE_W, TILE_H, alpha(CYAN, 40), null, 0);
                dashedBox(g2, x, y, TILE_W, TILE_H, CYAN);
                centeredText(g2, "+", x + TILE_W / 2f, y + TILE_H / 2f - 18, 3, CYAN, 0);
                centeredText(g2, "Hint", x + TILE_W / 2f, y + TILE_H - 22, 1.5f, CYAN, 1.5f);
            } else {
                if (lit > 0.4f) glow(g2, x, y, TILE_W, TILE_H, ORANGE);
                Color fill = lit > 0 ? mix(TILE, ORANGE, lit) : TILE;
                Color edge = lit > 0 ? mix(TILE_LINE, ORANGE, Math.min(1, lit + 0.3f)) : TILE_LINE;
                box(g2, x, y, TILE_W, TILE_H, fill, edge, 2);
                if (isStart) {
                    dashedBox(g2, x + 4, y + 4, TILE_W - 8, TILE_H - 8, alpha(ORANGE, 220));
                    PixelFont.drawBold(g2, "Start", x + 12, y + 12, 1.5f, ORANGE, 1.5f);
                }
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
            PixelFont.draw(g2, "Controls: Arrow keys / WASD / Buttons \u00B7 M: Sound", 50, textY, ts, MUTED, 1.25f);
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
        });
    }
}
