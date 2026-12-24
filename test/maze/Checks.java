package maze;

import java.util.List;

public final class Checks {
    static void require(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    /** Rute valid: ujung benar, setiap pasangan berurutan bertetangga, dan jumlah langkah sesuai. */
    static void requireRoute(Maze m, List<Cell> route, Cell from, Cell to, int moves, String label) {
        require(route.size() == moves + 1, label + ": move count");
        require(route.get(0).equals(from), label + ": starts at from");
        require(route.get(route.size() - 1).equals(to), label + ": ends at to");
        for (int i = 1; i < route.size(); i++) {
            require(m.neighbours(route.get(i - 1)).contains(route.get(i)), label + ": legal edge " + i);
        }
    }

    public static void main(String[] args) {
        Maze m = new Maze("S#E", "...");
        GameState g = new GameState(m, new BfsFinder());
        require(!m.open(new Cell(0, 1)), "wall");
        require(!m.open(new Cell(-1, 0)), "boundary");
        require(m.open(m.exit()), "exit is walkable");
        require(g.moves() == 0 && g.player().equals(m.start()), "initial state");
        System.out.println("Supplied model checks passed.");
        if (args.length == 0) return;
        require(m.neighbours(m.start()).equals(List.of(new Cell(1, 0))), "A: neighbours");
        require(!g.move(0, 1) && g.moves() == 0, "B: wall leaves state unchanged");
        require(g.move(1, 0) && g.moves() == 1, "B: legal move");
        g.reset();
        List<Cell> route = g.route();
        require(route.size() == 5 && route.get(0).equals(m.start())
                && route.get(4).equals(m.exit()), "C: four-step detour");
        System.out.println("First three milestones passed.");

        // ===== Week 2: BFS + hint =====
        BfsFinder bfs = new BfsFinder();

        // S#E / ... : detour 4 langkah, hint dari start ke bawah, dari (1,1) ke kanan.
        g.reset();
        requireRoute(m, g.route(), m.start(), m.exit(), 4, "C: detour");
        require(g.route().get(1).equals(new Cell(1, 0)), "Hint from (0,0) points down");
        require(g.move(1, 0) && g.move(0, 1), "walk to (1,1)");
        require(g.route().get(1).equals(new Cell(1, 2)), "Hint from (1,1) points right");
        Cell before = g.player();
        int movesBefore = g.moves();
        g.route();
        g.route();
        require(g.player().equals(before) && g.moves() == movesBefore, "Repeated hints keep position and count");

        // S. / .E : ada loop, tetap berhenti dan hasilnya 2 langkah.
        Maze loop = new Maze("S.", ".E");
        requireRoute(loop, bfs.path(loop, loop.start(), loop.exit()), loop.start(), loop.exit(), 2, "Loop map");

        // S#E (satu baris): tidak ada jalan -> list kosong.
        Maze blocked = new Maze("S#E");
        require(bfs.path(blocked, blocked.start(), blocked.exit()).isEmpty(), "Unreachable exit gives empty route");

        // Ujung sama: satu cell, nol langkah.
        Cell same = new Cell(1, 1);
        require(bfs.path(m, same, same).equals(List.of(same)), "Equal endpoints give singleton route");

        // Peta lebih besar (DEMO): rute terpendek 11 langkah.
        Maze demo = new Maze("S..#...", ".#.#.#.", "...#.#.", ".#...#E", ".......");
        requireRoute(demo, bfs.path(demo, demo.start(), demo.exit()), demo.start(), demo.exit(), 11, "DEMO shortest");

        // SE (satu baris): kiri & diagonal ditolak, kanan menang, gerakan setelahnya diabaikan, restart.
        Maze tiny = new Maze("SE");
        GameState t = new GameState(tiny, bfs);
        require(!t.move(0, -1) && !t.move(1, 1) && t.moves() == 0, "SE: left and diagonal ignored");
        require(t.move(0, 1) && t.won() && t.moves() == 1, "SE: right wins in one move");
        require(!t.move(0, -1) && t.moves() == 1, "SE: moves after victory ignored");
        t.reset();
        require(t.player().equals(tiny.start()) && t.moves() == 0, "SE: restart");

        System.out.println("Week 2 checks passed.");

        // ===== Fitur kreatif: chapter, hint terbatas, monster BFS, laser, bintang =====
        long now = 1_000_000L;
        Hero hero = Hero.ALL.get(0);

        // Hint terbatas: menampilkan rute lengkap dari posisi sekarang, hilang setelah langkah sah.
        Chapter tutorial = new Chapter(1, "Test", "Test", m, 30, 1, 0, List.of(), List.of(), 0, Music.Theme.CHAPTER1);
        Adventure adv = new Adventure(tutorial, hero, bfs, now);
        List<Cell> full = adv.requestHint();
        requireRoute(m, full, m.start(), m.exit(), 4, "Full-route hint");
        require(adv.hintsLeft() == 0 && adv.requestHint() == null, "Hint quota runs out");
        require(adv.move(1, 0, now) && adv.hintRoute().isEmpty(), "Hint route clears after a legal step");

        // Bintang: finish tanpa kena serangan sebelum badai = 3, setelah badai = 1.
        adv.restart(now);
        for (int[] d : new int[][] {{1, 0}, {0, 1}, {0, 1}, {-1, 0}}) adv.move(d[0], d[1], now);
        require(adv.game.won() && adv.stars() == 3, "Clean finish gives 3 stars");
        adv.restart(now);
        adv.update(now + 31_000);
        require(adv.storm(), "Timer running out starts the storm");
        for (int[] d : new int[][] {{1, 0}, {0, 1}, {0, 1}, {-1, 0}}) adv.move(d[0], d[1], now + 31_000);
        require(adv.game.won() && adv.stars() == 1, "Finishing in the storm gives 1 star");

        // Unlock chapter pakai total bintang.
        List<Chapter> campaign = Chapter.campaign(MazeApp.DEMO);
        Progress progress = new Progress(campaign);
        require(progress.unlocked(0) && !progress.unlocked(1), "Only chapter 1 is open at first");
        require(!progress.record(0, 1) && !progress.unlocked(1), "1 star is not enough for chapter 2");
        require(progress.record(0, 2) && progress.unlocked(1) && !progress.unlocked(2), "2 stars open chapter 2");

        // Monster mengejar lewat rute BFS terpendek, satu sel per langkah.
        Monster glitch = new Monster(new Cell(0, 2), now, 0);
        require(glitch.step(m, bfs, m.start(), now, 500) && glitch.position().equals(new Cell(1, 2)),
                "Glitch steps along the shortest route");
        require(!glitch.step(m, bfs, m.start(), now + 100, 500), "Glitch waits for its next step time");

        // Robot laser: lajur berhenti di tembok; tameng menahan laser, tanpa tameng nyawa berkurang.
        Chapter.TurretSpec gun = new Chapter.TurretSpec(new Cell(2, 3), 0, -1, 1000, 0);
        require(Turret.lane(MazeApp.DEMO, gun).equals(List.of(new Cell(2, 2), new Cell(2, 1), new Cell(2, 0))),
                "Laser lane stops at the map edge");
        Maze corridor = new Maze("S.#", "..E");
        Chapter shooting = new Chapter(1, "Test", "Test", corridor, 60, 0, 0, List.of(),
                List.of(new Chapter.TurretSpec(new Cell(0, 2), 0, -1, 10_000, 0)), 0, Music.Theme.CHAPTER1);
        Adventure shot = new Adventure(shooting, hero, bfs, now);
        require(shot.raiseShield(now), "Shield can be raised");
        shot.update(now);
        shot.update(now + 200);
        require(shot.hp() == Adventure.MAX_HP, "Shield blocks the laser");
        shot.restart(now);
        shot.update(now);
        shot.update(now + 200);
        require(shot.hp() == Adventure.MAX_HP - 1 && shot.damaged(), "Unshielded laser costs a heart");

        System.out.println("Creative feature checks passed.");
    }
}
