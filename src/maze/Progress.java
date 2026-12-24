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

/** Bintang terbaik tiap chapter dan aturan membuka chapter berikutnya. */
final class Progress {
    private final List<Chapter> chapters;
    private final int[] best;

    Progress(List<Chapter> chapters) {
        this.chapters = chapters;
        this.best = new int[chapters.size()];
    }

    int best(int index) { return best[index]; }

    int totalStars() {
        int sum = 0;
        for (int s : best) sum += s;
        return sum;
    }

    boolean unlocked(int index) {
        return totalStars() >= chapters.get(index).starsToUnlock;
    }

    /** Simpan hasil kalau lebih baik. Mengembalikan true kalau ada chapter baru yang terbuka. */
    boolean record(int index, int stars) {
        boolean[] before = new boolean[chapters.size()];
        for (int i = 0; i < before.length; i++) before[i] = unlocked(i);
        best[index] = Math.max(best[index], stars);
        for (int i = 0; i < before.length; i++) if (!before[i] && unlocked(i)) return true;
        return false;
    }
}
