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

/** Satu tembakan laser yang meluncur di lajur robot dengan kecepatan tetap. */
final class Laser {
    /** Kecepatan laser dalam sel per detik. */
    static final float SPEED = 5.5f;

    final Turret source;
    final long firedAt;
    private boolean alive = true;

    Laser(Turret source, long firedAt) {
        this.source = source;
        this.firedAt = firedAt;
    }

    boolean alive() { return alive; }
    void stop() { alive = false; }

    /** Jarak dari robot dalam satuan sel (1 = sel pertama di lajur). */
    float distance(long now) {
        return 0.5f + SPEED * (now - firedAt) / 1000f;
    }

    /** Sel tempat ujung laser berada sekarang, atau null kalau sudah lewat lajur. */
    Cell cell(long now) {
        int index = Math.round(distance(now)) - 1;
        if (index < 0) return null;
        if (index >= source.lane.size()) return null;
        return source.lane.get(index);
    }

    boolean finished(long now) {
        return distance(now) > source.lane.size() + 0.5f;
    }
}
