package com.example.e_campus

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

// =====================================================================
// SAHTE (MOCK) VERİLER — Backend yok, tüm ekranlar buradan okur
// =====================================================================

data class MockClub(
    val id: Int,
    val name: String,
    val tag: String,
    val imageUrl: String,
    val members: Int,
    val bio: String = "Yeditepe Üniversitesi resmi topluluğu. Etkinlikler, atölyeler ve projeler için bize katılın!",
    val followers: Int = 1250,
    val coverUrl: String = "https://picsum.photos/seed/club-cover/600/400"
)

data class MockStory(
    val id: Int,
    val authorName: String,
    val authorAvatar: String,
    val storyImage: String,
    val timeAgo: String,
    val caption: String = "",
    val isCommunity: Boolean = true,
    val clubId: Int? = null
)

enum class PostPrivacy(val label: String, val badgeText: String, val description: String) {
    EVERYONE("Herkes", "🌐 Herkes", "Tüm kampüs ve kullanıcılar görebilir"),
    FOLLOWERS("Sadece Takip Edenler", "👥 Takipçiler", "Yalnızca seni takip edenler görebilir"),
    EXCEPT_USERS("Şu Kişiler Hariç Herkes", "🚫 Bazı Kişiler Hariç", "Seçtiğin kişiler haricinde herkes görebilir"),
    ONLY_ME("Gizli (Sadece Ben)", "🔒 Sadece Ben", "Yalnızca sen görebilirsin")
}

data class MockPost(
    val id: Int,
    val club: MockClub,
    val title: String,
    val description: String,
    val date: String,
    val imageUrl: String,
    val likes: Int = 340,
    val comments: Int = 42,
    val privacy: PostPrivacy = PostPrivacy.EVERYONE,
    val excludedUserNames: List<String> = emptyList(),
    val authorName: String = "Furkan Suncul",
    val authorUsername: String = "@furkanylmz",
    val authorAvatar: String = "",
    val isClubPost: Boolean = false,
    val timestamp: Long = 0L,
    val isAnonymous: Boolean = false,
    val anonymousName: String = ""
)

fun parseDateToTimestamp(dateStr: String): Long {
    val clean = dateStr.trim().lowercase(Locale.getDefault())
    val now = System.currentTimeMillis()
    val hourMs = 3600_000L
    val dayMs = 24 * hourMs

    return when {
        clean.contains("şimdi") || clean.contains("az önce") || clean.contains("yeni") -> now
        clean.contains("bugün") -> now - 2 * hourMs
        clean.contains("dk önce") -> {
            val mins = clean.filter { it.isDigit() }.toLongOrNull() ?: 5L
            now - mins * 60_000L
        }
        clean.contains("saat önce") -> {
            val hours = clean.filter { it.isDigit() }.toLongOrNull() ?: 1L
            now - hours * hourMs
        }
        clean.startsWith("dün") -> {
            if (clean.contains(":")) {
                val parts = clean.split(" ").lastOrNull()?.split(":")
                val h = parts?.getOrNull(0)?.toIntOrNull() ?: 12
                val m = parts?.getOrNull(1)?.toIntOrNull() ?: 0
                now - dayMs + (h * hourMs + m * 60_000L) - 12 * hourMs
            } else {
                now - dayMs
            }
        }
        clean.contains("2 gün önce") -> now - 2 * dayMs
        clean.contains("3 gün önce") -> now - 3 * dayMs
        clean.contains("4 gün önce") -> now - 4 * dayMs
        clean.contains("5 gün önce") -> now - 5 * dayMs
        clean.contains("gün önce") -> {
            val days = clean.filter { it.isDigit() }.toLongOrNull() ?: 2L
            now - days * dayMs
        }
        clean.contains("hafta önce") -> {
            val weeks = clean.filter { it.isDigit() }.toLongOrNull() ?: 1L
            now - weeks * 7 * dayMs
        }
        clean.contains("4 kas") -> now - 20 * hourMs
        clean.contains("3 kas") -> now - 44 * hourMs
        clean.contains("2 kas") -> now - 68 * hourMs
        clean.contains("1 kas") -> now - 92 * hourMs
        clean.contains("29 eki") -> now - 7 * dayMs
        clean.contains("26 eki") -> now - 10 * dayMs
        clean.contains("20 eki") -> now - 16 * dayMs
        clean.contains("12 eki") -> now - 24 * dayMs
        else -> 0L
    }
}

data class MockUnfollowedPost(
    val id: Int,
    val authorName: String,
    val authorTag: String,
    val avatarUrl: String,
    val imageUrl: String,
    val title: String,
    val description: String,
    val likes: Int,
    val comments: Int,
    val isClub: Boolean = false,
    val clubId: Int? = null
)

data class MockNotification(
    val avatarUrl: String,
    val text: String,
    val time: String,
    val unread: Boolean,
    val targetPostId: String? = null,
    val targetCommentId: String? = null
)

data class MockUser(
    val name: String,
    val username: String,
    val bio: String,
    val avatarUrl: String,
    val coverUrl: String,
    val postCount: Int,
    val followerCount: Int,
    val clubCount: Int
)

private fun postImage(seed: String) = "https://picsum.photos/seed/$seed/600/400"
private fun clubImage(seed: String) = "https://picsum.photos/seed/$seed/200/200"
private fun avatar(n: Int) = "https://i.pravatar.cc/150?img=$n"

val mockClubs = listOf(
    MockClub(
        1, "Fotoğrafçılık Kulübü", "#FotoKulüp", clubImage("club-foto"), 214,
        bio = "Yeditepe Fotoğrafçılık Kulübü 📸 Karanlık oda, sokak fotoğrafçılığı, sergiler ve haftalık fotoğraf yürüyüşleri.",
        followers = 1420,
        coverUrl = postImage("cover-foto")
    ),
    MockClub(
        2, "Yazılım Topluluğu", "#YazılımTop", clubImage("club-yazilim"), 386,
        bio = "Kod yazan, üreten ve paylaşan Yeditepeliler! Android, AI, Web ve GameDev atölyeleri 💻🚀",
        followers = 2890,
        coverUrl = postImage("cover-yazilim")
    ),
    MockClub(
        3, "Müzik Kulübü", "#MüzikKulübü", clubImage("club-muzik"), 172,
        bio = "Kampüsün melodisi 🎸 Akustik geceler, orkestra provaları ve bahar festivali sahnesi.",
        followers = 1950,
        coverUrl = postImage("cover-muzik")
    ),
    MockClub(
        4, "Tiyatro Kulübü", "#Tiyatro", clubImage("club-tiyatro"), 98,
        bio = "Perde hiç kapanmasın! Doğaçlama, klasik oyunlar ve oyunculuk eğitimleri 🎭",
        followers = 870,
        coverUrl = postImage("cover-tiyatro")
    ),
    MockClub(
        5, "Satranç Kulübü", "#Satranç", clubImage("club-satranc"), 76,
        bio = "Strateji, hamle ve zekâ ♟️ Haftalık turnuvalar ve üniversiteler arası lig maçları.",
        followers = 620,
        coverUrl = postImage("cover-satranc")
    ),
    MockClub(
        6, "Doğa Sporları Kulübü", "#DoğaSporları", clubImage("club-doga"), 251,
        bio = "Doğada nefes alıyoruz 🌲 Trekking, kamp, kaya tırmanışı ve rafting etkinlikleri.",
        followers = 2340,
        coverUrl = postImage("cover-doga")
    ),
    MockClub(
        7, "Girişimcilik Kulübü", "#Girişimcilik", clubImage("club-girisim"), 189,
        bio = "Fikirleri girişime dönüştüren ekosistem 💡 Startup mentorlukları, hackathonlar ve yatırımcı buluşmaları.",
        followers = 1580,
        coverUrl = postImage("cover-girisim")
    ),
    MockClub(
        8, "Sinema Kulübü", "#Sinema", clubImage("club-sinema"), 143,
        bio = "Kült filmler, yönetmen söyleşileri ve kısa film atölyeleri 🎬",
        followers = 1120,
        coverUrl = postImage("cover-sinema")
    ),
    MockClub(
        9, "Dans Kulübü", "#Dans", clubImage("club-dans"), 121,
        bio = "Ritmi yakala! Salsa, bachata, hip-hop ve modern dans eğitimleri 💃🕺",
        followers = 1430,
        coverUrl = postImage("cover-dans")
    ),
    MockClub(
        10, "Münazara Kulübü", "#Münazara", clubImage("club-munazara"), 67,
        bio = "Fikirlerin çarpıştığı yer 🗣️ Parlamanter münazara turnuvaları ve hitabet seminerleri.",
        followers = 540,
        coverUrl = postImage("cover-munazara")
    ),
    MockClub(
        11, "Sportify", "#Sportify", clubImage("club-sportify"), 310,
        bio = "Yeditepe spor ve sağlıklı yaşam topluluğu 🏀⚽ Turnuvalar, koşu grupları, fitness ve antrenmanlar.",
        followers = 1820,
        coverUrl = postImage("cover-sportify")
    ),
    MockClub(
        12, "yugdaclub", "#yugdaclub", clubImage("club-yugda"), 195,
        bio = "Yeditepe Game Developers & Art Club 🎮 Oyun geliştirme, 3D modelleme ve game jamler.",
        followers = 1450,
        coverUrl = postImage("cover-yugda")
    ),
    MockClub(
        13, "VCD 471", "#VCD471", clubImage("club-vcd471"), 90,
        bio = "Official course support & discussion community for Yeditepe VCD 471 Students. Share notes and discuss about works.",
        followers = 540,
        coverUrl = postImage("cover-vcd471")
    )
)

private fun club(id: Int) = mockClubs.first { it.id == id }

val mockPosts = listOf(
    MockPost(25, club(13), "VCD 471 Final Projesi Teslim Detayları & Jüri Takvimi 🎨", "Merhaba arkadaşlar, final teslimleri için portfolyo sunum şablonu Resources kısmına yüklendi. Jüri değerlendirmesi Cuma 10:00'da başlayacak.", "Bugün", postImage("vcd471-final")),
    MockPost(26, club(13), "Haftalık Ders Notları ve Okuma Listesi Paylaşımı 📚", "Bu haftaki tipografi ve görsel algı dersinin özet notlarını aşağıda paylaşıyorum. Eksik kalan kısımları yorumlara ekleyebilirsiniz!", "Dün", ""),
    MockPost(27, club(12), "Yeditepe Game Jam 48 Saatlik Maraton Başlıyor! 🎮🕹️", "Takımını kur, temayı öğren ve 48 saat içinde oyununu geliştir! Unity, Unreal ve Godot geliştiricileri ile 2D/3D sanatçıları bekliyoruz.", "Bugün", postImage("game-jam-48")),
    MockPost(28, club(12), "Blender ile Low-Poly Karakter Modelleme Atölyesi 👾", "Perşembe akşamı Discord ve B-102 laboratuvarında sıfırdan oyun içi karakter modelleme ve rigleme üzerine çalışacağız.", "Dün", ""),
    MockPost(29, club(11), "Kampüs İçi 3x3 Basketbol Turnuvası Kayıtları Açıldı 🏀🏆", "Takımını kur ve turnuvaya katıl! Maçlar önümüzdeki hafta açık basketbol sahasında başlıyor.", "Bugün", postImage("sportify-3x3")),
    MockPost(30, club(11), "Sabah Koşusu & Fonksiyonel Antrenman Buluşması 🏃‍♂️⚡", "Her Çarşamba ve Cuma sabah 08:00'de stadyum pistinde buluşuyoruz. Tüm seviyeler katılabilir!", "Dün", ""),
    MockPost(1, club(1), "Sonbahar Fotoğraf Yürüyüşü", "Bu cumartesi Kadıköy sahilinde gün batımı çekimi yapıyoruz. Tripodunu unutma!", "4 Kas 2026", postImage("foto-yuruyus")),
    MockPost(2, club(2), "Kotlin & Jetpack Compose Atölyesi", "Sıfırdan Android uygulaması geliştiriyoruz. Laptopunla B-204'e gel.", "4 Kas 2026", postImage("kotlin-atolye")),
    MockPost(3, club(3), "Akustik Gece 🎸", "Kampüs kafede canlı akustik performanslar. Sahne almak isteyenler DM atsın.", "3 Kas 2026", postImage("akustik-gece")),
    MockPost(4, club(4), "Hamlet Seçmeleri Başladı", "Yeni dönem oyunumuz Hamlet için oyuncu seçmeleri Kültür Merkezi'nde.", "3 Kas 2026", postImage("hamlet-secme")),
    MockPost(5, club(5), "Kampüs Satranç Turnuvası", "İsviçre sistemi, 7 tur. Kazanana Yeditepe kupası ve sürpriz ödüller!", "3 Kas 2026", postImage("satranc-turnuva")),
    MockPost(6, club(6), "Belgrad Ormanı Doğa Yürüyüşü", "Pazar sabahı 08:00'de kampüsten servisle çıkıyoruz. Kontenjan 40 kişi.", "2 Kas 2026", postImage("belgrad-orman")),
    MockPost(7, club(7), "Startup Pitch Günü", "Fikrini 5 dakikada yatırımcılara anlat. Başvurular 10 Kasım'a kadar açık.", "2 Kas 2026", postImage("pitch-gunu")),
    MockPost(8, club(8), "Kurosawa Haftası", "Her akşam 19:00'da bir Kurosawa klasiği ve film sonrası sohbet.", "2 Kas 2026", postImage("kurosawa-hafta")),
    MockPost(9, club(9), "Salsa Başlangıç Dersleri", "Partner gerekmez! Her salı ve perşembe spor salonunda.", "1 Kas 2026", postImage("salsa-ders")),
    MockPost(10, club(10), "Münazara Ligi 1. Tur", "Bu haftanın önergesi: \"Yapay zekâ sanatçıların yerini alacak.\"", "1 Kas 2026", postImage("munazara-lig")),
    MockPost(11, club(1), "Portre Çekim Teknikleri", "Doğal ışıkla portre çekimi üzerine mini workshop. Ekipman kulüpten.", "31 Eki 2026", postImage("portre-teknik")),
    MockPost(12, club(2), "Hackathon 48 Saat", "Takımını kur, kampüs sorunlarına çözüm üret. Ödül havuzu 50.000₺!", "31 Eki 2026", postImage("hackathon-48")),
    MockPost(13, club(3), "Kampüs Korosu Provaları", "Yılsonu konseri için prova takvimi açıklandı. Tüm sesler aranıyor.", "30 Eki 2026", postImage("koro-prova")),
    MockPost(14, club(6), "Kaya Tırmanışı Eğitimi", "Başlangıç seviyesi duvar tırmanışı eğitimi, ekipman bizden.", "30 Eki 2026", postImage("kaya-tirmanis")),
    MockPost(15, club(7), "Girişimci Söyleşisi", "Kurucusu Yeditepe mezunu olan bir unicorn'un hikâyesini dinliyoruz.", "29 Eki 2026", postImage("girisimci-soylesi")),
    MockPost(16, club(4), "Doğaçlama Tiyatro Atölyesi", "Sahne korkunu yen! Her çarşamba 17:00'de serbest katılım.", "29 Eki 2026", postImage("dogaclama")),
    MockPost(17, club(8), "Kısa Film Yarışması", "3 dakikalık kısa filmini gönder, en iyisi kampüs festivalinde gösterilsin.", "28 Eki 2026", postImage("kisa-film")),
    MockPost(18, club(5), "Simultane Gösteri", "Ulusal ustamız aynı anda 20 kişiyle oynuyor. Yerini ayırt!", "28 Eki 2026", postImage("simultane")),
    MockPost(19, club(9), "Dans Gösterisi Hazırlıkları", "Bahar şenliği koreografisi için ekip toplantısı cuma günü.", "27 Eki 2026", postImage("dans-gosteri")),
    MockPost(20, club(2), "Git & GitHub 101", "Versiyon kontrolüne giriş, ilk pull request'ini birlikte atalım.", "27 Eki 2026", postImage("git-101")),
    MockPost(21, club(1), "Sergi: Kampüsün Halleri", "Üyelerimizin çektiği 40 fotoğraf kütüphane fuayesinde sergileniyor.", "26 Eki 2026", postImage("sergi-kampus")),
    MockPost(22, club(10), "Retorik Eğitimi", "İkna edici konuşmanın 5 altın kuralı. Herkese açık seminer.", "26 Eki 2026", postImage("retorik")),
    MockPost(23, club(6), "Kamp Ateşi Gecesi", "Şile'de iki günlük kamp. Çadır ve uyku tulumu kiralama mevcut.", "25 Eki 2026", postImage("kamp-atesi")),
    MockPost(24, club(3), "Gitar Atölyesi", "Hiç gitar çalmamış olanlar için 4 haftalık başlangıç kursu.", "25 Eki 2026", postImage("gitar-atolye"))
).map { it.copy(isClubPost = true) }

// Keşfet ızgarası için farklı görseller
val mockExploreImages = (1..18).map { postImage("kesfet-$it") }

// "Popular this week" kartları (En çok beğeni ve yorum alan gönderiler)
val mockPopularPosts = listOf(
    mockPosts[11].copy(likes = 1840, comments = 192),
    mockPosts[1].copy(likes = 1420, comments = 138),
    mockPosts[5].copy(likes = 1180, comments = 94),
    mockPosts[2].copy(likes = 960, comments = 81),
    mockPosts[6].copy(likes = 890, comments = 75),
    mockPosts[20].copy(likes = 780, comments = 63)
)

// Takip etmediğimiz insanların ve toplulukların paylaştığı keşif gönderileri (MORE kısmı)
val mockUnfollowedPosts = listOf(
    MockUnfollowedPost(
        id = 201,
        authorName = "Robotik Kulübü",
        authorTag = "#RoboticsYeditepe",
        avatarUrl = clubImage("club-robotics"),
        imageUrl = postImage("unfollowed-robotics"),
        title = "Otonom Araç Projemiz Pistte! 🏎️🤖",
        description = "TÜBİTAK yarışları öncesi ilk otonom turumuzu başarıyla tamamladık. Takım arkadaşlarımızı tebrik ederiz!",
        likes = 845,
        comments = 62,
        isClub = true
    ),
    MockUnfollowedPost(
        id = 202,
        authorName = "Ece Yıldız",
        authorTag = "@ece.yildiz • Endüstriyel Tasarım",
        avatarUrl = avatar(24),
        imageUrl = postImage("unfollowed-design"),
        title = "Giyilebilir Teknoloji Konseptim ⌚",
        description = "Son 3 aydır üzerinde çalıştığım akıllı saat modellemesi bitti. Render ve ergonomi detayları hakkında yorumlarınızı bekliyorum.",
        likes = 520,
        comments = 41
    ),
    MockUnfollowedPost(
        id = 203,
        authorName = "Dağcılık Topluluğu",
        authorTag = "#DağcılıkYeditepe",
        avatarUrl = clubImage("club-mount"),
        imageUrl = postImage("unfollowed-mountain"),
        title = "Erciyes Kış Zirve Tırmanışı Başvuruları 🏔️",
        description = "Krampon ve kazma eğitimlerini tamamlayan sporcularımızla 3917m zirve için yola çıkıyoruz.",
        likes = 712,
        comments = 58,
        isClub = true
    ),
    MockUnfollowedPost(
        id = 204,
        authorName = "Canberk Özkan",
        authorTag = "@canberk.oz • Mimarlık",
        avatarUrl = avatar(38),
        imageUrl = postImage("unfollowed-arch"),
        title = "Jüri Öncesi Son Maket Sabahlaması 🏛️",
        description = "36 saattir ayaktayız ama proje maketi nihayet bitti. Kahve bağışçıları aranıyor!",
        likes = 430,
        comments = 35
    ),
    MockUnfollowedPost(
        id = 205,
        authorName = "Yapay Zekâ Topluluğu",
        authorTag = "#AIYeditepe",
        avatarUrl = clubImage("club-ai"),
        imageUrl = postImage("unfollowed-ai"),
        title = "LLM & Agentic AI Çalıştayımız Başlıyor 🧠",
        description = "Büyük dil modelleri ile kendi asistanınızı geliştirin. Kayıt linki biyografide.",
        likes = 940,
        comments = 78,
        isClub = true
    ),
    MockUnfollowedPost(
        id = 206,
        authorName = "Merve Aydın",
        authorTag = "@merve.bio • Genetik ve Biyomühendislik",
        avatarUrl = avatar(49),
        imageUrl = postImage("unfollowed-lab"),
        title = "Hücre Kültürü Laboratuvarı Gözlemleri 🔬",
        description = "Floresan mikroskobu altında floresan protein ekspresyonunu ilk kez net yakaladık ✨",
        likes = 615,
        comments = 47
    ),
    MockUnfollowedPost(
        id = 207,
        authorName = "Gastronomi Topluluğu",
        authorTag = "#GastroYeditepe",
        avatarUrl = clubImage("club-gastro"),
        imageUrl = postImage("unfollowed-food"),
        title = "Geleneksel Mantı ve Hamur Atölyesi 🥟👨‍🍳",
        description = "Kampüs mutfağında un ve lezzet savaşı! Kendi yaptığımız mantıları afiyetle yedik.",
        likes = 810,
        comments = 69,
        isClub = true
    ),
    MockUnfollowedPost(
        id = 208,
        authorName = "Deniz Arda",
        authorTag = "@deniz.vcd • Görsel İletişim",
        avatarUrl = avatar(60),
        imageUrl = postImage("unfollowed-typography"),
        title = "Kütüphane Fuayesinde Tipografi Sergim 🖋️",
        description = "El yapımı harf tasarımlarımı görmek isteyen herkesi bu hafta kütüphaneye beklerim.",
        likes = 390,
        comments = 28
    )
)

val mockNotifications = listOf(
    MockNotification(avatar(33), "Mert gönderine yorum yaptı: \"Harika kare! 📸\"", "1 saat önce", true, targetPostId = "user_post_101", targetCommentId = "user_post_101_c1"),
    MockNotification(avatar(47), "Zeynep gönderini upvoteladı", "1 saat önce", true, targetPostId = "user_post_101"),
    MockNotification(clubImage("club-foto"), "Fotoğrafçılık Kulübü: Sonbahar Fotoğraf Yürüyüşü duyuruldu", "2 dk önce", true, targetPostId = "feed_post_1"),
    MockNotification(avatar(12), "Ali Yılmaz yorumuna yanıt verdi: \"Aynen rıhtımdan 10 dk kala yakaladım!\"", "15 dk önce", true, targetPostId = "feed_post_1", targetCommentId = "feed_post_1_c1"),
    MockNotification(clubImage("club-yazilim"), "Yazılım Topluluğu: Açık Kaynak Kampüs Projesi duyuruldu", "32 dk önce", true, targetPostId = "feed_post_text_yazilim"),
    MockNotification(avatar(5), "Elif Çelik yorumunu upvoteladı: \"Kütüphanenin 7/24 olması hayat kurtaracak\"", "4 saat önce", false, targetPostId = "feed_post_text_ali_soru", targetCommentId = "feed_post_text_ali_soru_c2"),
    MockNotification(avatar(33), "Mert Demir gönderine upvote verdi: \"Otoparklar Ücretli Olsun\"", "5 saat önce", false, targetPostId = "feed_post_controversial_1"),
    MockNotification(avatar(59), "Burak Şahin gönderine yorum yaptı: \"GitHub reposunun yıldızını bıraktım bile 🚀\"", "2 gün önce", false, targetPostId = "feed_post_ali_1", targetCommentId = "feed_post_ali_1_c2"),
    MockNotification(avatar(47), "Zeynep Kaya gönderine yorum yaptı: \"Jüri öncesi maketimiz hazır!\"", "dün", false, targetPostId = "feed_post_zeynep_1", targetCommentId = "feed_post_zeynep_1_c1"),
    MockNotification(clubImage("club-muzik"), "Müzik Kulübü yeni bir duyuru yayınladı: Akustik Gece", "3 gün önce", false, targetPostId = "feed_post_3"),
    MockNotification(avatar(25), "Selin ve 12 kişi daha gönderini upvoteladı", "4 gün önce", false, targetPostId = "user_post_102")
)

val mockUser = MockUser(
    name = "Furkan Yılmaz",
    username = "@furkanylmz",
    bio = "Bilgisayar Mühendisliği 3. sınıf • Fotoğraf ve yazılım meraklısı 📷💻",
    avatarUrl = avatar(15),
    coverUrl = postImage("profil-kapak"),
    postCount = 12,
    followerCount = 348,
    clubCount = 4
)

val mockUserPosts = listOf(
    MockPost(101, club(11), "Kampüs Basketbol Turnuvası Hazırlıkları", "Sportify ile akşam antrenmanından kareler. Takım arkadaşlarımızla hazırız! 🏀", "2 Kas 2026", postImage("sportify-3x3")),
    MockPost(102, club(2), "İlk Compose Uygulamam", "Atölyede yaptığımız kampüs uygulaması nihayet çalıştı! 🎉", "29 Eki 2026", postImage("user-compose")),
    MockPost(103, club(1), "Kadıköy'de Gün Batımı", "Kulüp yürüyüşünden favori karem. Sizce hangi filtre?", "20 Eki 2026", postImage("user-gunbatimi")),
    MockPost(104, club(6), "Belgrad Ormanı", "Hafta sonu doğa yürüyüşünden kareler. Herkese teşekkürler!", "12 Eki 2026", postImage("user-orman"))
).map { it.copy(isClubPost = true) }

// =====================================================================
// URL'den görsel yükleyici (ek kütüphane olmadan).
// Yüklenemezse hiçbir şey çizmez → altındaki gri placeholder görünür.
// =====================================================================
private val imageCache = LruCache<String, ImageBitmap>(80)

private fun downloadBitmap(url: String): ImageBitmap? = try {
    if (url.startsWith("file://") || url.startsWith("/")) {
        val path = if (url.startsWith("file://")) url.removePrefix("file://") else url
        val file = File(path)
        if (file.exists()) {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        } else null
    } else {
        var connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8000
        connection.readTimeout = 8000
        connection.instanceFollowRedirects = true
        // Farklı host'a yönlendirmeleri elle takip et
        var redirects = 0
        while (connection.responseCode in 300..399 && redirects < 5) {
            val location = connection.getHeaderField("Location") ?: break
            connection.disconnect()
            connection = URL(URL(url), location).openConnection() as HttpURLConnection
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            redirects++
        }
        val bitmap = connection.inputStream.use { BitmapFactory.decodeStream(it) }
        connection.disconnect()
        bitmap?.asImageBitmap()
    }
} catch (e: Exception) {
    null
}

@Composable
fun RemoteImage(
    url: String?,
    modifier: Modifier = Modifier.fillMaxSize(),
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (url.isNullOrBlank()) return
    var bitmap by remember(url) { mutableStateOf(imageCache.get(url)) }

    LaunchedEffect(url) {
        if (bitmap == null) {
            val loaded = withContext(Dispatchers.IO) { downloadBitmap(url) }
            if (loaded != null) {
                imageCache.put(url, loaded)
                bitmap = loaded
            }
        }
    }

    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

