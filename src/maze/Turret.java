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
 * Robot penjaga yang menempel di tembok dan menembakkan laser lurus secara berkala.
 * Laser berjalan di sepanjang "lajur": sel terbuka berurutan sampai kena tembok atau tepi peta.
 */
final class Turret {
    final Chapter.TurretSpec spec;
    final List<Cell> lane;
    private long nextFireAt;
    private long lastFiredAt = -1;

    Turret(Maze maze, Chapter.TurretSpec spec, long now) {
        this.spec = spec;
        this.lane = lane(maze, spec);
        this.nextFireAt = now + spec.offsetMs();
    }

    long lastFiredAt() { return lastFiredAt; }
    /** 0..1: seberapa dekat ke tembakan berikutnya (untuk animasi mata robot). */
    float charge(long now) {
        long left = nextFireAt - now;
        return Math.max(0, Math.min(1, 1 - left / (float) spec.periodMs()));
    }

    /** Tembakkan laser baru kalau sudah waktunya, kalau belum kembalikan null. */
    Laser tryFire(long now) {
        if (now < nextFireAt || lane.isEmpty()) return null;
        nextFireAt = now + spec.periodMs();
        lastFiredAt = now;
        return new Laser(this, now);
    }

    static List<Cell> lane(Maze maze, Chapter.TurretSpec spec) {
        List<Cell> cells = new ArrayList<>();
        Cell c = spec.at().offset(spec.dr(), spec.dc());
        while (maze.open(c)) {
            cells.add(c);
            c = c.offset(spec.dr(), spec.dc());
        }
        return List.copyOf(cells);
    }

    /** Robot hanya valid kalau duduk di tembok di dalam peta dan punya lajur tembak. */
    static boolean validFor(Maze maze, Chapter.TurretSpec spec) {
        Cell at = spec.at();
        boolean inside = at.row() >= 0 && at.row() < maze.height() && at.col() >= 0 && at.col() < maze.width();
        return inside && !maze.open(at) && !lane(maze, spec).isEmpty();
    }
}
