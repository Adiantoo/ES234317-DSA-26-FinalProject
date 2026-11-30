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

public final class GameState {
    private final Maze maze;
    private final PathFinder finder;
    private Cell player;
    private int moves;

    public GameState(Maze maze, PathFinder finder) {
        this.maze = maze;
        this.finder = finder;
        reset();
    }

    public Maze maze() { return maze; }
    public Cell player() { return player; }
    public int moves() { return moves; }
    public boolean won() { return player.equals(maze.exit()); }

    public void reset() {
        player = maze.start();
        moves = 0;
    }

    /** Return true only when the move is applied. */
    public boolean move(int dr, int dc) {
        // TODO B: allow one legal orthogonal step before victory. Count it once.
        if (won()) return false;

        Cell next = player.offset(dr, dc);
        if (!maze.neighbours(player).contains(next)) return false;

        player = next;
        moves++;
        return true;
    }

    public List<Cell> route() { return finder.path(maze, player, maze.exit()); }
}
