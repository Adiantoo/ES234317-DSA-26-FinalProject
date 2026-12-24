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
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Satu kali main sebuah chapter: nyawa, timer + badai, hint terbatas, tameng, pedang,
 * monster pengejar, dan robot laser. Aturan gerak tetap milik {@link GameState};
 * kelas ini hanya menambah bahaya di sekitarnya, jadi tidak ada logika gerak yang dobel.
 */
final class Adventure {
    static final int MAX_HP = 3;
    static final long SHIELD_MS = 1500;
    static final long SHIELD_COOLDOWN_MS = 3000;
    static final long SWORD_COOLDOWN_MS = 450;
    static final long INVULNERABLE_MS = 1200;
    static final long MONSTER_GRACE_MS = 2500;
    static final long MONSTER_STUN_MS = 3000;

    enum Event { HURT, BLOCKED, LASER, STORM, MONSTER_DOWN, DEAD }

    final Chapter chapter;
    final Hero hero;
    final GameState game;
    private final PathFinder finder;

    private int hp;
    private int hintsLeft;
    private List<Cell> hintRoute = List.of();
    private boolean damaged;
    private boolean storm;
    private long startedAt;
    private long finishedAt = -1;
    private long shieldUntil;
    private long shieldReadyAt;
    private long swordReadyAt;
    private long swungAt = -1;
    private long hurtAt = -1;
    private int faceDr = 0;
    private int faceDc = 1;
    private final List<Monster> monsters = new ArrayList<>();
    private final List<Turret> turrets = new ArrayList<>();
    private final List<Laser> lasers = new ArrayList<>();

    Adventure(Chapter chapter, Hero hero, PathFinder finder, long now) {
        this.chapter = chapter;
        this.hero = hero;
        this.finder = finder;
        this.game = new GameState(chapter.maze, finder);
        restart(now);
    }

    /** Mulai ulang chapter dari awal (dipakai juga oleh tombol Restart). */
    void restart(long now) {
        game.reset();
        hp = MAX_HP;
        hintsLeft = chapter.hints;
        hintRoute = List.of();
        damaged = false;
        storm = false;
        startedAt = now;
        finishedAt = -1;
        shieldUntil = 0;
        shieldReadyAt = 0;
        swordReadyAt = 0;
        swungAt = -1;
        hurtAt = -1;
        faceDr = 0;
        faceDc = 1;
        monsters.clear();
        for (Cell spawn : chapter.monsterSpawns) monsters.add(new Monster(spawn, now, MONSTER_GRACE_MS));
        turrets.clear();
        for (Chapter.TurretSpec spec : chapter.turrets) turrets.add(new Turret(chapter.maze, spec, now));
        lasers.clear();
    }

    // ---------- status ----------

    int hp() { return hp; }
    int hintsLeft() { return hintsLeft; }
    List<Cell> hintRoute() { return hintRoute; }
    boolean storm() { return storm; }
    boolean damaged() { return damaged; }
    boolean dead() { return hp <= 0; }
    boolean over() { return dead() || game.won(); }
    List<Monster> monsters() { return monsters; }
    List<Turret> turrets() { return turrets; }
    List<Laser> lasers() { return lasers; }
    int faceDr() { return faceDr; }
    int faceDc() { return faceDc; }
    long swungAt() { return swungAt; }
    long hurtAt() { return hurtAt; }

    boolean shielded(long now) { return now < shieldUntil; }
    boolean invulnerable(long now) { return hurtAt >= 0 && now - hurtAt < INVULNERABLE_MS; }
    long shieldEndsAt() { return shieldUntil; }

    /** 0..1, 1 = tameng siap dipakai. */
    float shieldReady(long now) {
        if (now >= shieldReadyAt) return 1;
        return 1 - (shieldReadyAt - now) / (float) (SHIELD_MS + SHIELD_COOLDOWN_MS);
    }

    float swordReady(long now) {
        if (now >= swordReadyAt) return 1;
        return 1 - (swordReadyAt - now) / (float) SWORD_COOLDOWN_MS;
    }

    long timeLeftMs(long now) {
        long end = finishedAt >= 0 ? finishedAt : now;
        return Math.max(0, chapter.timeLimitSec * 1000L - (end - startedAt));
    }

    /**
     * Bintang: badai sudah datang = 1, finish sebelum badai = 2,
     * finish sebelum badai tanpa kena serangan = 3. Belum finish = 0.
     */
    int stars() {
        if (!game.won()) return 0;
        if (storm) return 1;
        return damaged ? 2 : 3;
    }

    // ---------- aksi pemain ----------

    /** Gerak lewat GameState. Hint lama hilang setelah langkah yang sah. */
    boolean move(int dr, int dc, long now) {
        faceDr = dr;
        faceDc = dc;
        if (over()) return false;
        boolean moved = game.move(dr, dc);
        if (moved) {
            hintRoute = List.of();
            if (game.won()) finishedAt = now;
        }
        return moved;
    }

    /**
     * Hint: rute BFS lengkap dari posisi player sekarang sampai exit.
     * Jatah dikurangi hanya kalau rutenya ada. Mengembalikan rute (bisa kosong),
     * atau null kalau jatah hint sudah habis.
     */
    List<Cell> requestHint() {
        if (hintsLeft <= 0) return null;
        List<Cell> route = game.route();
        if (route.size() > 1) {
            hintsLeft--;
            hintRoute = route;
        } else {
            hintRoute = List.of();
        }
        return route;
    }

    boolean raiseShield(long now) {
        if (over() || now < shieldReadyAt) return false;
        shieldUntil = now + SHIELD_MS;
        shieldReadyAt = now + SHIELD_MS + SHIELD_COOLDOWN_MS;
        return true;
    }

    /** Tebas sel di depan (dan sel sendiri). Mengembalikan jumlah monster yang kena. */
    int swing(long now) {
        if (over() || now < swordReadyAt) return -1;
        swordReadyAt = now + SWORD_COOLDOWN_MS;
        swungAt = now;
        Cell front = game.player().offset(faceDr, faceDc);
        int hits = 0;
        for (Monster m : monsters) {
            if (m.stunned(now)) continue;
            if (m.position().equals(front) || m.position().equals(game.player())) {
                m.knockBack(now, MONSTER_STUN_MS);
                hits++;
            }
        }
        return hits;
    }

    // ---------- dunia bergerak ----------

    /** Jalankan satu langkah waktu. Mengembalikan kejadian yang perlu suara/efek. */
    Set<Event> update(long now) {
        Set<Event> events = EnumSet.noneOf(Event.class);
        if (over()) return events;

        if (!storm && timeLeftMs(now) <= 0) {
            storm = true;
            events.add(Event.STORM);
        }

        for (Turret t : turrets) {
            Laser shot = t.tryFire(now);
            if (shot != null) {
                lasers.add(shot);
                events.add(Event.LASER);
            }
        }

        Cell player = game.player();
        for (Laser l : lasers) {
            if (!l.alive()) continue;
            if (l.finished(now)) { l.stop(); continue; }
            if (player.equals(l.cell(now))) {
                l.stop();
                if (shielded(now)) events.add(Event.BLOCKED);
                else hurt(now, events);
            }
        }
        lasers.removeIf(l -> !l.alive());

        long stepMs = storm ? Math.round(chapter.monsterStepMs * 0.8) : chapter.monsterStepMs;
        for (Monster m : monsters) {
            m.step(chapter.maze, finder, player, now, stepMs);
            if (!m.stunned(now) && m.position().equals(player)) {
                m.knockBack(now, MONSTER_STUN_MS);
                if (shielded(now)) events.add(Event.MONSTER_DOWN);
                else hurt(now, events);
            }
        }
        return events;
    }

    private void hurt(long now, Set<Event> events) {
        if (invulnerable(now)) return;
        hp--;
        damaged = true;
        hurtAt = now;
        events.add(hp <= 0 ? Event.DEAD : Event.HURT);
        if (hp <= 0) finishedAt = now;
    }
}
