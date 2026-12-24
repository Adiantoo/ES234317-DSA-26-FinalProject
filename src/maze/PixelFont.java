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

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.util.Map;

/**
 * Font piksel 5x7 buatan sendiri. Setiap huruf digambar kotak per kotak,
 * jadi tampilannya sama di semua laptop tanpa perlu file font tambahan.
 * Teks otomatis dijadikan huruf kapital.
 */
final class PixelFont {
    static final char BULB = '\uE000';
    static final char RESTART = '\uE001';
    static final char PLAY = '\uE002';
    static final char HOME = '\uE003';
    static final char HEART = '\uE004';
    static final char STAR = '\uE005';
    static final char SWORD = '\uE006';
    static final char SHIELD = '\uE007';
    static final char CLOCK = '\uE008';
    static final char LOCK = '\uE009';

    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    private PixelFont() {}

    /** Lebar teks dalam piksel layar untuk skala {@code s} dan jarak antarhuruf {@code tracking}. */
    static float width(String text, float s, float tracking) {
        String t = text.toUpperCase();
        float w = 0;
        for (int i = 0; i < t.length(); i++) {
            w += glyph(t.charAt(i))[0].length() * s;
            if (i < t.length() - 1) w += s + tracking;
        }
        return w;
    }

    static float width(String text, float s) { return width(text, s, 0); }

    static float height(float s) { return 7 * s; }

    /** Gambar teks dengan pojok kiri atas di (x, y). */
    static void draw(Graphics2D g2, String text, float x, float y, float s, Color color, float tracking) {
        g2.setColor(color);
        String t = text.toUpperCase();
        float cx = x;
        Rectangle2D.Float px = new Rectangle2D.Float();
        for (int i = 0; i < t.length(); i++) {
            String[] rows = glyph(t.charAt(i));
            for (int r = 0; r < rows.length; r++) {
                for (int c = 0; c < rows[r].length(); c++) {
                    if (rows[r].charAt(c) == '#') {
                        px.setRect(cx + c * s, y + r * s, s, s);
                        g2.fill(px);
                    }
                }
            }
            cx += rows[0].length() * s + s + tracking;
        }
    }

    static void draw(Graphics2D g2, String text, float x, float y, float s, Color color) {
        draw(g2, text, x, y, s, color, 0);
    }

    /** Versi tebal: teks digambar dua kali dengan geseran setengah piksel. */
    static void drawBold(Graphics2D g2, String text, float x, float y, float s, Color color, float tracking) {
        draw(g2, text, x, y, s, color, tracking);
        draw(g2, text, x + s * 0.5f, y, s, color, tracking);
    }

    private static String[] glyph(char c) {
        String[] rows = GLYPHS.get(c);
        return rows != null ? rows : GLYPHS.get('?');
    }

    private static void g(char c, String... rows) { GLYPHS.put(c, rows); }

    static {
        g('A', ".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
        g('B', "####.", "#...#", "#...#", "####.", "#...#", "#...#", "####.");
        g('C', ".###.", "#...#", "#....", "#....", "#....", "#...#", ".###.");
        g('D', "####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####.");
        g('E', "#####", "#....", "#....", "####.", "#....", "#....", "#####");
        g('F', "#####", "#....", "#....", "####.", "#....", "#....", "#....");
        g('G', ".###.", "#...#", "#....", "#.###", "#...#", "#...#", ".####");
        g('H', "#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#");
        g('I', "###", ".#.", ".#.", ".#.", ".#.", ".#.", "###");
        g('J', "..###", "...#.", "...#.", "...#.", "#..#.", "#..#.", ".##..");
        g('K', "#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#");
        g('L', "#....", "#....", "#....", "#....", "#....", "#....", "#####");
        g('M', "#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#");
        g('N', "#...#", "#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#");
        g('O', ".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
        g('P', "####.", "#...#", "#...#", "####.", "#....", "#....", "#....");
        g('Q', ".###.", "#...#", "#...#", "#...#", "#.#.#", "#..#.", ".##.#");
        g('R', "####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#");
        g('S', ".####", "#....", "#....", ".###.", "....#", "....#", "####.");
        g('T', "#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#..");
        g('U', "#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.");
        g('V', "#...#", "#...#", "#...#", "#...#", "#...#", ".#.#.", "..#..");
        g('W', "#...#", "#...#", "#...#", "#.#.#", "#.#.#", "#.#.#", ".#.#.");
        g('X', "#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#");
        g('Y', "#...#", "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#..");
        g('Z', "#####", "....#", "...#.", "..#..", ".#...", "#....", "#####");
        g('0', ".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###.");
        g('1', ".#.", "##.", ".#.", ".#.", ".#.", ".#.", "###");
        g('2', ".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####");
        g('3', "####.", "....#", "....#", ".###.", "....#", "....#", "####.");
        g('4', "...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#.");
        g('5', "#####", "#....", "####.", "....#", "....#", "#...#", ".###.");
        g('6', "..##.", ".#...", "#....", "####.", "#...#", "#...#", ".###.");
        g('7', "#####", "....#", "...#.", "..#..", ".#...", ".#...", ".#...");
        g('8', ".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###.");
        g('9', ".###.", "#...#", "#...#", ".####", "....#", "...#.", ".##..");
        g(' ', "...", "...", "...", "...", "...", "...", "...");
        g('.', ".", ".", ".", ".", ".", ".", "#");
        g(',', "..", "..", "..", "..", "..", ".#", "#.");
        g(':', ".", ".", "#", ".", ".", "#", ".");
        g('!', "#", "#", "#", "#", "#", ".", "#");
        g('?', ".###.", "#...#", "....#", "...#.", "..#..", ".....", "..#..");
        g('+', ".....", "..#..", "..#..", "#####", "..#..", "..#..", ".....");
        g('-', ".....", ".....", ".....", "#####", ".....", ".....", ".....");
        g('#', ".#.#.", ".#.#.", "#####", ".#.#.", "#####", ".#.#.", ".#.#.");
        g('\u00B7', ".", ".", ".", "#", ".", ".", ".");
        g('\'', "#", "#", ".", ".", ".", ".", ".");
        g('/', "....#", "...#.", "...#.", "..#..", ".#...", ".#...", "#....");
        g('(', ".#", "#.", "#.", "#.", "#.", "#.", ".#");
        g(')', "#.", ".#", ".#", ".#", ".#", ".#", "#.");
        g('|', "#", "#", "#", "#", "#", "#", "#");
        g('\u2191', "..#..", ".###.", "#.#.#", "..#..", "..#..", "..#..", "..#..");
        g('\u2193', "..#..", "..#..", "..#..", "..#..", "#.#.#", ".###.", "..#..");
        g('\u2190', ".......", "..#....", ".#.....", "#######", ".#.....", "..#....", ".......");
        g('\u2192', ".......", "....#..", ".....#.", "#######", ".....#.", "....#..", ".......");
        g(BULB, ".###.", "#...#", "#...#", "#...#", ".#.#.", ".###.", ".###.");
        g(PLAY, "#....", "##...", "###..", "####.", "###..", "##...", "#....");
        g(HOME, "...#...", "..###..", ".#####.", "#######", ".#...#.", ".#.#.#.", ".#####.");
        g(HEART, ".##.##.", "#######", "#######", "#######", ".#####.", "..###..", "...#...");
        g(STAR, "...#...", "..###..", "#######", ".#####.", "..###..", ".##.##.", ".#...#.");
        g(SWORD, "..#..", "..#..", "..#..", "..#..", "#####", "..#..", "..#..");
        g(SHIELD, "#####", "#...#", "#.#.#", "#.#.#", "#...#", ".#.#.", "..#..");
        g(CLOCK, "..###..", ".#...#.", "#..#..#", "#..##.#", "#.....#", ".#...#.", "..###..");
        g(LOCK, ".###.", "#...#", "#...#", "#####", "##.##", "##.##", "#####");
        g(RESTART, "..###.#", ".#...##", "#...###", "#......", "#.....#", ".#...#.", "..###..");
    }
}