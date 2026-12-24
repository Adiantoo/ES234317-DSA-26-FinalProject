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

    // ===== Sprite musuh =====
    // Glitch (monster pengejar): kutu data bermata satu dengan antena dan kaki runcing.
    // V ungu, v ungu gelap, W putih, K hitam, P pink.
    static final String[] GLITCH_A = {
        "..K......K..",
        "...K....K...",
        "...vVVVVv...",
        "..VVVVVVVV..",
        ".VVWWWWWWVV.",
        ".VWWWKKWWWV.",
        ".VWWWKKWWWV.",
        ".VVWWWWWWVV.",
        "..VvPvvPvV..",
        "...VVVVVV...",
        ".K..K..K..K.",
        "K..K....K..K",
    };
    static final String[] GLITCH_B = {
        ".K........K.",
        "..K......K..",
        "...vVVVVv...",
        "..VVVVVVVV..",
        ".VVWWWWWWVV.",
        ".VWWWWKKWWV.",
        ".VWWWWKKWWV.",
        ".VVWWWWWWVV.",
        "..VvvPPvvV..",
        "...VVVVVV...",
        "..K.K..K.K..",
        ".K..K..K..K.",
    };
    // Tujuan finish tiap karakter (L = lampu yang menyala saat diaktifkan).
    static final String[] TOWER_SPRITE = {
        "......L......",
        "......G......",
        ".....GGG.....",
        ".....G.G.....",
        ".....GGG.....",
        "....G.G.G....",
        "....GG.GG....",
        "....G.G.G....",
        "...G..G..G...",
        "...GG.G.GG...",
        "...G.G.G.G...",
        "..G...G...G..",
        "..GG..G..GG..",
        "..G.G.G.G.G..",
        ".G...GGG...G.",
        ".GG..G.G..GG.",
        ".G.G.G.G.G.G.",
        "G...G...G...G",
        "GGGGGGGGGGGGG",
        "DDDDDDDDDDDDD",
    };
    static final String[] LIGHTHOUSE_SPRITE = {
        "....DDD....",
        "...DDDDD...",
        "...DLLLD...",
        "...DLLLD...",
        "..DDDDDDD..",
        "...WWWWW...",
        "...XXXXX...",
        "...XXXXX...",
        "...WWWWW...",
        "..WWWWWWW..",
        "..XXXXXXX..",
        "..XXXXXXX..",
        "..WWWWWWW..",
        ".WWWWWWWWW.",
        ".XXXXXXXXX.",
        ".XXXXXXXXX.",
        ".WWWDDDWWW.",
        "WWWWDDDWWWW",
        "GGGGGGGGGGG",
        "DDDDDDDDDDD",
    };
    static final String[] CORE_SPRITE = {
        "...GGGGGG...",
        "..GDDDDDDG..",
        ".GDDLLLLDDG.",
        ".GDLLDDLLDG.",
        ".GDLDDDDLDG.",
        ".GDLLDDLLDG.",
        ".GDDLLLLDDG.",
        ".GDDDDDDDDG.",
        ".GDLDLDLDLG.",
        ".GDDDDDDDDG.",
        ".GDLDLDLDLG.",
        ".GDDDDDDDDG.",
        ".GDLLLLLLDG.",
        ".GDDDDDDDDG.",
        "GGGGGGGGGGGG",
        "DDDDDDDDDDDD",
    };
    // Robot penjaga di tembok: G abu, D abu gelap, R mata (warna berubah saat mengisi tembakan).
    static final String[] ROBOT = {
        "....GG....",
        "..GGGGGG..",
        ".GDDDDDDG.",
        ".GDRRRRDG.",
        ".GDDDDDDG.",
        "GGGGGGGGGG",
        "G.GG..GG.G",
    };

    // ===== Layar =====
    private static final String TITLE = "title";
    private static final String HEROES = "heroes";
    private static final String CHAPTERS = "chapters";
    private static final String STORY = "story";
    private static final String PLAY = "play";
    private static final String CLEAR = "clear";
    private static final String OVER = "over";

    private final PathFinder finder = new BfsFinder();
    private final List<Chapter> chapters;
    private final Progress progress;
    private GameState game;
    private Adventure run;
    private int heroIndex;
    private int chapterIndex;
    private boolean unlockedNew;
    private final BoardView board = new BoardView();
    private final FooterView footer = new FooterView();
    private final JPanel boardHolder = new JPanel(new GridBagLayout());
    private final JPanel playBody = new JPanel(new BorderLayout(0, 18));
    private final CardLayout screens = new CardLayout();
    private final JPanel screenHolder = new JPanel(screens);
    private final HeroScreen heroScreen = new HeroScreen();
    private final ChapterScreen chapterScreen = new ChapterScreen();
    private final StoryScreen storyScreen = new StoryScreen();
    private final ClearScreen clearScreen = new ClearScreen();
    private final Timer clearDelay;
    private final Timer overDelay;
    private final Timer loop;
    private String screen = TITLE;
    private String feedback = "";

    public MazeApp(GameState game) {
        super(new BorderLayout());
        this.chapters = Chapter.campaign(game.maze());
        this.progress = new Progress(chapters);
        this.run = new Adventure(chapters.get(0), Hero.ALL.get(0), finder, now());
        this.game = run.game;
        setBackground(BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = new CardPanel();
        card.add(new HeaderView(), BorderLayout.NORTH);

        JPanel body = playBody;
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(26, 30, 26, 30));

        JPanel controls = new BoxPanel(new BorderLayout(24, 0));
        controls.setBorder(new EmptyBorder(18, 20, 18, 20));
        JPanel arrows = row();
        direction(arrows, '\u2191', -1, 0, "UP", "W");
        direction(arrows, '\u2193', 1, 0, "DOWN", "S");
        direction(arrows, '\u2190', 0, -1, "LEFT", "A");
        direction(arrows, '\u2192', 0, 1, "RIGHT", "D");
        JPanel actions = row();
        PixelButton sword = new PixelButton("Sword", PixelFont.SWORD, null, TEXT, e -> swing()).outline(ORANGE).key("J");
        sword.ready = () -> run.swordReady(now());
        PixelButton shield = new PixelButton("Shield", PixelFont.SHIELD, null, TEXT, e -> shield()).outline(CYAN).key("K");
        shield.ready = () -> run.shieldReady(now());
        PixelButton hintButton = new PixelButton("Hint", PixelFont.BULB, TEAL, INK, e -> showHint()).key("H");
        hintButton.ready = () -> run.hintsLeft() > 0 ? 1 : 0;
        actions.add(sword);
        actions.add(shield);
        actions.add(hintButton);
        actions.add(new PixelButton("", PixelFont.RESTART, PINK, INK, e -> restartChapter()).key("R"));
        controls.add(arrows, BorderLayout.WEST);
        controls.add(actions, BorderLayout.EAST);

        boardHolder.setOpaque(false);
        boardHolder.add(board);

        body.add(controls, BorderLayout.NORTH);
        body.add(boardHolder, BorderLayout.CENTER);
        body.add(footer, BorderLayout.SOUTH);

        screenHolder.setOpaque(false);
        screenHolder.add(new TitleScreen(), TITLE);
        screenHolder.add(heroScreen, HEROES);
        screenHolder.add(chapterScreen, CHAPTERS);
        screenHolder.add(storyScreen, STORY);
        screenHolder.add(body, PLAY);
        screenHolder.add(clearScreen, CLEAR);
        screenHolder.add(new GameOverScreen(), OVER);
        card.add(screenHolder, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        // Setelah sampai exit, tunggu animasi tiang bendera + kembang api selesai baru pindah ke Stage Clear.
        clearDelay = new Timer(BoardView.WIN_TOTAL_MS + 350, e -> chapterCleared());
        clearDelay.setRepeats(false);
        overDelay = new Timer(1100, e -> showScreen(OVER));
        overDelay.setRepeats(false);
        // Game loop: robot menembak, laser meluncur, monster mengejar, timer berjalan.
        loop = new Timer(16, e -> tick());
        // Animasi ringan untuk layar menu (sprite berkedip, tulisan "Press Enter").
        Timer idle = new Timer(150, e -> {
            if (screen.equals(HEROES) || screen.equals(STORY) || screen.equals(OVER)) screenHolder.repaint();
        });
        idle.start();

        bindKeys(action(this::confirm), "CONFIRM", "ENTER", "SPACE");
        bindKeys(action(this::back), "BACK", "ESCAPE");
        bindKeys(action(this::swing), "SWORD", "J");
        bindKeys(action(this::shield), "SHIELD", "K");
        bindKeys(action(this::showHint), "HINT", "H");
        bindKeys(action(() -> { if (screen.equals(PLAY)) restartChapter(); }), "RESTART", "R");
        bindKeys(action(() -> {
            boolean on = Sound.toggle();
            if (screen.equals(PLAY)) draw(on ? "Sound on." : "Sound off.");
        }), "MUTE", "M");

        showScreen(TITLE);
    }

    private static long now() { return System.currentTimeMillis(); }

    private Hero hero() { return Hero.ALL.get(heroIndex); }
    private Chapter chapter() { return chapters.get(chapterIndex); }

    private static JPanel row() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setOpaque(false);
        return p;
    }

    private static Action action(Runnable r) {
        return new AbstractAction() {
            public void actionPerformed(ActionEvent event) { r.run(); }
        };
    }

    private void bindKeys(Action action, String name, String... keys) {
        for (String key : keys) {
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        }
        getActionMap().put(name, action);
    }

    /**
     * Tombol arah, panah keyboard, dan WASD menjalankan Action yang sama.
     * Di layar pilih karakter/chapter, kiri-kanan dipakai untuk memilih.
     */
    private void direction(JPanel bar, char icon, int dr, int dc, String arrowKey, String letterKey) {
        Action action = action(() -> {
            if (screen.equals(HEROES) || screen.equals(CHAPTERS)) {
                if (dc != 0) select(dc);
                return;
            }
            if (screen.equals(PLAY)) step(dr, dc);
        });
        bar.add(new PixelButton("", icon, null, TEXT, action));
        bindKeys(action, arrowKey, arrowKey, letterKey);
    }

    private void step(int dr, int dc) {
        if (run.over()) {
            if (game.won()) draw("Exit reached!");
            return;
        }
        board.dismissControls();
        Cell before = game.player();
        boolean moved = run.move(dr, dc, now());
        if (moved) board.animateMove(before, dc);
        else board.animateBump(dr, dc);
        if (game.won()) {
            Sound.play(Sound.Effect.WIN);
            Music.stop();
            draw("The " + hero().goalName + " is back online!");
            clearDelay.restart();
        } else {
            Sound.play(moved ? Sound.Effect.MOVE : Sound.Effect.BUMP);
            draw(moved ? "Keep exploring." : "No move.");
        }
    }

    private void select(int delta) {
        if (screen.equals(HEROES)) {
            heroIndex = Math.floorMod(heroIndex + delta, Hero.ALL.size());
            heroScreen.repaint();
        } else {
            chapterIndex = Math.floorMod(chapterIndex + delta, chapters.size());
            chapterScreen.repaint();
        }
        Sound.play(Sound.Effect.SELECT);
    }

    /** Enter / Spasi: lanjut ke langkah berikutnya sesuai layar yang sedang tampil. */
    private void confirm() {
        switch (screen) {
            case TITLE -> showScreen(HEROES);
            case HEROES -> chooseHero(heroIndex);
            case CHAPTERS -> openChapter(chapterIndex);
            case STORY -> { if (!storyScreen.skip()) beginChapter(); }
            case CLEAR -> nextOrChapters();
            case OVER -> beginChapter();
            default -> { }
        }
    }

    /** Esc: kembali satu layar. */
    private void back() {
        switch (screen) {
            case HEROES -> showScreen(TITLE);
            case CHAPTERS -> showScreen(HEROES);
            case STORY, PLAY, CLEAR, OVER -> showScreen(CHAPTERS);
            default -> { }
        }
    }

    void chooseHero(int index) {
        heroIndex = index;
        Sound.play(Sound.Effect.SELECT);
        showScreen(CHAPTERS);
    }

    /** Buka cerita chapter, kalau bintangnya sudah cukup. */
    void openChapter(int index) {
        chapterIndex = index;
        if (!progress.unlocked(index)) {
            Sound.play(Sound.Effect.BUMP);
            chapterScreen.repaint();
            return;
        }
        Sound.play(Sound.Effect.SELECT);
        storyScreen.begin();
        showScreen(STORY);
    }

    /** Mulai main chapter yang dipilih dengan karakter yang dipilih. */
    void beginChapter() {
        clearDelay.stop();
        overDelay.stop();
        run = new Adventure(chapter(), hero(), finder, now());
        game = run.game;
        board.snap();
        boardHolder.revalidate();
        Sound.play(Sound.Effect.START);
        draw("Guide " + hero().name + " to the " + hero().goalName + ". J: sword, K: shield.");
        showScreen(PLAY);
    }

    /** Dipertahankan untuk kompatibilitas: mulai dari chapter 1. */
    void startGame() {
        chapterIndex = 0;
        beginChapter();
    }

    private void restartChapter() {
        clearDelay.stop();
        overDelay.stop();
        run.restart(now());
        board.snap();
        Sound.play(Sound.Effect.RESTART);
        Music.play(chapter().theme);
        draw("Restarted.");
    }

    private void nextOrChapters() {
        int next = chapterIndex + 1;
        if (next < chapters.size() && progress.unlocked(next)) openChapter(next);
        else showScreen(CHAPTERS);
    }

    private void chapterCleared() {
        unlockedNew = progress.record(chapterIndex, run.stars());
        clearScreen.begin();
        showScreen(CLEAR);
    }

    void showScreen(String name) {
        if (!name.equals(PLAY)) {
            clearDelay.stop();
            loop.stop();
            if (!name.equals(OVER)) overDelay.stop();
        }
        screen = name;
        screens.show(screenHolder, name);
        switch (name) {
            case TITLE, HEROES, CHAPTERS, CLEAR -> Music.play(Music.Theme.TITLE);
            case STORY -> Music.play(chapter().theme);
            case PLAY -> {
                Music.play(run.storm() ? Music.Theme.STORM : chapter().theme);
                loop.start();
            }
            case OVER -> Music.stop();
            default -> { }
        }
        repaint();
    }

    /** Satu langkah game loop (60x per detik). */
    private void tick() {
        if (!screen.equals(PLAY)) return;
        long t = now();
        for (Adventure.Event e : run.update(t)) {
            switch (e) {
                case LASER -> Sound.play(Sound.Effect.LASER);
                case BLOCKED -> {
                    Sound.play(Sound.Effect.BLOCK);
                    board.spark(t);
                    draw("Blocked by your shield!");
                }
                case MONSTER_DOWN -> {
                    Sound.play(Sound.Effect.MONSTER_DOWN);
                    draw("The Glitch bounced off your shield!");
                }
                case HURT -> {
                    Sound.play(Sound.Effect.HURT);
                    board.hurt(t);
                    draw("Ouch! " + run.hp() + (run.hp() == 1 ? " heart" : " hearts") + " left.");
                }
                case STORM -> {
                    Sound.play(Sound.Effect.STORM);
                    Music.play(Music.Theme.STORM);
                    draw("Storm! Reach E for 1 star.");
                }
                case DEAD -> {
                    Sound.play(Sound.Effect.GAME_OVER);
                    Music.stop();
                    board.hurt(t);
                    draw("Out of hearts!");
                    overDelay.restart();
                }
            }
        }
        playBody.repaint();
    }

    private void swing() {
        if (!screen.equals(PLAY)) return;
        board.dismissControls();
        int hits = run.swing(now());
        if (hits < 0) return;
        board.repaint();
        if (hits > 0) {
            Sound.play(Sound.Effect.MONSTER_DOWN);
            draw("Glitch knocked back!");
        } else {
            Sound.play(Sound.Effect.SWORD);
        }
    }

    private void shield() {
        if (!screen.equals(PLAY)) return;
        board.dismissControls();
        if (run.raiseShield(now())) {
            Sound.play(Sound.Effect.SHIELD);
            draw("Shield up!");
        } else if (!run.over()) {
            draw("Shield recharging...");
        }
    }

    /** Hint: rute BFS lengkap dari posisi sekarang ke exit, jatahnya terbatas per chapter. */
    private void showHint() {
        if (!screen.equals(PLAY)) return;
        if (game.won()) { draw("Already at the exit."); return; }
        board.dismissControls();
        try {
            List<Cell> route = run.requestHint();
            if (route == null) {
                Sound.play(Sound.Effect.BUMP);
                draw("No hints left in this chapter.");
            } else if (route.size() < 2) {
                Sound.play(Sound.Effect.BUMP);
                draw("No route to the exit.");
            } else {
                Sound.play(Sound.Effect.HINT);
                draw("Follow the path from the tile marked +.");
            }
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    /** Langkah minimum dari S ke E di chapter ini (BFS), untuk ringkasan kemenangan. */
    private int shortestMoves(Chapter c) {
        List<Cell> route = finder.path(c.maze, c.maze.start(), c.maze.exit());
        return route.isEmpty() ? -1 : route.size() - 1;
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
        sprite(g2, rows, x, y, s, flip, null);
    }

    /** Sprite dengan palet pengganti (dipakai untuk warna tiap karakter dan mata robot). */
    private static void sprite(Graphics2D g2, String[] rows, float x, float y, float s, boolean flip,
                               Map<Character, Color> palette) {
        for (int r = 0; r < rows.length; r++) {
            int w = rows[r].length();
            for (int c = 0; c < w; c++) {
                char ch = rows[r].charAt(flip ? w - 1 - c : c);
                Color custom = palette == null ? null : palette.get(ch);
                Color color = custom != null ? custom : switch (ch) {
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
                    case 'V' -> new Color(0x9B6BFF);
                    case 'v' -> new Color(0x5B3BB0);
                    case 'R' -> new Color(0x7A1F35);
                    case 'L' -> new Color(0x3A3844);
                    case 'X' -> new Color(0xE24B4A);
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

    /** Tombol keyboard kecil (keycap) berisi huruf pintasan. */
    private static float keycapWidth(String k, float s) { return PixelFont.width(k, s, s) + 12; }
    private static float keycapHeight(float s) { return PixelFont.height(s) + 9; }

    private static float keycap(Graphics2D g2, String k, float x, float y, float s, Color edge) {
        float w = keycapWidth(k, s);
        float h = keycapHeight(s);
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fill(new Rectangle2D.Float(x + 2, y + 2, w, h));
        box(g2, x, y, w, h, INK, edge, 1.5f);
        PixelFont.drawBold(g2, k, x + 6, y + 4.5f, s, TEXT, s);
        return w;
    }

    /** Pecah teks jadi beberapa baris supaya muat di lebar {@code maxW}. */
    private static List<String> wrap(String text, float s, float tracking, float maxW) {
        List<String> lines = new java.util.ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (PixelFont.width(test, s, tracking) > maxW && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    /** Baris bintang: {@code earned} bintang terang dari {@code total}. */
    private static void starRow(Graphics2D g2, float cx, float y, float s, int earned, int total) {
        String star = String.valueOf(PixelFont.STAR);
        float sw = PixelFont.width(star, s);
        float gap = s * 3;
        float x = cx - (total * sw + (total - 1) * gap) / 2f;
        for (int i = 0; i < total; i++) {
            Color c = i < earned ? new Color(0xF5E128) : new Color(0x3A3844);
            PixelFont.drawBold(g2, star, x + i * (sw + gap), y, s, c, 0);
        }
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
        /** 0..1: kesiapan tombol (cooldown). null = selalu siap. */
        java.util.function.DoubleSupplier ready;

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

        /** Tampilkan tombol keyboard pintasan (misal "J") di dalam tombol. */
        private String key;
        PixelButton key(String k) {
            this.key = k;
            return this;
        }

        private float keyWidth() { return key == null ? 0 : keycapWidth(key, 1.5f) + 10; }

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
            if (label.isEmpty()) return PixelFont.width(iconText, SCALE) + keyWidth();
            return PixelFont.width(iconText, SCALE) + 12 + PixelFont.width(label, SCALE, TRACK) + keyWidth();
        }

        @Override public Dimension getPreferredSize() {
            int w = Math.round(contentWidth()) + 2 * (key == null ? 18 : 13) + SHADOW;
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
            if (key != null) {
                float kx = x + contentWidth() - keycapWidth(key, 1.5f);
                keycap(g2, key, kx, off + (h - keycapHeight(1.5f)) / 2f, 1.5f, fill == null ? MUTED : mix(fill, INK, 0.55f));
            }
            // Lapisan gelap = tombol sedang cooldown; makin terisi makin siap.
            double r = ready == null ? 1 : Math.max(0, Math.min(1, ready.getAsDouble()));
            if (r < 1) {
                g2.setColor(new Color(0, 0, 0, 150));
                g2.fill(new Rectangle2D.Float(off + 2, off + 2, w - 4, (float) ((h - 4) * (1 - r))));
            }
            g2.dispose();
        }
    }

    /** Papan labirin. */
    private final class BoardView extends JComponent {
        private static final int SLIDE_MS = 170;   // lama jalan satu kotak
        private static final int BUMP_MS = 170;    // efek mental saat nabrak
        private static final int STEP_MS = 70;     // ganti frame kaki
        private static final int FLASH_MS = 450;   // kotak berkedip terang saat diinjak
        private static final int JUMP_MS = 240;    // jalan ke samping tujuan finish
        private static final int POLE_MS = 900;    // menyalakan tujuan (menara / mercusuar / inti)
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

        // Papan maksimal segini; peta chapter yang lebih besar otomatis diperkecil.
        private static final int MAX_W = 924;
        private static final int MAX_H = 508;
        private long hurtStart = -1;
        private long sparkStart = -1;
        // Kartu petunjuk tombol di awal chapter.
        private static final int CONTROLS_MS = 6000;
        private long controlsAt = -1;
        private long controlsGoneAt = Long.MAX_VALUE;

        /** Tutup kartu petunjuk tombol (dipanggil saat pemain mulai beraksi). */
        void dismissControls() {
            if (controlsAt >= 0 && controlsGoneAt == Long.MAX_VALUE) controlsGoneAt = now();
        }

        private int designW() { return game.maze().width() * (TILE_W + GAP) - GAP + 2 * BOARD_PAD; }
        private int designH() { return game.maze().height() * (TILE_H + GAP) - GAP + 2 * BOARD_PAD; }
        private float scale() { return Math.min(1f, Math.min(MAX_W / (float) designW(), MAX_H / (float) designH())); }

        @Override public Dimension getPreferredSize() {
            float k = scale();
            return new Dimension(Math.round(designW() * k), Math.round(designH() * k));
        }

        /** Kena serangan: papan bergetar, emote nangis muncul. */
        void hurt(long t) {
            hurtStart = t;
            popupStart = t;
            ticker.restart();
        }

        /** Laser ketahan tameng: percikan cyan. */
        void spark(long t) {
            sparkStart = t;
            ticker.restart();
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
            controlsAt = now();
            controlsGoneAt = Long.MAX_VALUE;
            ticker.stop();
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            g2.scale(scale(), scale());
            if (hurtStart >= 0 && now() - hurtStart < 260) {
                float k = (now() - hurtStart) / 260f;
                g2.translate(Math.sin(k * 40) * 7 * (1 - k), 0);
            }
            box(g2, 0, 0, designW(), designH(), BOARD, FRAME, 2);
            Maze maze = game.maze();
            if (visited.isEmpty()) visited.put(maze.start(), 0L);
            for (int r = 0; r < maze.height(); r++) {
                for (int c = 0; c < maze.width(); c++) {
                    Cell p = new Cell(r, c);
                    drawTile(g2, p, cellX(p), cellY(p));
                }
            }
            drawHintRoute(g2);
            drawTurrets(g2);
            drawLasers(g2);
            drawGoal(g2);
            drawMonsters(g2);
            drawPlayer(g2);
            drawStorm(g2);
            drawHurtFlash(g2);
            drawCelebration(g2);
            g2.dispose();
            drawControlsCard(g);
        }

        // ---------- tujuan finish (menara / mercusuar / inti server) ----------

        private static final float GOAL_S = 4.8f;

        private String[] goalSprite() {
            return switch (run.hero.goal) {
                case TOWER -> TOWER_SPRITE;
                case LIGHTHOUSE -> LIGHTHOUSE_SPRITE;
                case CORE -> CORE_SPRITE;
            };
        }

        private float goalW() { return goalSprite()[0].length() * GOAL_S; }
        private float goalH() { return goalSprite().length * GOAL_S; }
        private float goalX() { return cellX(game.maze().exit()) + TILE_W - goalW() - 6; }
        private float goalY() { return cellY(game.maze().exit()) + TILE_H - 8 - goalH(); }

        /** 0 = belum menyala, 1 = sudah menyala penuh (setelah player sampai). */
        private float activation() {
            if (!game.won()) return 0;
            if (winStart < 0) return 1;
            long t = now() - winStart - JUMP_MS;
            return Math.max(0, Math.min(1, t / (float) POLE_MS));
        }

        private void drawGoal(Graphics2D g2) {
            long t = now();
            float k = activation();
            float x = goalX();
            float y = goalY();
            String[] art = goalSprite();
            Color light;
            switch (run.hero.goal) {
                case TOWER -> light = k > 0 ? ((t / 200) % 2 == 0 ? CYAN : Color.WHITE)
                        : ((t / 600) % 2 == 0 ? new Color(0xE24B4A) : new Color(0x5A1D2A));
                case LIGHTHOUSE -> light = mix(new Color(0x3A3844), new Color(0xF5E128), k);
                default -> light = mix(new Color(0xE24B4A), CYAN, k);
            }
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 110));
            g2.fillOval(Math.round(x - 4), Math.round(y + goalH() - 6), Math.round(goalW() + 8), 10);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            sprite(g2, art, x, y, GOAL_S, false, Map.of('L', light));
            if (k <= 0) return;

            Graphics2D g = smooth(g2);
            switch (run.hero.goal) {
                case TOWER -> {
                    // Gelombang radio keluar dari puncak antena.
                    float cx = x + goalW() / 2f;
                    float cy = y + GOAL_S / 2f;
                    for (int i = 0; i < 3; i++) {
                        float phase = (float) ((t / 900.0 + i / 3.0) % 1.0);
                        float r = 10 + phase * 80;
                        int a = Math.round(220 * (1 - phase) * k);
                        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g.setColor(alpha(CYAN, a));
                        g.draw(new java.awt.geom.Arc2D.Float(cx - r, cy - r, r * 2, r * 2, -40, 80, java.awt.geom.Arc2D.OPEN));
                        g.draw(new java.awt.geom.Arc2D.Float(cx - r, cy - r, r * 2, r * 2, 140, 80, java.awt.geom.Arc2D.OPEN));
                    }
                    glowDot(g, cx, cy, 3, 14, CYAN, k);
                }
                case LIGHTHOUSE -> {
                    // Sorot lampu menyapu kiri-kanan.
                    float cx = x + goalW() / 2f;
                    float cy = y + GOAL_S * 3;
                    double sweep = Math.sin(t / 500.0) * 0.5;
                    for (int side = -1; side <= 1; side += 2) {
                        double ang = (side < 0 ? Math.PI : 0) + sweep * side;
                        float len = 190;
                        float spread = 0.22f;
                        java.awt.geom.Path2D.Float beam = new java.awt.geom.Path2D.Float();
                        beam.moveTo(cx, cy);
                        beam.lineTo(cx + (float) Math.cos(ang - spread) * len, cy + (float) Math.sin(ang - spread) * len);
                        beam.lineTo(cx + (float) Math.cos(ang + spread) * len, cy + (float) Math.sin(ang + spread) * len);
                        beam.closePath();
                        g.setPaint(new GradientPaint(cx, cy, alpha(new Color(0xF5E128), Math.round(170 * k)),
                                cx + (float) Math.cos(ang) * len, cy + (float) Math.sin(ang) * len, alpha(new Color(0xF5E128), 0)));
                        g.fill(beam);
                    }
                    glowDot(g, cx, cy, 4, 22, new Color(0xF5E128), k);
                }
                case CORE -> {
                    // Data biru naik dari inti server yang sudah pulih.
                    for (int i = 0; i < 14; i++) {
                        float phase = (float) (((t + i * 137) % 1100) / 1100.0);
                        float px = x + 6 + ((i * 29) % Math.max(1, Math.round(goalW() - 12)));
                        float py = y + goalH() * 0.6f - phase * 90;
                        int a = Math.round(230 * (1 - phase) * k);
                        g.setColor(alpha(i % 3 == 0 ? Color.WHITE : CYAN, a));
                        g.fill(new Rectangle2D.Float(px, py, 4, 4));
                    }
                    glowDot(g, x + goalW() / 2f, y + goalH() * 0.3f, 3, 26, CYAN, k * 0.8f);
                }
            }
            g.dispose();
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
                // Animasi finish: jalan ke samping tujuan -> menyalakan tujuan -> loncat senang.
                float standX = goalX() - SPRITE_W + 2;
                long t = winStart < 0 ? Long.MAX_VALUE : now() - winStart;
                flip = false;
                if (t < JUMP_MS) {
                    float k = t / (float) JUMP_MS;
                    sx = sx + (standX - sx) * k;
                    boolean stepA = (t / STEP_MS) % 2 == 0;
                    art = stepA ? PLAYER_WALK_A : PLAYER_WALK_B;
                } else if (t < JUMP_MS + POLE_MS) {
                    sx = standX;
                    art = PLAYER_GRAB;
                } else {
                    // Loncat-loncat senang selama kembang api, lalu berdiri.
                    long tt = t - JUMP_MS - POLE_MS;
                    boolean partying = tt < CELEBRATE_MS - CHEER_MS;
                    float k = partying ? (tt % CHEER_MS) / (float) CHEER_MS : 1;
                    sx = standX;
                    sy = groundY - (float) Math.sin(Math.PI * k) * 16;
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
            long t = now();
            // Berkedip selama kebal setelah kena serangan.
            boolean blink = run.invulnerable(t) && !game.won() && (t / 90) % 2 == 0;
            if (!blink) sprite(g2, art, sx, sy, SPRITE_S, flip, run.hero.palette);
            float cx = sx + SPRITE_W / 2f;
            float cy = sy + SPRITE_H / 2f;
            if (run.shielded(t)) drawShield(g2, cx, cy, t);
            if (run.swungAt() >= 0 && t - run.swungAt() < 220) drawSlash(g2, cx, cy, (t - run.swungAt()) / 220f);
            if (sparkStart >= 0 && t - sparkStart < 300) drawSpark(g2, cx, cy, (t - sparkStart) / 300f);
            if (popup()) drawBumpPopup(g2, cx, sy - 8);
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
            float bx = Math.max(6, Math.min(designW() - 6 - bw, cx - bw / 2f));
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
            int w = designW();
            int h = designH();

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
                // Kotak finish gelap dengan bingkai cyan supaya benda tujuannya kelihatan jelas.
                glow(g2, x, y, TILE_W, TILE_H, CYAN);
                box(g2, x, y, TILE_W, TILE_H, mix(INK, CYAN, game.won() ? 0.35f : 0.12f), CYAN, 3);
                PixelFont.drawBold(g2, run.hero.goalLabel, x + 8, y + 8, 1.5f, CYAN, 1.5f);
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

        /** Kartu "Controls" di tengah papan, digambar tanpa skala supaya selalu terbaca. */
        private void drawControlsCard(Graphics g) {
            if (controlsAt < 0) return;
            long t = now();
            long end = Math.min(controlsGoneAt, controlsAt + CONTROLS_MS);
            float fade = t < end ? 1 : 1 - (t - end) / 350f;
            if (fade <= 0) return;
            Graphics2D g2 = pixels(g);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, Math.min(1, fade))));
            String[][] rows = {
                {"\u2190\u2191\u2193\u2192", "Move (or W A S D)"},
                {"J", "Sword: knock a Glitch back"},
                {"K", "Shield: block lasers for 1.5s"},
                {"H", "Hint: show the route (" + run.hintsLeft() + " left)"},
                {"R", "Restart \u00B7 M: Sound \u00B7 Esc: Chapters"},
            };
            float s = 1.5f;
            float rowH = keycapHeight(s) + 10;
            float keyCol = 0;
            for (String[] r : rows) keyCol = Math.max(keyCol, keycapWidth(r[0], s));
            float textW = 0;
            for (String[] r : rows) textW = Math.max(textW, PixelFont.width(r[1], s, s));
            float w = 28 + keyCol + 16 + textW + 28;
            float h = 24 + PixelFont.height(2.25f) + 18 + rows.length * rowH + 14 + PixelFont.height(1.25f) + 20;
            float x = (getWidth() - w) / 2f;
            float y = (getHeight() - h) / 2f;
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fill(new Rectangle2D.Float(x + 6, y + 6, w, h));
            box(g2, x, y, w, h, PANEL, ORANGE, 3);
            float cy = y + 24;
            String title = "Controls \u00B7 " + run.hero.name + " \u2192 " + run.hero.goalName;
            PixelFont.drawBold(g2, title, x + 28, cy, 2.25f, ORANGE, 2.25f);
            cy += PixelFont.height(2.25f) + 18;
            for (String[] r : rows) {
                keycap(g2, r[0], x + 28, cy, s, ORANGE);
                PixelFont.draw(g2, r[1], x + 28 + keyCol + 16, cy + 4.5f, s, TEXT, s);
                cy += rowH;
            }
            cy += 4;
            if ((t / 500) % 2 == 0) PixelFont.draw(g2, "Make a move to close this card", x + 28, cy, 1.25f, MUTED, 1.25f);
            g2.dispose();
        }

        private float centerX(Cell p) { return cellX(p) + TILE_W / 2f; }
        private float centerY(Cell p) { return cellY(p) + TILE_H / 2f; }

        private Graphics2D smooth(Graphics2D g2) {
            Graphics2D g = (Graphics2D) g2.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            return g;
        }

        /** Hint: jalur bercahaya dari posisi player sampai exit, sel berikutnya diberi tanda +. */
        private void drawHintRoute(Graphics2D g2) {
            List<Cell> route = run.hintRoute();
            if (route.size() < 2) return;
            Graphics2D g = smooth(g2);
            long t = now();
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {2f, 9f}, 11 - (t / 40f) % 11));
            g.setColor(alpha(CYAN, 170));
            java.awt.geom.Path2D.Float line = new java.awt.geom.Path2D.Float();
            line.moveTo(centerX(route.get(0)), centerY(route.get(0)));
            for (int i = 1; i < route.size(); i++) line.lineTo(centerX(route.get(i)), centerY(route.get(i)));
            g.draw(line);
            for (int i = 1; i < route.size(); i++) {
                Cell c = route.get(i);
                float pulse = 0.55f + 0.45f * (float) Math.sin(t / 160.0 - i * 0.7);
                float r = 5 + 2 * pulse;
                g.setColor(alpha(CYAN, Math.round(60 * pulse)));
                g.fill(new java.awt.geom.Ellipse2D.Float(centerX(c) - r * 2, centerY(c) - r * 2, r * 4, r * 4));
                g.setColor(alpha(mix(CYAN, Color.WHITE, 0.4f), Math.round(150 + 105 * pulse)));
                g.fill(new java.awt.geom.Ellipse2D.Float(centerX(c) - r / 2, centerY(c) - r / 2, r, r));
            }
            g.dispose();
            Cell next = route.get(1);
            float x = cellX(next);
            float y = cellY(next);
            box(g2, x, y, TILE_W, TILE_H, alpha(CYAN, 40), null, 0);
            dashedBox(g2, x, y, TILE_W, TILE_H, CYAN);
            centeredText(g2, "+", x + TILE_W / 2f, y + 10, 2.5f, CYAN, 0);
        }

        /** Robot penjaga menempel di tembok; matanya makin merah menjelang menembak. */
        private void drawTurrets(Graphics2D g2) {
            long t = now();
            for (Turret tur : run.turrets()) {
                Cell at = tur.spec.at();
                float x = cellX(at);
                float y = cellY(at);
                box(g2, x + 2, y + 2, TILE_W - 4, TILE_H - 4, WALL, null, 0);
                float charge = tur.charge(t);
                Color eye = mix(new Color(0x7A1F35), PINK, charge);
                if (tur.lastFiredAt() >= 0 && t - tur.lastFiredAt() < 120) eye = Color.WHITE;
                float s = 5;
                float rw = ROBOT[0].length() * s;
                float rh = ROBOT.length * s;
                float rx = x + (TILE_W - rw) / 2f;
                float ry = y + (TILE_H - rh) / 2f;
                // Laras senjata mengarah ke lajur tembak.
                int dr = tur.spec.dr();
                int dc = tur.spec.dc();
                g2.setColor(new Color(0x46484F));
                float bx = x + TILE_W / 2f + dc * (TILE_W / 2f - 6) - (dc == 0 ? 5 : (dc > 0 ? 18 : 0));
                float by = y + TILE_H / 2f + dr * (TILE_H / 2f - 6) - (dr == 0 ? 5 : (dr > 0 ? 18 : 0));
                g2.fill(new Rectangle2D.Float(bx, by, dc == 0 ? 10 : 18, dr == 0 ? 10 : 18));
                if (charge > 0.6f) glow(g2, rx + s * 2, ry + s * 2, s * 6, s * 3, alpha(PINK, Math.round(255 * (charge - 0.6f) / 0.4f)));
                sprite(g2, ROBOT, rx, ry, s, false, Map.of('R', eye));
            }
        }

        /** Laser neon: pendaran pink lebar + inti putih tipis. */
        private void drawLasers(Graphics2D g2) {
            long t = now();
            Graphics2D g = smooth(g2);
            for (Laser l : run.lasers()) {
                Turret tur = l.source;
                Cell at = tur.spec.at();
                int dr = tur.spec.dr();
                int dc = tur.spec.dc();
                float pitchX = TILE_W + GAP;
                float pitchY = TILE_H + GAP;
                float d = l.distance(t);
                float hx = centerX(at) + dc * d * pitchX;
                float hy = centerY(at) + dr * d * pitchY;
                float tail = Math.max(0.5f, d - 0.9f);
                float tx = centerX(at) + dc * tail * pitchX;
                float ty = centerY(at) + dr * tail * pitchY;
                java.awt.geom.Line2D.Float beam = new java.awt.geom.Line2D.Float(tx, ty, hx, hy);
                g.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(alpha(PINK, 60));
                g.draw(beam);
                g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(alpha(PINK, 220));
                g.draw(beam);
                g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Color.WHITE);
                g.draw(beam);
            }
            g.dispose();
        }

        /** Glitch bergeser mulus antar sel; saat pingsan berwarna abu dan berkedip. */
        private void drawMonsters(Graphics2D g2) {
            long t = now();
            for (Monster m : run.monsters()) {
                float k = Math.min(1, (t - m.movedAt()) / 180f);
                boolean stunned = m.stunned(t);
                Cell from = stunned ? m.position() : m.previous();
                float x = cellX(from) + (cellX(m.position()) - cellX(from)) * k;
                float y = cellY(from) + (cellY(m.position()) - cellY(from)) * k;
                float s = 4.4f;
                String[] art = (t / 220) % 2 == 0 ? GLITCH_A : GLITCH_B;
                float mw = art[0].length() * s;
                float mh = art.length * s;
                float mx = x + (TILE_W - mw) / 2f;
                float my = y + TILE_H - FEET_GAP - mh;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillOval(Math.round(mx + mw / 2f - 18), Math.round(my + mh - 4), 36, 8);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                if (stunned) {
                    if ((t / 150) % 2 == 0) {
                        sprite(g2, art, mx, my, s, false, Map.of('V', new Color(0x6E6C7A), 'v', new Color(0x4A4856)));
                    }
                    centeredText(g2, "Z", mx + mw + 4, my - 10 - (t / 60) % 10, 1.75f, MUTED, 0);
                } else {
                    glow(g2, mx, my, mw, mh, alpha(new Color(0x9B6BFF), 120));
                    // Efek "glitch": bayangan pink & cyan bergeser sesekali.
                    if ((t / 90) % 7 < 2) {
                        float jx = ((t / 90) % 2 == 0 ? 3 : -3);
                        sprite(g2, art, mx - jx, my, s, false, Map.of('V', alpha(PINK, 140), 'v', alpha(PINK, 140),
                                'W', alpha(PINK, 90), 'K', alpha(PINK, 140), 'P', alpha(PINK, 140)));
                        sprite(g2, art, mx + jx, my, s, false, Map.of('V', alpha(CYAN, 140), 'v', alpha(CYAN, 140),
                                'W', alpha(CYAN, 90), 'K', alpha(CYAN, 140), 'P', alpha(CYAN, 140)));
                    }
                    sprite(g2, art, mx, my, s, false);
                }
            }
        }

        private void drawShield(Graphics2D g2, float cx, float cy, long t) {
            long left = run.shieldEndsAt() - t;
            if (left < 300 && (t / 60) % 2 == 0) return;
            Graphics2D g = smooth(g2);
            float r = 42 + (float) Math.sin(t / 90.0) * 2;
            g.setColor(alpha(CYAN, 45));
            g.fill(new java.awt.geom.Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
            g.setStroke(new BasicStroke(3f));
            g.setColor(alpha(CYAN, 220));
            g.draw(new java.awt.geom.Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
            g.setStroke(new BasicStroke(1.5f));
            g.setColor(alpha(Color.WHITE, 160));
            g.draw(new java.awt.geom.Arc2D.Float(cx - r + 6, cy - r + 6, r * 2 - 12, r * 2 - 12, 100, 70, java.awt.geom.Arc2D.OPEN));
            g.dispose();
        }

        /** Tebasan pedang berbentuk busur ke arah hadap. */
        private void drawSlash(Graphics2D g2, float cx, float cy, float k) {
            Graphics2D g = smooth(g2);
            int dr = run.faceDr();
            int dc = run.faceDc();
            double angle = Math.toDegrees(Math.atan2(-dr, dc));
            float reach = 34 + 16 * k;
            float ox = cx + dc * 26;
            float oy = cy + dr * 22;
            int a = Math.round(255 * (1 - k));
            g.setStroke(new BasicStroke(7 * (1 - k) + 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(alpha(ORANGE, a));
            g.draw(new java.awt.geom.Arc2D.Float(ox - reach, oy - reach, reach * 2, reach * 2,
                    (float) angle - 65, 130, java.awt.geom.Arc2D.OPEN));
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(alpha(Color.WHITE, a));
            g.draw(new java.awt.geom.Arc2D.Float(ox - reach + 5, oy - reach + 5, reach * 2 - 10, reach * 2 - 10,
                    (float) angle - 55, 110, java.awt.geom.Arc2D.OPEN));
            g.dispose();
        }

        private void drawSpark(Graphics2D g2, float cx, float cy, float k) {
            Graphics2D g = smooth(g2);
            int a = Math.round(255 * (1 - k));
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 10; i++) {
                double ang = i * Math.PI / 5 + 0.3;
                float r1 = 30 + 20 * k;
                float r2 = r1 + 12;
                g.setColor(alpha(i % 2 == 0 ? CYAN : Color.WHITE, a));
                g.draw(new java.awt.geom.Line2D.Float(cx + (float) Math.cos(ang) * r1, cy + (float) Math.sin(ang) * r1,
                        cx + (float) Math.cos(ang) * r2, cy + (float) Math.sin(ang) * r2));
            }
            g.dispose();
        }

        private void drawHurtFlash(Graphics2D g2) {
            if (hurtStart < 0) return;
            long dt = now() - hurtStart;
            if (dt > 350) return;
            int a = Math.round(110 * (1 - dt / 350f));
            g2.setColor(new Color(239, 91, 126, a));
            g2.fillRect(2, 2, designW() - 4, designH() - 4);
        }

        /** Badai: langit gelap, hujan miring, dan kilat sesekali. */
        private void drawStorm(Graphics2D g2) {
            if (!run.storm()) return;
            long t = now();
            int w = designW();
            int h = designH();
            g2.setColor(new Color(10, 14, 40, 95));
            g2.fillRect(2, 2, w - 4, h - 4);
            Graphics2D g = smooth(g2);
            g.setClip(2, 2, w - 4, h - 4);
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 160; i++) {
                float speed = 0.7f + (i % 7) * 0.08f;
                float x = (i * 97.3f + t * 0.25f) % (w + 80) - 40;
                float y = (i * 53.7f + t * speed) % (h + 60) - 30;
                g.setColor(new Color(170, 200, 255, 90 + (i % 4) * 30));
                g.draw(new java.awt.geom.Line2D.Float(x, y, x - 10, y + 28));
            }
            long cycle = t % 2600;
            if (cycle < 260) {
                float f = 1 - cycle / 260f;
                g.setColor(new Color(220, 230, 255, Math.round(120 * f)));
                g.fillRect(0, 0, w, h);
                java.util.Random rnd = new java.util.Random(t / 2600);
                float x = 60 + rnd.nextFloat() * (w - 120);
                java.awt.geom.Path2D.Float bolt = new java.awt.geom.Path2D.Float();
                bolt.moveTo(x, 0);
                float y = 0;
                while (y < h * 0.7f) {
                    y += 30 + rnd.nextFloat() * 30;
                    x += (rnd.nextFloat() - 0.5f) * 60;
                    bolt.lineTo(x, y);
                }
                g.setStroke(new BasicStroke(5f));
                g.setColor(new Color(190, 210, 255, Math.round(140 * f)));
                g.draw(bolt);
                g.setStroke(new BasicStroke(2f));
                g.setColor(new Color(255, 255, 255, Math.round(255 * f)));
                g.draw(bolt);
            }
            g.dispose();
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

    /** HUD: nyawa, timer (badai), sisa hint, jumlah langkah, dan pesan. */
    private final class FooterView extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(600, 58); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            int w = getWidth();
            int h = getHeight();
            box(g2, 0, 0, w, h, PANEL, PANEL_LINE, 2);
            long t = now();
            float s = 1.5f;
            float track = 1.5f;
            float textH = PixelFont.height(s);
            float ty = (h - textH) / 2f;
            float x = 18;

            // Nyawa
            String heart = String.valueOf(PixelFont.HEART);
            float hs = 2.4f;
            float hy = (h - PixelFont.height(hs)) / 2f;
            for (int i = 0; i < Adventure.MAX_HP; i++) {
                Color c = i < run.hp() ? PINK : new Color(0x3A3844);
                PixelFont.drawBold(g2, heart, x, hy, hs, c, 0);
                x += PixelFont.width(heart, hs) + 6;
            }
            x += 14;

            // Timer -> badai
            long left = run.timeLeftMs(t);
            String clock = String.valueOf(PixelFont.CLOCK);
            String time;
            Color timeColor;
            if (run.storm()) {
                time = "Storm";
                timeColor = (t / 300) % 2 == 0 ? new Color(0x9BB6FF) : TEXT;
            } else {
                long sec = (left + 999) / 1000;
                time = (sec / 60) + ":" + String.format("%02d", sec % 60);
                timeColor = sec <= 10 && (t / 300) % 2 == 0 ? ORANGE : TEXT;
            }
            PixelFont.drawBold(g2, clock, x, ty, s, timeColor, 0);
            x += PixelFont.width(clock, s) + 8;
            PixelFont.drawBold(g2, time, x, ty, s, timeColor, track);
            x += Math.max(PixelFont.width(time, s, track), PixelFont.width("0:00", s, track)) + 22;

            // Sisa hint
            String bulb = String.valueOf(PixelFont.BULB);
            PixelFont.drawBold(g2, bulb, x, ty, s, TEAL, 0);
            x += PixelFont.width(bulb, s) + 8;
            String hints = "x" + run.hintsLeft();
            PixelFont.drawBold(g2, hints, x, ty, s, run.hintsLeft() > 0 ? TEAL : MUTED, track);
            x += PixelFont.width(hints, s, track) + 22;

            // Langkah
            String movesLabel = "Moves";
            String movesValue = String.valueOf(game.moves());
            float labelW = PixelFont.width(movesLabel, s, track);
            float valueW = PixelFont.width(movesValue, s, track);
            float bw = labelW + 8 + valueW + 24;
            float bh = textH + 18;
            float by = (h - bh) / 2f;
            box(g2, x, by, bw, bh, INK, MUTED, 1.5f);
            PixelFont.drawBold(g2, movesLabel, x + 12, by + 9, s, CYAN, track);
            PixelFont.drawBold(g2, movesValue, x + 12 + labelW + 8, by + 9, s, ORANGE, track);
            x += bw + 20;

            // Pesan (dipotong kalau kepanjangan)
            Color msgColor = game.won() ? CYAN : run.dead() ? PINK : TEXT;
            String msg = feedback;
            float room = w - x - 18;
            while (msg.length() > 3 && PixelFont.width(msg, 1.25f, 1.25f) > room) msg = msg.substring(0, msg.length() - 4) + "..";
            PixelFont.draw(g2, msg, x, (h - PixelFont.height(1.25f)) / 2f, 1.25f, msgColor, 1.25f);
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
            start = new PixelButton("Press Start", PixelFont.PLAY, ORANGE, INK, e -> showScreen(HEROES));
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

            String stage = chapters.size() + " Chapters \u00B7 " + Hero.ALL.size() + " Heroes \u00B7 Neon Grid";
            y += badge(g2, stage, cx, y, INK, CYAN, CYAN) + 22;
            bigTitle(g2, "Maze Escape", cx, y, ORANGE);
            y += 42 + 22;
            centeredLines(g2, new String[] {
                "Pick a hero, dodge robot lasers, outrun the Glitch and switch on your",
                "hero's goal before the storm. Earn stars to unlock new chapters."
            }, cx, y, TEXT);
            y += linesHeight(2) + 26;

            float sx = cx - STRIP_W / 2f;
            box(g2, sx, y, STRIP_W, STRIP_H, INK, FRAME, 2);
            float ty = y + (STRIP_H - TILE) / 2f;

            // Empat ubin: hero, robot laser, Glitch, bendera finish.
            float step = (STRIP_W - 4 * TILE) / 5f;
            float[] xs = new float[4];
            for (int i = 0; i < 4; i++) xs[i] = sx + step + i * (TILE + step);
            glow(g2, xs[0], ty, TILE, TILE, ORANGE);
            box(g2, xs[0], ty, TILE, TILE, ORANGE, mix(ORANGE, Color.WHITE, 0.45f), 2);
            iconContent(g2, xs[0], ty, TILE, TILE, PLAYER_SPRITE, 3.6f, "Hero", INK);
            box(g2, xs[1], ty, TILE, TILE, WALL, WALL_LINE, 2);
            iconContent(g2, xs[1], ty, TILE, TILE, ROBOT, 5f, "Laser bot", PINK);
            box(g2, xs[2], ty, TILE, TILE, INK, new Color(0x9B6BFF), 2);
            iconContent(g2, xs[2], ty, TILE, TILE, GLITCH_A, 4.4f, "Glitch", new Color(0x9B6BFF));
            glow(g2, xs[3], ty, TILE, TILE, CYAN);
            box(g2, xs[3], ty, TILE, TILE, CYAN, mix(CYAN, Color.WHITE, 0.5f), 2);
            iconContent(g2, xs[3], ty, TILE, TILE, TOWER_SPRITE, 3.4f, "E \u00B7 Goal", INK);

            float fy = h - 26 - 44;
            box(g2, 30, fy, w - 60, 44, PANEL, PANEL_LINE, 2);
            float ts = 1.25f;
            float textY = fy + (44 - PixelFont.height(ts)) / 2f;
            PixelFont.draw(g2, "Move: Arrows / WASD \u00B7 J: Sword \u00B7 K: Shield \u00B7 H: Hint \u00B7 M: Sound", 50, textY, ts, MUTED, 1.25f);
            String coin = "Insert coin \u00B7 Ready player 1";
            PixelFont.draw(g2, coin, w - 50 - PixelFont.width(coin, ts, 1.25f), textY, ts, CYAN, 1.25f);
            g2.dispose();
        }
    }

    /** Layar setelah finish: bintang, ringkasan, chapter yang terbuka, atau ending cerita. */
    private final class ClearScreen extends JPanel {
        private static final float STAT_W = 230;
        private static final float STAT_H = 92;
        private static final float STAT_GAP = 18;
        private final PixelButton next;
        private final PixelButton retry;
        private final PixelButton list;
        private final Timer anim = new Timer(16, e -> animate());
        private long shownAt;
        private int starsSounded;
        private boolean unlockSounded;

        ClearScreen() {
            super(null);
            setOpaque(false);
            next = new PixelButton("Next Chapter", PixelFont.PLAY, ORANGE, INK, e -> nextOrChapters());
            retry = new PixelButton("Retry", PixelFont.RESTART, null, TEXT, e -> beginChapter()).outline(MUTED);
            list = new PixelButton("Chapters", PixelFont.HOME, null, CYAN, e -> showScreen(CHAPTERS)).outline(CYAN);
            add(next);
            add(retry);
            add(list);
        }

        void begin() {
            shownAt = now();
            starsSounded = 0;
            unlockSounded = false;
            int n = chapterIndex + 1;
            next.setVisible(n < chapters.size() && progress.unlocked(n));
            anim.start();
            revalidate();
        }

        private void animate() {
            long t = now() - shownAt;
            int stars = run.stars();
            while (starsSounded < stars && t > 350 + starsSounded * 300L) {
                starsSounded++;
                Sound.play(Sound.Effect.STAR);
            }
            if (!unlockSounded && unlockedNew && t > 450 + stars * 300L) {
                unlockSounded = true;
                Sound.play(Sound.Effect.UNLOCK);
            }
            if (t > 2000) anim.stop();
            repaint();
        }

        private boolean last() { return chapterIndex == chapters.size() - 1; }
        private float stack() { return 30 + 16 + 42 + 22 + 49 + 20 + 11 + 24 + STAT_H + 22 + 60 + 22 + 46; }
        private float top() { return Math.max(16, (getHeight() - stack()) / 2f); }

        @Override public void doLayout() {
            java.util.List<PixelButton> shown = new java.util.ArrayList<>();
            for (PixelButton b : new PixelButton[] {next, retry, list}) if (b.isVisible()) shown.add(b);
            float total = -18;
            for (PixelButton b : shown) total += b.getPreferredSize().width + 18;
            float x = (getWidth() - total) / 2f;
            float y = top() + stack() - 46;
            for (PixelButton b : shown) {
                Dimension d = b.getPreferredSize();
                b.setBounds(Math.round(x), Math.round(y), d.width, d.height);
                x += d.width + 18;
            }
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            int w = getWidth();
            gridBackground(g2, w, getHeight());
            float cx = w / 2f;
            float y = top();
            Chapter c = chapter();
            int stars = run.stars();
            long t = now() - shownAt;

            y += badge(g2, "Chapter " + c.number + " \u00B7 " + c.title, cx, y, ORANGE, mix(ORANGE, Color.WHITE, 0.35f), INK) + 16;
            bigTitle(g2, last() ? "Mission Complete!" : "Stage Clear!", cx, y, CYAN);
            y += 42 + 22;

            // Bintang muncul satu per satu dengan efek pop.
            float s = 7;
            String star = String.valueOf(PixelFont.STAR);
            float sw = PixelFont.width(star, s);
            float gap = 26;
            float sx = cx - (3 * sw + 2 * gap) / 2f;
            for (int i = 0; i < 3; i++) {
                float px = sx + i * (sw + gap);
                long at = 350 + i * 300L;
                boolean lit = i < stars && t >= at;
                float pop = lit ? Math.min(1, (t - at) / 180f) : 1;
                float scale = lit ? (pop < 0.6f ? 0.5f + pop : 1.1f - (pop - 0.6f) / 4f) : 1;
                float ss = s * scale;
                float ox = px + (sw - PixelFont.width(star, ss)) / 2f;
                float oy = y + (PixelFont.height(s) - PixelFont.height(ss)) / 2f;
                PixelFont.drawBold(g2, star, ox, oy, ss, lit ? new Color(0xF5E128) : new Color(0x3A3844), 0);
            }
            y += PixelFont.height(s) + 20;
            String reason = run.storm()
                    ? "The storm caught you. You still escaped: 1 star."
                    : run.damaged() ? "Escaped before the storm. Avoid every hit for 3 stars."
                    : "Escaped before the storm without a scratch!";
            centeredText(g2, reason, cx, y, 1.5f, TEXT, 1.5f);
            y += 11 + 24;

            float bx = cx - (3 * STAT_W + 2 * STAT_GAP) / 2f;
            int best = shortestMoves(c);
            long left = run.timeLeftMs(now());
            String time = run.storm() ? "Storm" : (left / 1000 / 60) + ":" + String.format("%02d", (left / 1000) % 60);
            stat(g2, bx, y, "Moves \u00B7 Best " + (best < 0 ? "-" : best), String.valueOf(game.moves()), ORANGE, MUTED);
            stat(g2, bx + STAT_W + STAT_GAP, y, "Time Left", time, CYAN, CYAN);
            stat(g2, bx + 2 * (STAT_W + STAT_GAP), y, "Hearts", run.hp() + " / " + Adventure.MAX_HP, PINK, MUTED);
            y += STAT_H + 22;

            // Info chapter berikutnya, atau ending cerita karakter di chapter terakhir.
            String[] info;
            Color infoColor = TEXT;
            if (last()) {
                info = wrap(hero().ending, 1.5f, 1.5f, Math.min(820, w - 80)).toArray(new String[0]);
            } else {
                int n = chapterIndex + 1;
                Chapter nc = chapters.get(n);
                if (progress.unlocked(n)) {
                    info = new String[] {(unlockedNew ? "Chapter " + nc.number + " unlocked: " : "Next: Chapter " + nc.number + " \u00B7 ") + nc.title + "!"};
                    infoColor = CYAN;
                } else {
                    info = new String[] {"Chapter " + nc.number + " needs " + nc.starsToUnlock + " " + PixelFont.STAR
                            + ". You have " + progress.totalStars() + " " + PixelFont.STAR + ". Replay for more stars!"};
                    infoColor = ORANGE;
                }
            }
            float ly = y;
            for (String line : info) {
                centeredText(g2, line, cx, ly, 1.5f, infoColor, 1.5f);
                ly += PixelFont.height(1.5f) + 10;
            }
            g2.dispose();
        }

        private void stat(Graphics2D g2, float x, float y, String label, String value, Color valueColor, Color edge) {
            box(g2, x, y, STAT_W, STAT_H, INK, edge, 2);
            centeredText(g2, label, x + STAT_W / 2f, y + 20, 1.25f, MUTED, 1.25f);
            centeredText(g2, value, x + STAT_W / 2f, y + 46, 3f, valueColor, 3f);
        }
    }

    /** Pilih karakter: tiga kartu dengan sprite, nama, peran, dan alasan menuju finish. */
    private final class HeroScreen extends JPanel {
        private static final float CARD_W = 272;
        private static final float CARD_H = 356;
        private static final float CARD_GAP = 22;
        private final PixelButton backButton;
        private final PixelButton chooseButton;

        HeroScreen() {
            super(null);
            setOpaque(false);
            backButton = new PixelButton("Back", '\u2190', null, TEXT, e -> back()).outline(MUTED);
            chooseButton = new PixelButton("Choose", PixelFont.PLAY, ORANGE, INK, e -> chooseHero(heroIndex));
            add(backButton);
            add(chooseButton);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int i = cardAt(e.getX(), e.getY());
                    if (i < 0) return;
                    if (e.getClickCount() >= 2) chooseHero(i);
                    else { heroIndex = i; Sound.play(Sound.Effect.SELECT); repaint(); }
                }
            });
        }

        private float cardsX() { return (getWidth() - (3 * CARD_W + 2 * CARD_GAP)) / 2f; }
        private float stack() { return 42 + 16 + PixelFont.height(1.5f) + 26 + CARD_H + 26 + chooseButton.getPreferredSize().height; }
        private float top() { return Math.max(16, (getHeight() - stack()) / 2f); }
        private float cardsY() { return top() + 42 + 16 + PixelFont.height(1.5f) + 26; }

        private int cardAt(int mx, int my) {
            for (int i = 0; i < 3; i++) {
                float x = cardsX() + i * (CARD_W + CARD_GAP);
                if (mx >= x && mx <= x + CARD_W && my >= cardsY() && my <= cardsY() + CARD_H) return i;
            }
            return -1;
        }

        @Override public void doLayout() {
            Dimension b = backButton.getPreferredSize();
            Dimension c = chooseButton.getPreferredSize();
            float y = cardsY() + CARD_H + 26;
            float total = b.width + 18 + c.width;
            float x = (getWidth() - total) / 2f;
            backButton.setBounds(Math.round(x), Math.round(y), b.width, b.height);
            chooseButton.setBounds(Math.round(x + b.width + 18), Math.round(y), c.width, c.height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            gridBackground(g2, getWidth(), getHeight());
            float cx = getWidth() / 2f;
            float y = top();
            bigTitle(g2, "Choose Hero", cx, y, ORANGE);
            y += 42 + 16;
            centeredText(g2, "Every hero has a reason to reach the exit. Left / Right to pick, Enter to choose.",
                    cx, y, 1.5f, MUTED, 1.5f);
            for (int i = 0; i < Hero.ALL.size(); i++) {
                drawCard(g2, Hero.ALL.get(i), cardsX() + i * (CARD_W + CARD_GAP), cardsY(), i == heroIndex);
            }
            g2.dispose();
        }

        private void drawCard(Graphics2D g2, Hero h, float x, float y, boolean selected) {
            if (selected) glow(g2, x, y, CARD_W, CARD_H, ORANGE);
            box(g2, x, y, CARD_W, CARD_H, PANEL, selected ? ORANGE : PANEL_LINE, selected ? 3 : 2);
            float px = x + 16;
            float py = y + 16;
            float pw = CARD_W - 32;
            float ph = 140;
            box(g2, px, py, pw, ph, selected ? new Color(0x3B3141) : new Color(0x2A2935), null, 0);
            float s = 9;
            String[] art = selected && (now() / 400) % 2 == 0 ? PLAYER_WALK_A : PLAYER_SPRITE;
            sprite(g2, art, px + (pw - 10 * s) / 2f, py + (ph - 11 * s) / 2f, s, false, h.palette);
            float ty = py + ph + 16;
            centeredText(g2, h.name, x + CARD_W / 2f, ty, 3, TEXT, 3);
            ty += PixelFont.height(3) + 10;
            centeredText(g2, h.role, x + CARD_W / 2f, ty, 1.5f, CYAN, 1.5f);
            ty += PixelFont.height(1.5f) + 14;
            for (String line : wrap(h.motive, 1.25f, 1.25f, CARD_W - 34)) {
                centeredText(g2, line, x + CARD_W / 2f, ty, 1.25f, selected ? TEXT : MUTED, 1.25f);
                ty += PixelFont.height(1.25f) + 7;
            }
        }
    }

    /** Pilih chapter: bintang terbaik, isi chapter, dan gembok kalau bintang belum cukup. */
    private final class ChapterScreen extends JPanel {
        private static final float CARD_W = 272;
        private static final float CARD_H = 310;
        private static final float CARD_GAP = 22;
        private final PixelButton backButton;
        private final PixelButton playButton;

        ChapterScreen() {
            super(null);
            setOpaque(false);
            backButton = new PixelButton("Back", '\u2190', null, TEXT, e -> back()).outline(MUTED);
            playButton = new PixelButton("Play", PixelFont.PLAY, ORANGE, INK, e -> openChapter(chapterIndex));
            add(backButton);
            add(playButton);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int i = cardAt(e.getX(), e.getY());
                    if (i < 0) return;
                    if (e.getClickCount() >= 2) openChapter(i);
                    else { chapterIndex = i; Sound.play(Sound.Effect.SELECT); repaint(); }
                }
            });
        }

        private float cardsX() { return (getWidth() - (3 * CARD_W + 2 * CARD_GAP)) / 2f; }
        private float stack() { return 42 + 16 + PixelFont.height(1.5f) + 26 + CARD_H + 26 + playButton.getPreferredSize().height; }
        private float top() { return Math.max(16, (getHeight() - stack()) / 2f); }
        private float cardsY() { return top() + 42 + 16 + PixelFont.height(1.5f) + 26; }

        private int cardAt(int mx, int my) {
            for (int i = 0; i < chapters.size(); i++) {
                float x = cardsX() + i * (CARD_W + CARD_GAP);
                if (mx >= x && mx <= x + CARD_W && my >= cardsY() && my <= cardsY() + CARD_H) return i;
            }
            return -1;
        }

        @Override public void doLayout() {
            Dimension b = backButton.getPreferredSize();
            Dimension p = playButton.getPreferredSize();
            float y = cardsY() + CARD_H + 26;
            float total = b.width + 18 + p.width;
            float x = (getWidth() - total) / 2f;
            backButton.setBounds(Math.round(x), Math.round(y), b.width, b.height);
            playButton.setBounds(Math.round(x + b.width + 18), Math.round(y), p.width, p.height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            gridBackground(g2, getWidth(), getHeight());
            float cx = getWidth() / 2f;
            float y = top();
            bigTitle(g2, "Chapters", cx, y, CYAN);
            y += 42 + 16;
            String sub = "Playing as " + hero().name + " \u00B7 " + PixelFont.STAR + " " + progress.totalStars()
                    + " / " + (3 * chapters.size()) + " \u00B7 Earn stars to unlock the next chapter";
            centeredText(g2, sub, cx, y, 1.5f, MUTED, 1.5f);
            for (int i = 0; i < chapters.size(); i++) {
                drawCard(g2, i, cardsX() + i * (CARD_W + CARD_GAP), cardsY(), i == chapterIndex);
            }
            g2.dispose();
        }

        private void drawCard(Graphics2D g2, int i, float x, float y, boolean selected) {
            Chapter c = chapters.get(i);
            boolean open = progress.unlocked(i);
            Color accent = open ? (selected ? ORANGE : CYAN) : MUTED;
            if (selected && open) glow(g2, x, y, CARD_W, CARD_H, ORANGE);
            box(g2, x, y, CARD_W, CARD_H, PANEL, selected ? accent : PANEL_LINE, selected ? 3 : 2);
            float cx = x + CARD_W / 2f;
            float ty = y + 20;
            ty += badge(g2, "Chapter " + c.number, cx, ty, INK, accent, accent) + 16;
            centeredText(g2, c.title, cx, ty, 2.5f, open ? TEXT : MUTED, 2.5f);
            ty += PixelFont.height(2.5f) + 10;
            centeredText(g2, c.place, cx, ty, 1.25f, MUTED, 1.25f);
            ty += PixelFont.height(1.25f) + 18;
            starRow(g2, cx, ty, 4, progress.best(i), 3);
            ty += PixelFont.height(4) + 22;
            String[] info = {
                "Map " + c.maze.width() + "x" + c.maze.height() + " \u00B7 Time " + c.timeLimitSec + "s",
                "Hints " + c.hints + " \u00B7 Robots " + c.turrets.size(),
                "Glitch " + c.monsterSpawns.size() + (c.monsterSpawns.isEmpty() ? "" : " chasing you"),
            };
            for (String line : info) {
                centeredText(g2, line, cx, ty, 1.25f, open ? TEXT : MUTED, 1.25f);
                ty += PixelFont.height(1.25f) + 9;
            }
            if (!open) {
                g2.setColor(new Color(0, 0, 0, 130));
                g2.fill(new Rectangle2D.Float(x + 2, y + 2, CARD_W - 4, CARD_H - 4));
                String lock = String.valueOf(PixelFont.LOCK);
                box(g2, x + 22, y + CARD_H / 2f - 62, CARD_W - 44, 128, INK, ORANGE, 2);
                centeredText(g2, lock, cx, y + CARD_H / 2f - 46, 6, ORANGE, 0);
                centeredText(g2, "Need " + c.starsToUnlock + " " + PixelFont.STAR, cx, y + CARD_H / 2f + 12, 2.25f, ORANGE, 2.25f);
                centeredText(g2, "You have " + progress.totalStars() + " " + PixelFont.STAR, cx,
                        y + CARD_H / 2f + 42, 1.25f, TEXT, 1.25f);
            }
        }
    }

    /** Cerita pembuka chapter, ditulis huruf demi huruf (mesin ketik). */
    private final class StoryScreen extends JPanel {
        private static final int CHAR_MS = 22;
        private long startAt;
        private final Timer typing = new Timer(30, e -> repaint());
        private final PixelButton backButton;
        private final PixelButton startButton;

        StoryScreen() {
            super(null);
            setOpaque(false);
            backButton = new PixelButton("Chapters", '\u2190', null, TEXT, e -> back()).outline(MUTED);
            startButton = new PixelButton("Start Chapter", PixelFont.PLAY, ORANGE, INK, e -> beginChapter());
            add(backButton);
            add(startButton);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { skip(); }
            });
        }

        void begin() {
            startAt = now();
            typing.start();
        }

        private String text() { return hero().story(chapterIndex); }

        private int shown() {
            return (int) Math.min(text().length(), (now() - startAt) / CHAR_MS);
        }

        /** Tampilkan semua teks sekaligus. Mengembalikan false kalau teks memang sudah lengkap. */
        boolean skip() {
            if (shown() >= text().length()) return false;
            startAt = 0;
            repaint();
            return true;
        }

        private float panelW() { return Math.min(860, getWidth() - 80); }
        private float panelX() { return (getWidth() - panelW()) / 2f; }
        private float panelY() { return Math.max(20, (getHeight() - 420 - 72) / 2f); }

        @Override public void doLayout() {
            Dimension b = backButton.getPreferredSize();
            Dimension s = startButton.getPreferredSize();
            float y = panelY() + 420 + 26;
            float total = b.width + 18 + s.width;
            float x = (getWidth() - total) / 2f;
            backButton.setBounds(Math.round(x), Math.round(y), b.width, b.height);
            startButton.setBounds(Math.round(x + b.width + 18), Math.round(y), s.width, s.height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            gridBackground(g2, getWidth(), getHeight());
            Hero h = hero();
            Chapter c = chapter();
            float x = panelX();
            float y = panelY();
            float w = panelW();
            box(g2, x, y, w, 420, PANEL, FRAME, 2);

            // Kiri: potret karakter
            float pw = 230;
            box(g2, x + 24, y + 24, pw, 372, new Color(0x2A2935), null, 0);
            float s = 12;
            String[] art = (now() / 450) % 2 == 0 ? PLAYER_SPRITE : PLAYER_WALK_A;
            sprite(g2, art, x + 24 + (pw - 10 * s) / 2f, y + 60, s, false, h.palette);
            centeredText(g2, h.name, x + 24 + pw / 2f, y + 60 + 11 * s + 26, 3, TEXT, 3);
            centeredText(g2, h.role, x + 24 + pw / 2f, y + 60 + 11 * s + 62, 1.5f, CYAN, 1.5f);

            // Kanan: judul chapter + cerita
            float tx = x + 24 + pw + 32;
            float tw = w - (tx - x) - 28;
            float ty = y + 32;
            String badgeText = "Chapter " + c.number + " \u00B7 " + c.place;
            float bw = PixelFont.width(badgeText, 1.5f, 1.5f) + 30;
            box(g2, tx, ty, bw, PixelFont.height(1.5f) + 20, INK, ORANGE, 2);
            PixelFont.drawBold(g2, badgeText, tx + 15, ty + 10, 1.5f, ORANGE, 1.5f);
            ty += PixelFont.height(1.5f) + 20 + 22;
            PixelFont.drawBold(g2, c.title, tx + 3, ty + 3, 4, mix(CYAN, BOARD, 0.75f), 4);
            PixelFont.drawBold(g2, c.title, tx, ty, 4, CYAN, 4);
            ty += PixelFont.height(4) + 26;

            String visible = text().substring(0, shown());
            float ts = 1.75f;
            for (String line : wrap(text(), ts, 1.5f, tw)) {
                int n = Math.min(line.length(), visible.length());
                if (n <= 0) break;
                PixelFont.draw(g2, line.substring(0, n), tx, ty, ts, TEXT, 1.5f);
                visible = visible.length() > line.length() ? visible.substring(Math.min(visible.length(), line.length() + 1)) : "";
                ty += PixelFont.height(ts) + 12;
            }
            boolean done = shown() >= text().length();
            if (done) {
                typing.stop();
                String info = "Time " + c.timeLimitSec + "s \u00B7 Hints " + c.hints + " \u00B7 Robots "
                        + c.turrets.size() + " \u00B7 Glitch " + c.monsterSpawns.size();
                PixelFont.draw(g2, info, tx, y + 420 - 64, 1.25f, MUTED, 1.25f);
                if ((now() / 500) % 2 == 0) {
                    PixelFont.drawBold(g2, "Press Enter to start", tx, y + 420 - 38, 1.5f, ORANGE, 1.5f);
                }
            } else if ((now() / 300) % 2 == 0) {
                g2.setColor(ORANGE);
                g2.fillRect(Math.round(tx), Math.round(ty), 10, 4);
            }
            g2.dispose();
        }
    }

    /** Nyawa habis. */
    private final class GameOverScreen extends JPanel {
        private final PixelButton retry;
        private final PixelButton chaptersButton;

        GameOverScreen() {
            super(null);
            setOpaque(false);
            retry = new PixelButton("Retry", PixelFont.RESTART, ORANGE, INK, e -> beginChapter());
            chaptersButton = new PixelButton("Chapters", '\u2190', null, CYAN, e -> showScreen(CHAPTERS)).outline(CYAN);
            add(retry);
            add(chaptersButton);
        }

        private float top() { return Math.max(24, (getHeight() - 400) / 2f); }

        @Override public void doLayout() {
            Dimension a = retry.getPreferredSize();
            Dimension b = chaptersButton.getPreferredSize();
            float y = top() + 400 - a.height;
            float x = (getWidth() - (a.width + 18 + b.width)) / 2f;
            retry.setBounds(Math.round(x), Math.round(y), a.width, a.height);
            chaptersButton.setBounds(Math.round(x + a.width + 18), Math.round(y), b.width, b.height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = pixels(g);
            gridBackground(g2, getWidth(), getHeight());
            float cx = getWidth() / 2f;
            float y = top();
            float s = 7;
            String[] face = (now() / 300) % 2 == 0 ? CRY_EMOTE_A : CRY_EMOTE_B;
            box(g2, cx - 70, y, 140, 130, Color.WHITE, INK, 3);
            sprite(g2, face, cx - 13 * s / 2f, y + (130 - 15 * s) / 2f, s);
            y += 130 + 28;
            bigTitle(g2, "Game Over", cx, y, PINK);
            y += 42 + 22;
            centeredLines(g2, new String[] {
                hero().name + " ran out of hearts in Chapter " + chapter().number + ".",
                "Tip: J swings your sword at a Glitch. K raises a shield against lasers."
            }, cx, y, TEXT);
            g2.dispose();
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
