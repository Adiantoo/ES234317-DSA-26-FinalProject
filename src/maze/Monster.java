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

import java.util.List;

/**
 * Glitch: monster yang mengejar player. Setiap langkah, monster memakai BFS yang sama
 * dengan fitur Hint untuk mencari rute terpendek ke posisi player, lalu maju satu sel.
 */
final class Monster {
    final Cell spawn;
    private Cell position;
    private Cell previous;
    private long movedAt;
    private long nextStepAt;
    private long stunnedUntil;

    Monster(Cell spawn, long now, long graceMs) {
        this.spawn = spawn;
        this.position = spawn;
        this.previous = spawn;
        this.movedAt = now;
        this.nextStepAt = now + graceMs;
    }

    Cell position() { return position; }
    Cell previous() { return previous; }
    long movedAt() { return movedAt; }
    boolean stunned(long now) { return now < stunnedUntil; }

    /** Maju satu sel ke arah target kalau sudah waktunya. Mengembalikan true kalau bergerak. */
    boolean step(Maze maze, PathFinder finder, Cell target, long now, long stepMs) {
        if (stunned(now) || now < nextStepAt) return false;
        nextStepAt = now + stepMs;
        List<Cell> route = finder.path(maze, position, target);
        if (route.size() < 2) return false;
        previous = position;
        position = route.get(1);
        movedAt = now;
        return true;
    }

    /** Kena pedang atau tameng: terlempar balik ke tempat muncul dan pingsan sebentar. */
    void knockBack(long now, long stunMs) {
        previous = position;
        position = spawn;
        movedAt = now;
        stunnedUntil = now + stunMs;
        nextStepAt = stunnedUntil;
    }
}
