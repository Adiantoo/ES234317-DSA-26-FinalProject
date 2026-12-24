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
import java.util.List;
import java.util.Map;

/**
 * Karakter yang bisa dipilih pemain. Setiap karakter punya warna sprite sendiri,
 * tujuan finish sendiri (menara, mercusuar, atau inti server), cerita pembuka
 * tiap chapter, dan ending.
 */
final class Hero {
    /** Benda di kotak finish yang harus dinyalakan karakter. */
    enum Goal { TOWER, LIGHTHOUSE, CORE }

    final String name;
    final String role;
    /** Warna sprite: K = topi & garis, C = kacamata, S = kulit, P = baju. */
    final Map<Character, Color> palette;
    final Goal goal;
    /** Nama tujuan untuk teks di game, misal "radio tower". */
    final String goalName;
    /** Label pendek di kotak finish. */
    final String goalLabel;
    final String motive;
    final List<String> chapterStories;
    final String ending;

    private Hero(String name, String role, Map<Character, Color> palette, Goal goal, String goalName,
                 String goalLabel, String motive, List<String> chapterStories, String ending) {
        this.name = name;
        this.role = role;
        this.palette = palette;
        this.goal = goal;
        this.goalName = goalName;
        this.goalLabel = goalLabel;
        this.motive = motive;
        this.chapterStories = chapterStories;
        this.ending = ending;
    }

    /** Cerita pembuka untuk chapter ke-{@code index} (mulai dari 0). */
    String story(int index) {
        return chapterStories.get(Math.min(index, chapterStories.size() - 1));
    }

    static final List<Hero> ALL = List.of(
        new Hero("Nova", "Kurir Neon",
            Map.of('K', new Color(0x15131B), 'C', new Color(0x68E0F8),
                   'S', new Color(0xF1C38E), 'P', new Color(0xEF5B7E)),
            Goal.TOWER, "radio tower", "Tower",
            "Nova membawa chip memori berisi lagu terakhir neneknya. Lagu itu harus dipancarkan lewat "
                + "tiga menara siaran sampai terdengar ke seluruh kota sebelum badai data menghapusnya.",
            List.of(
                "Menara siaran pertama ada di balik Gerbang Neon, tapi robot penjaga menembakkan laser "
                    + "ke siapa pun yang lewat. Angkat tameng, terobos gerbang, lalu nyalakan antenanya!",
                "Lagu nenek baru terdengar sampai pinggir kota. Menara kedua ada di tengah Hutan Sirkuit, "
                    + "tempat Glitch mengikuti jejak langkah. Kalau terpojok, tebas dengan pedang!",
                "Tinggal Menara Siaran utama di Inti Badai. Dua Glitch berjaga dan badai mulai berputar. "
                    + "Nyalakan menara terakhir supaya lagu nenek terdengar ke seluruh kota."),
            "Nova menancapkan chip di Menara Siaran utama. Lagu neneknya terdengar ke seluruh kota, "
                + "dan lampu-lampu neon menyala lagi satu per satu."),
        new Hero("Bima", "Penjaga Lampu",
            Map.of('K', new Color(0x1E3A2B), 'C', new Color(0xF2A444),
                   'S', new Color(0xC68A5A), 'P', new Color(0x5EC2DA)),
            Goal.LIGHTHOUSE, "lighthouse", "Light",
            "Lampu kota padam dan warga takut keluar rumah. Bima, penjaga lampu tua, harus membawa "
                + "api terakhir dari lenteranya untuk menyalakan lagi tiga mercusuar kota.",
            List.of(
                "Mercusuar pertama berdiri di balik Gerbang Neon. Robot penjaga mengira Bima penyusup. "
                    + "Tamengnya sudah berkarat, tapi masih kuat menahan laser. Nyalakan lampunya!",
                "Glitch tertarik pada cahaya lentera dan terus mengejar. Mercusuar kedua ada di ujung "
                    + "Hutan Sirkuit. Genggam pedang pusaka penjaga lampu, dan tebas kalau terpojok!",
                "Angin badai hampir memadamkan api terakhir. Mercusuar utama sudah kelihatan dari sini. "
                    + "Satu labirin lagi, Bima."),
            "Api lentera menyalakan mercusuar utama. Cahayanya menyapu kota, "
                + "dan warga keluar rumah sambil bersorak memanggil nama Bima."),
        new Hero("Luna", "Peretas Muda",
            Map.of('K', new Color(0x3A2466), 'C', new Color(0xEF5B7E),
                   'S', new Color(0xF1C38E), 'P', new Color(0x68E0F8)),
            Goal.CORE, "server core", "Core",
            "Robot penjaga kota diretas sampai menyerang warga. Luna, peretas muda, membawa kode "
                + "pemulih yang harus dipasang di tiga inti server sampai virusnya hilang.",
            List.of(
                "Luna mengenali kode di mata merah robot penjaga: virus yang sama dengan laptopnya dulu. "
                    + "Inti server pertama ada di balik Gerbang Neon. Pasang kode pemulihnya di sana!",
                "Virus itu membelah diri jadi Glitch. Semakin dekat Luna ke inti server kedua di Hutan "
                    + "Sirkuit, semakin pintar Glitch menebak langkahnya.",
                "Inti server utama ada di balik badai. Dua Glitch dan empat robot berjaga. "
                    + "Kode pemulih terakhir sudah siap di tangan Luna."),
            "Luna memasang kode pemulih di inti server utama. Mata robot berubah dari merah jadi biru, "
                + "dan mereka kembali menjaga kota dengan tenang.")
    );
}
