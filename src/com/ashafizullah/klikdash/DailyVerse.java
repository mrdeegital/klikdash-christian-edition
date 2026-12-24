package com.ashafizullah.klikdash;

import java.util.Calendar;

/**
 * Ayat Alkitab harian pilihan (offline, Indonesia Terjemahan Baru & English World English Bible Public Domain),
 * difokuskan pada penyertaan perjalanan, damai sejahtera, ucapan syukur, dan pengharapan.
 */
final class DailyVerse {
    static final class Verse {
        final String ref;
        final String text;
        final int book;
        final int chapter;
        final int verse;

        Verse(String ref, String text, int book, int chapter, int verse) {
            this.ref = ref;
            this.text = text;
            this.book = book;
            this.chapter = chapter;
            this.verse = verse;
        }
    }

    private static final Verse[] ID = {
            v("Mazmur 121:7-8", "TUHAN akan menjaga engkau terhadap segala kecelakaan; Ia akan menjaga nyawamu. TUHAN akan menjaga keluar masukmu, dari sekarang sampai selama-lamanya.", 19, 121, 7),
            v("Mazmur 23:1", "TUHAN adalah gembalaku, takkan kekurangan aku.", 19, 23, 1),
            v("Amsal 3:5-6", "Percayalah kepada TUHAN dengan segenap hatimu, dan janganlah bersandar kepada pengertianmu sendiri. Akuilah Dia dalam segala lakumu, maka Ia akan meluruskan jalanmu.", 20, 3, 5),
            v("Filipi 4:13", "Segala perkara dapat kutanggung di dalam Dia yang memberi kekuatan kepadaku.", 50, 4, 13),
            v("Yohanes 14:6", "Kata Yesus kepadanya: \"Akulah jalan dan kebenaran dan hidup. Tidak ada seorang pun yang datang kepada Bapa, kalau tidak melalui Aku.\"", 43, 14, 6),
            v("Yesaya 41:10", "Janganlah takut, sebab Aku menyertai engkau, janganlah bimbang, sebab Aku ini Allahmu; Aku akan meneguhkan, bahkan akan menolong engkau.", 23, 41, 10),
            v("Roma 8:28", "Kita tahu sekarang, bahwa Allah turut bekerja dalam segala sesuatu untuk mendatangkan kebaikan bagi mereka yang mengasihi Dia.", 45, 8, 28),
            v("Yosua 1:9", "Kuatkan dan teguhkanlah hatimu! Janganlah kecut dan tawar hati, sebab TUHAN, Allahmu, menyertai engkau, ke mana pun engkau pergi.", 6, 1, 9),
            v("Matius 11:28", "Marilah kepada-Ku, semua yang letih lesu dan berbeban berat, Aku akan memberi kelegaan kepadamu.", 40, 11, 28),
            v("Filipi 4:6-7", "Janganlah hendaknya kamu kuatir tentang apa pun juga, tetapi nyatakanlah dalam segala hal keinginanmu kepada Allah dalam doa dan permohonan dengan ucapan syukur.", 50, 4, 6),
            v("Mazmur 91:1-2", "Orang yang duduk dalam lindungan Yang Mahatinggi dan bermalam dalam naungan Yang Mahakuasa akan berkata kepada TUHAN: \"Tempat perlindunganku dan kubu pertahananku, Allahku, yang kupercayai.\"", 19, 91, 1),
            v("Yohanes 3:16", "Karena begitu besar kasih Allah akan dunia ini, sehingga Ia telah mengaruniakan Anak-Nya yang tunggal, supaya setiap orang yang percaya kepada-Nya tidak binasa, melainkan beroleh hidup yang kekal.", 43, 3, 16),
            v("1 Tesalonika 5:16-18", "Bersukacitalah senantiasa. Tetaplah berdoa. Mengucap syukurlah dalam segala hal, sebab itulah yang dikehendaki Allah di dalam Kristus Yesus bagi kamu.", 52, 5, 16),
            v("Yesaya 40:31", "Tetapi orang-orang yang menanti-nantikan TUHAN mendapat kekuatan baru: mereka seumpama rajawali yang naik terbang dengan kekuatan sayapnya.", 23, 40, 31),
            v("Kolose 3:17", "Dan segala sesuatu yang kamu lakukan dengan perkataan atau perbuatan, lakukanlah semuanya itu dalam nama Tuhan Yesus, sambil mengucap syukur oleh Dia kepada Allah, Bapa kita.", 51, 3, 17),
            v("Mazmur 118:24", "Inilah hari yang dijadikan TUHAN, marilah kita bersorak-sorak dan bersukacita karenanya!", 19, 118, 24),
            v("2 Korintus 5:7", "Sebab hidup kami ini adalah hidup karena percaya, bukan karena melihat.", 47, 5, 7),
            v("Mazmur 46:2", "Allah itu bagi kita tempat perlindungan dan kekuatan, sebagai penolong dalam kesesakan sangat terbukti.", 19, 46, 2),
            v("Yakobus 1:5", "Tetapi apabila di antara kamu ada yang kekurangan hikmat, hendaklah ia memintakannya kepada Allah, yang memberikan kepada semua orang dengan murah hati dan dengan tidak membangkit-bangkit.", 59, 1, 5),
            v("Roma 15:13", "Semoga Allah, sumber pengharapan, memenuhi kamu dengan segala sukacita dan damai sejahtera dalam iman kamu.", 45, 15, 13),
            v("1 Korintus 13:13", "Demikianlah tinggal ketiga hal ini, yaitu iman, pengharapan dan kasih, dan yang paling besar di antaranya ialah kasih.", 46, 13, 13),
            v("Matius 6:33", "Tetapi carilah dahulu Kerajaan Allah dan kebenarannya, maka semuanya itu akan ditambahkan kepadamu.", 40, 6, 33),
            v("Yohanes 16:33", "Dalam dunia kamu menderita penganiayaan, tetapi kuatkanlah hatimu, Aku telah mengalahkan dunia.", 43, 16, 33),
            v("1 Petrus 5:7", "Serahkanlah segala kekuatiranmu kepada-Nya, sebab Ia yang memelihara kamu.", 60, 5, 7),
            v("Mazmur 37:5", "Serahkanlah hidupmu kepada TUHAN dan percayalah kepada-Nya, dan Ia akan bertindak.", 19, 37, 5),
            v("2 Timotius 1:7", "Sebab Allah memberikan kepada kita bukan roh ketakutan, melainkan roh yang membangkitkan kekuatan, kasih dan ketertiban.", 55, 1, 7),
            v("Roma 12:12", "Bersukacitalah dalam pengharapan, sabarlah dalam kesesakan, dan bertekunlah dalam doa!", 45, 12, 12),
            v("Galatia 5:22-23", "Tetapi buah Roh ialah: kasih, sukacita, damai sejahtera, kesabaran, kemurahan, kebaikan, kesetiaan, kelemahlembutan, penguasaan diri.", 48, 5, 22),
            v("Efesus 6:10", "Akhirnya, hendaklah kamu kuat di dalam Tuhan, di dalam kekuatan kuasa-Nya.", 49, 6, 10),
            v("Kolose 3:23", "Apa pun juga yang kamu perbuat, perbuatlah dengan segenap hatimu seperti untuk Tuhan dan bukan untuk manusia.", 51, 3, 23),
            v("Mazmur 119:105", "Firman-Mu itu pelita bagi kakiku dan terang bagi jalanku.", 19, 119, 105),
    };

    private static final Verse[] EN = {
            v("Psalm 121:7-8", "Yahweh will keep you from all evil. He will keep your soul. Yahweh will keep your going out and your coming in, from this time forward, and forever more.", 19, 121, 7),
            v("Psalm 23:1", "Yahweh is my shepherd; I shall lack nothing.", 19, 23, 1),
            v("Proverbs 3:5-6", "Trust in Yahweh with all your heart, and don’t lean on your own understanding. In all your ways acknowledge him, and he will make your paths straight.", 20, 3, 5),
            v("Philippians 4:13", "I can do all things through Christ, who strengthens me.", 50, 4, 13),
            v("John 14:6", "Jesus said to him, \"I am the way, the truth, and the life. No one comes to the Father, except through me.\"", 43, 14, 6),
            v("Isaiah 41:10", "Don’t you be afraid, for I am with you. Don’t be dismayed, for I am your God. I will strengthen you. Yes, I will help you.", 23, 41, 10),
            v("Romans 8:28", "We know that all things work together for good for those who love God, for those who are called according to his purpose.", 45, 8, 28),
            v("Joshua 1:9", "Be strong and courageous. Don’t be afraid. Don’t be dismayed, for Yahweh your God is with you wherever you go.", 6, 1, 9),
            v("Matthew 11:28", "Come to me, all you who labor and are heavily burdened, and I will give you rest.", 40, 11, 28),
            v("Philippians 4:6-7", "In nothing be anxious, but in everything, by prayer and petition with thanksgiving, let your requests be made known to God.", 50, 4, 6),
            v("Psalm 91:1-2", "He who dwells in the secret place of the Most High will rest in the shadow of the Almighty. I will say of Yahweh, \"He is my refuge and my fortress; my God, in whom I trust.\"", 19, 91, 1),
            v("John 3:16", "For God so loved the world, that he gave his only born Son, that whoever believes in him should not perish, but have eternal life.", 43, 3, 16),
            v("1 Thessalonians 5:16-18", "Always rejoice. Pray without ceasing. In everything give thanks, for this is the will of God in Christ Jesus toward you.", 52, 5, 16),
            v("Isaiah 40:31", "But those who wait for Yahweh will renew their strength. They will mount up with wings like eagles.", 23, 40, 31),
            v("Colossians 3:17", "Whatever you do, in word or in deed, do all in the name of the Lord Jesus, giving thanks to God the Father through him.", 51, 3, 17),
            v("Psalm 118:24", "This is the day that Yahweh has made. We will rejoice and be glad in it!", 19, 118, 24),
            v("2 Corinthians 5:7", "For we walk by faith, not by sight.", 47, 5, 7),
            v("Psalm 46:1", "God is our refuge and strength, a very present help in trouble.", 19, 46, 1),
            v("James 1:5", "But if any of you lacks wisdom, let him ask of God, who gives to all liberally and without reproach, and it will be given to him.", 59, 1, 5),
            v("Romans 15:13", "Now may the God of hope fill you with all joy and peace in believing, that you may abound in hope in the power of the Holy Spirit.", 45, 15, 13),
            v("1 Corinthians 13:13", "But now faith, hope, and love remain—these three. The greatest of these is love.", 46, 13, 13),
            v("Matthew 6:33", "But seek first God’s Kingdom and his righteousness; and all these things will be given to you as well.", 40, 6, 33),
            v("John 16:33", "In the world you have trouble; but cheer up! I have overcome the world.", 43, 16, 33),
            v("1 Peter 5:7", "Casting all your worries on him, because he cares for you.", 60, 5, 7),
            v("Psalm 37:5", "Commit your way to Yahweh. Trust also in him, and he will do this.", 19, 37, 5),
            v("2 Timothy 1:7", "For God didn’t give us a spirit of fear, but of power, love, and self-control.", 55, 1, 7),
            v("Romans 12:12", "Rejoicing in hope, enduring in troubles, continuing steadfastly in prayer.", 45, 12, 12),
            v("Galatians 5:22-23", "But the fruit of the Spirit is love, joy, peace, patience, kindness, goodness, faith, gentleness, and self-control.", 48, 5, 22),
            v("Ephesians 6:10", "Finally, be strong in the Lord and in the strength of his might.", 49, 6, 10),
            v("Colossians 3:23", "And whatever you do, work heartily, as for the Lord and not for men.", 51, 3, 23),
            v("Psalm 119:105", "Your word is a lamp to my feet, and a light for my path.", 19, 119, 105),
    };

    private static Verse v(String ref, String text, int book, int chapter, int verse) {
        return new Verse(ref, text, book, chapter, verse);
    }

    private DailyVerse() { }

    static int count() { return ID.length; }

    static Verse today(boolean en) {
        int doy = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        return at(Math.max(0, doy - 1), en);
    }

    static Verse at(int index, boolean en) {
        Verse[] list = en ? EN : ID;
        return list[Math.floorMod(index, list.length)];
    }
}
