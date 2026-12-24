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

import java.util.ArrayList;
import java.util.List;

/**
 * Satu chapter: peta, batas waktu, jatah hint, posisi monster, dan robot laser.
 * Kesulitan naik tiap chapter: peta lebih besar, waktu lebih ketat, musuh lebih banyak.
 */
final class Chapter {
    /** Robot penjaga: duduk di sel tembok dan menembak lurus ke arah (dr, dc). */
    record TurretSpec(Cell at, int dr, int dc, long periodMs, long offsetMs) {}

    final int number;
    final String title;
    final String place;
    final Maze maze;
    final int timeLimitSec;
    final int hints;
    final long monsterStepMs;
    final List<Cell> monsterSpawns;
    final List<TurretSpec> turrets;
    /** Total bintang yang dibutuhkan untuk membuka chapter ini. */
    final int starsToUnlock;
    final Music.Theme theme;

    Chapter(int number, String title, String place, Maze maze, int timeLimitSec, int hints,
            long monsterStepMs, List<Cell> monsterSpawns, List<TurretSpec> turrets,
            int starsToUnlock, Music.Theme theme) {
        this.number = number;
        this.title = title;
        this.place = place;
        this.maze = maze;
        this.timeLimitSec = timeLimitSec;
        this.hints = hints;
        this.monsterStepMs = monsterStepMs;
        this.starsToUnlock = starsToUnlock;
        this.theme = theme;
        // Buang monster/robot yang tidak cocok dengan peta (misal saat menguji fixture lain).
        List<Cell> spawns = new ArrayList<>();
        for (Cell c : monsterSpawns) if (maze.open(c) && !c.equals(maze.start())) spawns.add(c);
        List<TurretSpec> guns = new ArrayList<>();
        for (TurretSpec t : turrets) if (Turret.validFor(maze, t)) guns.add(t);
        this.monsterSpawns = List.copyOf(spawns);
        this.turrets = List.copyOf(guns);
    }

    /** Tiga chapter. Chapter 1 memakai peta dari GameState yang dikirim ke MazeApp. */
    static List<Chapter> campaign(Maze first) {
        Maze two = new Maze(
            "S...#....",
            ".##.#.##.",
            "....#...#",
            "#.#...#..",
            "..#.##..#",
            ".##....#.",
            "....#...E");
        Maze three = new Maze(
            "S.....#....",
            ".###.##.##.",
            ".#.....#...",
            ".#.###.#.#.",
            "...#.....#.",
            "##.#.###.#.",
            "....#.....E");
        return List.of(
            new Chapter(1, "Gerbang Neon", "Neon Gate", first, 45, 3, 0,
                List.of(),
                List.of(new TurretSpec(new Cell(2, 3), 0, -1, 2600, 900)),
                0, Music.Theme.CHAPTER1),
            new Chapter(2, "Hutan Sirkuit", "Circuit Woods", two, 60, 2, 720,
                List.of(new Cell(2, 6)),
                List.of(new TurretSpec(new Cell(2, 4), 0, -1, 2200, 600),
                        new TurretSpec(new Cell(4, 5), 0, 1, 2000, 1400),
                        new TurretSpec(new Cell(3, 6), 1, 0, 2400, 200)),
                2, Music.Theme.CHAPTER2),
            new Chapter(3, "Inti Badai", "Storm Core", three, 75, 1, 560,
                List.of(new Cell(2, 9), new Cell(4, 5)),
                List.of(new TurretSpec(new Cell(1, 2), 1, 0, 1900, 300),
                        new TurretSpec(new Cell(3, 4), 1, 0, 1700, 1100),
                        new TurretSpec(new Cell(5, 6), -1, 0, 1800, 700),
                        new TurretSpec(new Cell(1, 8), 1, 0, 1600, 1500)),
                4, Music.Theme.CHAPTER3));
    }
}
