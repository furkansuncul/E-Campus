package com.example.e_campus

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

// =====================================================================
// GÖNDERİ VE YORUM MODELLERİ (REDDIT / INSTAGRAM TARZI ETKİLEŞİM)
// =====================================================================

data class PostComment(
    val id: String,
    val authorName: String,
    val authorUsername: String = "",
    val authorAvatar: String,
    val text: String,
    val timeAgo: String,
    val likes: Int = 0,
    val isUserComment: Boolean = false,
    val isAnonymous: Boolean = false,
    val replies: MutableList<PostComment> = mutableListOf()
)

data class MockFeedPost(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val imageUrl: String,
    val baseLikes: Int = 120,
    val isClub: Boolean = true,
    val club: MockClub? = null,
    val user: UserProfileData? = null,
    val privacy: PostPrivacy = PostPrivacy.EVERYONE,
    val excludedUserNames: List<String> = emptyList(),
    val timestamp: Long = 0L,
    val isAnonymous: Boolean = false,
    val anonymousName: String = ""
)

class PostInteractionManager(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ecampus_post_interactions_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LIKED_POSTS = "liked_post_ids_set"
        private const val KEY_LIKED_COMMENTS = "liked_comment_ids_set"
        private const val KEY_SAVED_POSTS = "saved_post_ids_set"
        private const val PREFIX_POST_VOTE = "post_vote_int_"
        private const val PREFIX_COMMENT_VOTE = "comment_vote_int_"
        private const val PREFIX_COMMENTS = "post_comments_v3_json_"

        // Tüm sekmeler ve ekranlar arasında eşzamanlı anlık recomposition tetikleyici
        var globalInteractionVersion by mutableIntStateOf(0)
            private set

        fun notifyInteractionChanged() {
            globalInteractionVersion++
        }
    }

    private fun accountScope(): String {
        val key = UserManager(context).getActiveAccountKey().trim().lowercase(Locale.getDefault())
        if (key.isBlank() || key == "default") return "default"
        val clean = key.replace(Regex("[^a-z0-9]"), "_").take(24)
        val hash = key.hashCode().toUInt().toString(16)
        return "${clean}_$hash"
    }

    private fun savedPostsKey(): String {
        val s = accountScope()
        return if (s == "default") KEY_SAVED_POSTS else "${KEY_SAVED_POSTS}_$s"
    }

    private fun postVoteKey(postId: String): String {
        val s = accountScope()
        return if (s == "default") "$PREFIX_POST_VOTE$postId" else "${PREFIX_POST_VOTE}${s}_$postId"
    }

    private fun commentVoteKey(commentId: String): String {
        val s = accountScope()
        return if (s == "default") "$PREFIX_COMMENT_VOTE$commentId" else "${PREFIX_COMMENT_VOTE}${s}_$commentId"
    }

    // -------------------------------------------------------------
    // 0. Birleşik Ana Sayfa Akışı (Kulüpler + Takip Edilen Kişiler)
    // -------------------------------------------------------------
    fun getCombinedFeedPosts(): List<MockFeedPost> {
        val userManager = UserManager(context)
        val allUsers = userManager.getAllUsers()
        val ali = allUsers.find { it.name.contains("Ali", ignoreCase = true) } ?: UserManager.defaultCampusUsers[0]
        val zeynep = allUsers.find { it.name.contains("Zeynep", ignoreCase = true) } ?: UserManager.defaultCampusUsers[1]
        val mert = allUsers.find { it.name.contains("Mert", ignoreCase = true) } ?: UserManager.defaultCampusUsers[2]
        val elif = allUsers.find { it.name.contains("Elif", ignoreCase = true) } ?: UserManager.defaultCampusUsers[3]
        val ece = allUsers.find { it.name.contains("Ece", ignoreCase = true) } ?: UserManager.defaultCampusUsers[8]

        val list = mutableListOf<MockFeedPost>()

        // Tüm hesapların kalıcı eklenen gönderilerini kampüs akışına dahil et
        val profileManager = ProfileDataManager(context)
        val allAccountPosts = profileManager.getAllAccountsPosts()

        allAccountPosts.forEach { p ->
            val pTimestamp = if (p.timestamp > 0L) p.timestamp else parseDateToTimestamp(p.date)
            val isAnon = p.isAnonymous
            val anonName = if (p.anonymousName.isNotBlank()) p.anonymousName else p.authorName.ifBlank { "Anonim Kullanıcı" }
            val postUser = if (isAnon) {
                UserProfileData(
                    id = "anon_${p.id}",
                    name = anonName,
                    username = "@${anonName.lowercase().replace(" ", "")}",
                    department = "Anonim Öğrenci",
                    bio = "Gizli Kampüs Gönderisi",
                    avatarUrl = "",
                    coverUrl = ""
                )
            } else {
                UserProfileResolver.getUserProfile(
                    context = context,
                    name = p.authorName,
                    username = p.authorUsername,
                    isCurrentUser = false
                ) ?: UserProfileData(
                    id = "author_${p.id}",
                    name = p.authorName,
                    username = p.authorUsername,
                    department = "Yeditepe Öğrencisi",
                    bio = "",
                    avatarUrl = p.authorAvatar,
                    coverUrl = ""
                )
            }

            list.add(
                MockFeedPost(
                    id = "user_post_${p.id}",
                    title = p.title,
                    description = p.description,
                    date = p.date,
                    imageUrl = p.imageUrl,
                    baseLikes = p.likes,
                    isClub = true,
                    club = p.club,
                    user = postUser,
                    privacy = p.privacy,
                    excludedUserNames = p.excludedUserNames,
                    timestamp = pTimestamp,
                    isAnonymous = isAnon,
                    anonymousName = anonName
                )
            )
        }

        // 1. Kulüp: Fotoğrafçılık
        list.add(
            MockFeedPost(
                id = "feed_post_1",
                title = "Sonbahar Fotoğraf Yürüyüşü",
                description = "Bu cumartesi Kadıköy sahilinde gün batımı çekimi yapıyoruz. Tripodunu unutma!",
                date = "4 Kas 2026",
                imageUrl = "https://picsum.photos/seed/foto-yuruyus/600/400",
                baseLikes = 342,
                isClub = true,
                club = mockClubs[0]
            )
        )

        // 2. Kullanıcı: Ali Yılmaz (Yazılım Topluluğu altında)
        list.add(
            MockFeedPost(
                id = "feed_post_ali_1",
                title = "Android Compose ile MVI Mimarisi Notları 💻",
                description = "Bugünkü çalıştayda yazdığımız örnekleri GitHub'a yükledim. State yönetimi ve side effect'ler için hazırladığım dokümanı inceleyebilirsiniz!",
                date = "Dün 18:30",
                imageUrl = "https://picsum.photos/seed/user-compose/600/400",
                baseLikes = 184,
                isClub = true,
                club = mockClubs[1],
                user = ali
            )
        )

        // 2.1. Reddit Tarzı Sadece Yazı Gönderisi (Yazılım Topluluğu Açık Kaynak Çağrısı)
        list.add(
            MockFeedPost(
                id = "feed_post_text_yazilim",
                title = "📢 Açık Kaynak Kampüs Projesi: Katkı Vermek İsteyen Geliştiriciler Aranıyor!",
                description = "Yeditepe öğrencileri için ortak yemekhane menüsü ve ring seferleri takip uygulaması geliştiriyoruz. Flutter, Jetpack Compose ve Spring Boot ile ilgilenen tüm öğrenciler Discord sunucumuza gelebilir. Katılmak için profildeki linke göz atabilirsiniz.",
                date = "Dün 21:15",
                imageUrl = "",
                baseLikes = 284,
                isClub = true,
                club = mockClubs[1]
            )
        )

        // 3. Kulüp: Yazılım Topluluğu
        list.add(
            MockFeedPost(
                id = "feed_post_2",
                title = "Kotlin & Jetpack Compose Atölyesi",
                description = "Sıfırdan Android uygulaması geliştiriyoruz. Laptopunla B-204'e gel.",
                date = "4 Kas 2026",
                imageUrl = "https://picsum.photos/seed/kotlin-atolye/600/400",
                baseLikes = 512,
                isClub = true,
                club = mockClubs[1]
            )
        )

        // 3.1. Reddit Tarzı Sadece Yazı Gönderisi (Ali Yılmaz - Yazılım Topluluğu)
        list.add(
            MockFeedPost(
                id = "feed_post_text_ali_soru",
                title = "Mühendislik Fakültesi Vize Mazeretleri & Kütüphane Çalışma Saatleri 📚",
                description = "Arkadaşlar merhaba, dekanlıktan yapılan duyuruya göre vize mazeret sınav takvimi cuma günü ilan edilecek. Ayrıca final haftası boyunca merkez kütüphanenin 7/24 açık kalacağı bildirildi. Herkese iyi çalışmalar!",
                date = "Dün 23:40",
                imageUrl = "",
                baseLikes = 162,
                isClub = true,
                club = mockClubs[1],
                user = ali
            )
        )

        // 4. Kullanıcı: Zeynep Kaya (VCD 471 altında)
        list.add(
            MockFeedPost(
                id = "feed_post_zeynep_1",
                title = "Jüri Öncesi Sonbahar Maketi Bitmek Üzere 📐🏛️",
                description = "Stüdyoda 36 saattir süren yoğun çalışmanın ardından kentsel tasarım maketimiz hazır! Kahve desteğinde bulunan arkadaşlara teşekkürler ✨",
                date = "2 gün önce",
                imageUrl = "https://picsum.photos/seed/unfollowed-arch/600/400",
                baseLikes = 276,
                isClub = true,
                club = mockClubs[12],
                user = zeynep
            )
        )

        // 4.1. Reddit Tarzı Sadece Yazı Gönderisi (Mert Demir - Girişimcilik Kulübü)
        list.add(
            MockFeedPost(
                id = "feed_post_text_mert_tavsiye",
                title = "Kampüste laptop ile çalışmak için en sakin ve prizli yer neresi? 💻🎧",
                description = "Kütüphanenin 3. katı sınav haftasında çok kalabalık oluyor. Mühendislik fuayesi veya İletişim Fakültesi teras katı nasıl? Laptopla 4-5 saat kesintisiz çalışabileceğim sakin bir yer arıyorum, önerisi olan var mı?",
                date = "2 gün önce",
                imageUrl = "",
                baseLikes = 89,
                isClub = true,
                club = mockClubs[6],
                user = mert
            )
        )

        // 5. Kulüp: Müzik Kulübü
        list.add(
            MockFeedPost(
                id = "feed_post_3",
                title = "Akustik Gece 🎸",
                description = "Kampüs kafede canlı akustik performanslar. Sahne almak isteyenler DM atsın.",
                date = "3 Kas 2026",
                imageUrl = "https://picsum.photos/seed/akustik-gece/600/400",
                baseLikes = 418,
                isClub = true,
                club = mockClubs[2]
            )
        )

        // 5.1. Reddit Tarzı Sadece Yazı Gönderisi (Müzik Kulübü Seçme Duyurusu)
        list.add(
            MockFeedPost(
                id = "feed_post_text_muzik_duyuru",
                title = "Bahar Şenliği Sahne Seçmeleri Başlıyor! 🎤🥁",
                description = "Grup veya solo performans sergilemek isteyen tüm müzisyenler için kayıt formumuz açıldı. Rock, caz, akustik veya rap fark etmeksizin tüm tarzlara açığız. Seçmeler önümüzdeki çarşamba prova salonunda yapılacaktır.",
                date = "3 gün önce",
                imageUrl = "",
                baseLikes = 315,
                isClub = true,
                club = mockClubs[2]
            )
        )

        // 6. Kullanıcı: Mert Demir (yugdaclub altında)
        list.add(
            MockFeedPost(
                id = "feed_post_mert_1",
                title = "Ergonomik Masa Lambası 3D Renderı 💡",
                description = "Rhino ve KeyShot kullanarak hazırladığım çalışma masası aydınlatma konsepti. Yorumlarınızı merak ediyorum!",
                date = "3 gün önce",
                imageUrl = "https://picsum.photos/seed/unfollowed-design/600/400",
                baseLikes = 195,
                isClub = true,
                club = mockClubs[11],
                user = mert
            )
        )

        // 7. Kulüp: Doğa Sporları Kulübü
        list.add(
            MockFeedPost(
                id = "feed_post_6",
                title = "Belgrad Ormanı Doğa Yürüyüşü",
                description = "Pazar sabahı 08:00'de kampüsten servisle çıkıyoruz. Kontenjan 40 kişi.",
                date = "2 Kas 2026",
                imageUrl = "https://picsum.photos/seed/belgrad-orman/600/400",
                baseLikes = 389,
                isClub = true,
                club = mockClubs[5]
            )
        )

        // 8. Kullanıcı: Elif Çelik (Doğa Sporları altında)
        list.add(
            MockFeedPost(
                id = "feed_post_elif_1",
                title = "Kütüphane Masasında Vize Kampı ☕📚",
                description = "Fizyoloji ve anatomi slaytları arasında kaybolanlar burada mı? Herkese sınav haftasında başarılar dilerim.",
                date = "4 gün önce",
                imageUrl = "https://picsum.photos/seed/unfollowed-lab/600/400",
                baseLikes = 240,
                isClub = true,
                club = mockClubs[5],
                user = elif
            )
        )

        // 9. Kullanıcı: Ece Yıldız (Girişimcilik Kulübü altında)
        list.add(
            MockFeedPost(
                id = "feed_post_ece_1",
                title = "Giyilebilir Teknoloji & Akıllı Saat Konseptim ⌚",
                description = "Son 3 aydır üzerinde çalıştığım akıllı saat modellemesi bitti. Render ve ergonomi detayları hakkında yorumlarınızı bekliyorum.",
                date = "5 gün önce",
                imageUrl = "https://picsum.photos/seed/unfollowed-typography/600/400",
                baseLikes = 310,
                isClub = true,
                club = mockClubs[6],
                user = ece
            )
        )

        // 9.1. Reddit Tarzı Tartışmalı Gönderi (Münazara Kulübü altında)
        list.add(
            MockFeedPost(
                id = "feed_post_controversial_1",
                title = "Kampüste tüm otoparklar ücretli olsun, gelirle ring seferleri 2 katına çıkarılsın 🚗⛔",
                description = "Özel araçla gelenlerin sayısı arttıkça kampüs içinde trafik ve kirlilik oluşuyor. Tüm otopark alanları ücretli olmalı, toplanan bütçeyle öğrencilere ücretsiz ve daha sık ring sağlanmalı. Katılıyor musunuz?",
                date = "Dün 14:10",
                imageUrl = "",
                baseLikes = -100,
                isClub = true,
                club = mockClubs[9],
                user = mert
            )
        )

        // 10. Yeni Kayıtlı Kullanıcılar (Yazılım Topluluğu altında)
        val registered = userManager.getRegisteredUsers()
        registered.forEach { regUser ->
            list.add(
                MockFeedPost(
                    id = "feed_post_reg_${regUser.id}",
                    title = "ECampus'e Hoş Bulduk! 🎓",
                    description = "Kampüs topluluklarına ve etkinliklerine katıldım. Hepinize selamlar!",
                    date = "Yeni",
                    imageUrl = regUser.coverUrl,
                    baseLikes = 45,
                    isClub = true,
                    club = mockClubs[1],
                    user = regUser,
                    timestamp = parseDateToTimestamp("Yeni")
                )
            )
        }

        // 11. Tüm Topluluk Gönderileri (Sportify, yugdaclub, VCD 471 ve diğer kulüpler dahil)
        val existingIds = list.map { it.id }.toHashSet()
        mockPosts.forEach { mp ->
            val feedId = "feed_post_${mp.id}"
            if (!existingIds.contains(feedId)) {
                list.add(
                    MockFeedPost(
                        id = feedId,
                        title = mp.title,
                        description = mp.description,
                        date = mp.date,
                        imageUrl = mp.imageUrl,
                        baseLikes = mp.likes,
                        isClub = true,
                        club = mp.club,
                        timestamp = if (mp.timestamp > 0L) mp.timestamp else parseDateToTimestamp(mp.date)
                    )
                )
            }
        }

        // Ana Sayfa Akışını Kronolojik Sırala (En son paylaşılan en üstte)
        val distinctList = list.distinctBy { it.id }.sortedByDescending { post ->
            if (post.timestamp > 0L) post.timestamp else parseDateToTimestamp(post.date)
        }

        return distinctList
    }

    // -------------------------------------------------------------
    // 1. Gönderi Oylamaları (Reddit Tarzı Upvote & Downvote)
    // -------------------------------------------------------------
    fun getPostVote(postId: String): Int {
        // Global Compose state bağımlılığı: Herhangi bir sekmede oy verildiğinde tüm açık ekranlar anında güncellenir
        @Suppress("UNUSED_VARIABLE")
        val version = globalInteractionVersion
        return prefs.getInt(postVoteKey(postId), 0)
    }

    fun setUpvotePost(postId: String): Int {
        val key = postVoteKey(postId)
        val currentVote = prefs.getInt(key, 0)
        val newVote = if (currentVote == 1) 0 else 1
        prefs.edit().putInt(key, newVote).apply()
        notifyInteractionChanged()
        return newVote
    }

    fun setDownvotePost(postId: String): Int {
        val key = postVoteKey(postId)
        val currentVote = prefs.getInt(key, 0)
        val newVote = if (currentVote == -1) 0 else -1
        prefs.edit().putInt(key, newVote).apply()
        notifyInteractionChanged()
        return newVote
    }

    fun getPostScore(postId: String, baseScore: Int): Int {
        return baseScore + getPostVote(postId)
    }

    // Geriye dönük uyumluluk köprüleri
    fun isPostLiked(postId: String): Boolean = getPostVote(postId) == 1
    fun togglePostLike(postId: String): Boolean = setUpvotePost(postId) == 1
    fun getPostLikeCount(postId: String, baseLikes: Int): Int = getPostScore(postId, baseLikes)

    // -------------------------------------------------------------
    // 1.5 Gönderi Kaydetme (Bookmark / Library)
    // -------------------------------------------------------------
    fun isPostSaved(postId: String): Boolean {
        @Suppress("UNUSED_VARIABLE")
        val version = globalInteractionVersion
        val saved = prefs.getStringSet(savedPostsKey(), emptySet()) ?: emptySet()
        return saved.contains(postId)
    }

    fun toggleSavePost(postId: String): Boolean {
        val key = savedPostsKey()
        val current = (prefs.getStringSet(key, emptySet()) ?: emptySet()).toMutableSet()
        val isNowSaved = if (current.contains(postId)) {
            current.remove(postId)
            false
        } else {
            current.add(postId)
            true
        }
        prefs.edit().putStringSet(key, current).apply()
        notifyInteractionChanged()
        return isNowSaved
    }

    // -------------------------------------------------------------
    // 2. Yorum Oylamaları (Reddit Tarzı Upvote & Downvote)
    // -------------------------------------------------------------
    fun getCommentVote(commentId: String): Int {
        @Suppress("UNUSED_VARIABLE")
        val version = globalInteractionVersion
        return prefs.getInt(commentVoteKey(commentId), 0)
    }

    fun setUpvoteComment(commentId: String): Int {
        val key = commentVoteKey(commentId)
        val currentVote = prefs.getInt(key, 0)
        val newVote = if (currentVote == 1) 0 else 1
        prefs.edit().putInt(key, newVote).apply()
        notifyInteractionChanged()
        return newVote
    }

    fun setDownvoteComment(commentId: String): Int {
        val key = commentVoteKey(commentId)
        val currentVote = prefs.getInt(key, 0)
        val newVote = if (currentVote == -1) 0 else -1
        prefs.edit().putInt(key, newVote).apply()
        notifyInteractionChanged()
        return newVote
    }

    fun getCommentScore(commentId: String, baseScore: Int): Int {
        return baseScore + getCommentVote(commentId)
    }

    // Geriye dönük uyumluluk köprüleri
    fun isCommentLiked(commentId: String): Boolean = getCommentVote(commentId) == 1
    fun toggleCommentLike(commentId: String): Boolean = setUpvoteComment(commentId) == 1

    // -------------------------------------------------------------
    // 3. Yorumlar (Kalıcı JSON SharedPreferences)
    // -------------------------------------------------------------
    fun getComments(postId: String): List<PostComment> {
        val jsonStr = prefs.getString(PREFIX_COMMENTS + postId, null)
        val rawList = if (jsonStr.isNullOrBlank()) {
            val defaults = getDefaultCommentsForPost(postId)
            saveComments(postId, defaults)
            defaults
        } else {
            try {
                val jsonArray = JSONArray(jsonStr)
                val list = mutableListOf<PostComment>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(parseComment(obj))
                }
                list
            } catch (e: Exception) {
                getDefaultCommentsForPost(postId)
            }
        }

        // Merkezi profillerden dinamik avatar çözümlemesi (Yorumlar ve tüm alt yanıtlar için)
        return rawList.map { comment ->
            val resolvedCommentAvatar = UserProfileResolver.getAvatarUrl(
                context = context,
                name = comment.authorName,
                username = comment.authorUsername,
                isCurrentUser = false,
                fallback = comment.authorAvatar
            )
            val resolvedReplies = comment.replies.map { reply ->
                val resolvedReplyAvatar = UserProfileResolver.getAvatarUrl(
                    context = context,
                    name = reply.authorName,
                    username = reply.authorUsername,
                    isCurrentUser = false,
                    fallback = reply.authorAvatar
                )
                reply.copy(authorAvatar = resolvedReplyAvatar)
            }.toMutableList()

            comment.copy(authorAvatar = resolvedCommentAvatar, replies = resolvedReplies)
        }
    }

    fun addComment(
        postId: String,
        authorName: String,
        authorUsername: String = "",
        authorAvatar: String,
        text: String,
        isAnonymous: Boolean = false
    ): PostComment {
        val currentComments = getComments(postId).toMutableList()
        val resolvedAvatar = if (isAnonymous) {
            ""
        } else {
            UserProfileResolver.getAvatarUrl(
                context = context,
                name = authorName,
                username = authorUsername,
                isCurrentUser = true,
                fallback = authorAvatar
            )
        }
        val newComment = PostComment(
            id = "comment_${System.currentTimeMillis()}_${(100..999).random()}",
            authorName = authorName,
            authorUsername = authorUsername,
            authorAvatar = resolvedAvatar,
            text = text.trim(),
            timeAgo = "Az önce",
            likes = 0,
            isUserComment = !isAnonymous,
            isAnonymous = isAnonymous,
            replies = mutableListOf()
        )
        currentComments.add(newComment)
        saveComments(postId, currentComments)
        return newComment
    }

    fun addReply(
        postId: String,
        parentCommentId: String,
        authorName: String,
        authorUsername: String = "",
        authorAvatar: String,
        text: String,
        isAnonymous: Boolean = false
    ): PostComment? {
        val currentComments = getComments(postId).toMutableList()
        val parent = currentComments.find { it.id == parentCommentId } ?: return null
        val resolvedAvatar = if (isAnonymous) {
            ""
        } else {
            UserProfileResolver.getAvatarUrl(
                context = context,
                name = authorName,
                username = authorUsername,
                isCurrentUser = true,
                fallback = authorAvatar
            )
        }
        val newReply = PostComment(
            id = "reply_${postId}_${System.currentTimeMillis()}_${(100..999).random()}",
            authorName = authorName,
            authorUsername = authorUsername,
            authorAvatar = resolvedAvatar,
            text = text.trim(),
            timeAgo = "Az önce",
            likes = 0,
            isUserComment = !isAnonymous,
            isAnonymous = isAnonymous,
            replies = mutableListOf()
        )
        parent.replies.add(newReply)
        saveComments(postId, currentComments)
        return newReply
    }

    fun getCommentCount(postId: String): Int {
        // Compose reaktif bağlayıcı: Yorum veya alt yanıt eklendiğinde tüm sekmeler otomatik yenilenir
        @Suppress("UNUSED_VARIABLE")
        val version = globalInteractionVersion
        val comments = getComments(postId)
        return comments.size + comments.sumOf { it.replies.size }
    }

    fun findPostById(postId: String): MockFeedPost? {
        val allPosts = getCombinedFeedPosts()
        val direct = allPosts.find { it.id == postId }
        if (direct != null) return direct

        // mockPosts kontrolü
        val cleanId = postId.removePrefix("feed_post_").removePrefix("mock_post_").removePrefix("user_post_").toIntOrNull()
        if (cleanId != null) {
            val mockP = mockPosts.find { it.id == cleanId }
            if (mockP != null) {
                return MockFeedPost(
                    id = postId,
                    title = mockP.title,
                    description = mockP.description,
                    date = mockP.date,
                    imageUrl = mockP.imageUrl,
                    baseLikes = mockP.likes,
                    isClub = true,
                    club = mockP.club,
                    timestamp = parseDateToTimestamp(mockP.date)
                )
            }
            val userP = mockUserPosts.find { it.id == cleanId }
            if (userP != null) {
                val profileManager = ProfileDataManager(context)
                val isAnon = userP.isAnonymous
                val anonName = if (userP.anonymousName.isNotBlank()) userP.anonymousName else userP.authorName
                return MockFeedPost(
                    id = postId,
                    title = userP.title,
                    description = userP.description,
                    date = userP.date,
                    imageUrl = userP.imageUrl,
                    baseLikes = userP.likes,
                    isClub = true,
                    club = userP.club,
                    user = if (isAnon) null else UserProfileData(
                        id = "current_user",
                        name = profileManager.getUserName(),
                        username = profileManager.getUserHandle(),
                        department = "Bilgisayar Mühendisliği 3. sınıf",
                        bio = profileManager.getUserBio(),
                        avatarUrl = profileManager.getAvatarUrl(),
                        coverUrl = profileManager.getCoverUrl()
                    ),
                    timestamp = parseDateToTimestamp(userP.date),
                    isAnonymous = isAnon,
                    anonymousName = anonName
                )
            }
        }
        return allPosts.firstOrNull()
    }

    private fun parseComment(obj: JSONObject): PostComment {
        val repliesList = mutableListOf<PostComment>()
        val repliesArray = obj.optJSONArray("replies")
        if (repliesArray != null) {
            for (j in 0 until repliesArray.length()) {
                val repObj = repliesArray.getJSONObject(j)
                repliesList.add(parseComment(repObj))
            }
        }
        return PostComment(
            id = obj.getString("id"),
            authorName = obj.getString("authorName"),
            authorUsername = obj.optString("authorUsername", ""),
            authorAvatar = obj.getString("authorAvatar"),
            text = obj.getString("text"),
            timeAgo = obj.optString("timeAgo", "Az önce"),
            likes = obj.optInt("likes", 0),
            isUserComment = obj.optBoolean("isUserComment", false),
            isAnonymous = obj.optBoolean("isAnonymous", false),
            replies = repliesList
        )
    }

    private fun serializeComment(c: PostComment): JSONObject {
        val obj = JSONObject()
        obj.put("id", c.id)
        obj.put("authorName", c.authorName)
        obj.put("authorUsername", c.authorUsername)
        obj.put("authorAvatar", c.authorAvatar)
        obj.put("text", c.text)
        obj.put("timeAgo", c.timeAgo)
        obj.put("likes", c.likes)
        obj.put("isUserComment", c.isUserComment)
        obj.put("isAnonymous", c.isAnonymous)
        val repliesArray = JSONArray()
        for (r in c.replies) {
            repliesArray.put(serializeComment(r))
        }
        obj.put("replies", repliesArray)
        return obj
    }

    private fun saveComments(postId: String, comments: List<PostComment>) {
        val jsonArray = JSONArray()
        for (c in comments) {
            jsonArray.put(serializeComment(c))
        }
        prefs.edit().putString(PREFIX_COMMENTS + postId, jsonArray.toString()).apply()
        notifyInteractionChanged()
    }

    // Post bazlı gerçekçi, konuya özel başlangıç yorumları ve alt yanıtları (Her posta özel benzersiz ID'ler)
    private fun getDefaultCommentsForPost(postId: String): List<PostComment> {
        val pId = postId.lowercase()
        return when {
            // 1. Fotoğrafçılık - Sonbahar Yürüyüşü (feed_post_1, mock_post_1, foto)
            pId.contains("feed_post_1") || (pId.contains("foto") && !pId.contains("user_post")) -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Ali Yılmaz",
                    authorUsername = "@ali.yilmaz",
                    authorAvatar = "https://i.pravatar.cc/150?img=12",
                    text = "Tripodumu ve polarize filtremi hazırladım, cumartesi gün batımında oradayım! 📸",
                    timeAgo = "2 saat önce",
                    likes = 8,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Fotoğrafçılık Kulübü",
                            authorUsername = "@fotokulup",
                            authorAvatar = "https://picsum.photos/seed/club-foto/200/200",
                            text = "Harika Ali! Haldun Taner Sahnesi önünde saat 16:30'da buluşuyoruz 🌅",
                            timeAgo = "1 saat önce",
                            likes = 5
                        ),
                        PostComment(
                            id = "${postId}_c1_r2",
                            authorName = "Canberk Özkan",
                            authorUsername = "@canberk.oz",
                            authorAvatar = "https://i.pravatar.cc/150?img=38",
                            text = "Ben de geniş açı lensimi getireceğim, birlikte çekeriz.",
                            timeAgo = "45 dk önce",
                            likes = 3
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Zeynep Kaya",
                    authorUsername = "@zeynep.kaya",
                    authorAvatar = "https://i.pravatar.cc/150?img=47",
                    text = "Kadıköy sahilinde gün batımı ışığı enfes oluyor ✨ Moda burnuna doğru da yürüyecek miyiz?",
                    timeAgo = "1 saat önce",
                    likes = 6,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c2_r1",
                            authorName = "Fotoğrafçılık Kulübü",
                            authorUsername = "@fotokulup",
                            authorAvatar = "https://picsum.photos/seed/club-foto/200/200",
                            text = "Evet Zeynep, sahil boyu yürüyüp çay molasını Moda'da vereceğiz!",
                            timeAgo = "40 dk önce",
                            likes = 4
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c3",
                    authorName = "Mert Demir",
                    authorUsername = "@mert.demir",
                    authorAvatar = "https://i.pravatar.cc/150?img=33",
                    text = "Etkinliğe yeni başlayanlar da katılabiliyor mu? Ekipman desteği var mı?",
                    timeAgo = "30 dk önce",
                    likes = 3
                )
            )

            // 2. Ali Yılmaz - Compose & MVI Mimarisi (feed_post_ali_1)
            pId.contains("feed_post_ali_1") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Zeynep Kaya",
                    authorUsername = "@zeynep.kaya",
                    authorAvatar = "https://i.pravatar.cc/150?img=47",
                    text = "Harika bir çalışma olmuş Ali! StateFlow ve side effect yönetimi kısmı çok faydalı eline sağlık 👏",
                    timeAgo = "3 saat önce",
                    likes = 12,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Ali Yılmaz",
                            authorUsername = "@ali.yilmaz",
                            authorAvatar = "https://i.pravatar.cc/150?img=12",
                            text = "Çok teşekkürler Zeynep! Beğendiğine çok sevindim 😊",
                            timeAgo = "2 saat önce",
                            likes = 4
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Burak Şahin",
                    authorUsername = "@burak.sahin",
                    authorAvatar = "https://i.pravatar.cc/150?img=59",
                    text = "GitHub reposunun yıldızını bıraktım bile, atölye projesinde de bu mimariyi kullanalım 🚀",
                    timeAgo = "2 saat önce",
                    likes = 7
                ),
                PostComment(
                    id = "${postId}_c3",
                    authorName = "Selin Arslan",
                    authorUsername = "@selin.arslan",
                    authorAvatar = "https://i.pravatar.cc/150?img=25",
                    text = "Navigation Compose ile ekranlar arası veri aktarımını SavedStateHandle ile mi çözdün?",
                    timeAgo = "1 saat önce",
                    likes = 5
                )
            )

            // 3. Yazılım Topluluğu - Açık Kaynak Kampüs Projesi (feed_post_text_yazilim)
            pId.contains("text_yazilim") || pId.contains("yemekhane") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Burak Şahin",
                    authorUsername = "@burak.sahin",
                    authorAvatar = "https://i.pravatar.cc/150?img=59",
                    text = "Sonunda beklenen proje! Spring Boot backend tarafında API'ları tasarlamaya yardımcı olabilirim 💻",
                    timeAgo = "4 saat önce",
                    likes = 15,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Yazılım Topluluğu",
                            authorUsername = "@yazilimtop",
                            authorAvatar = "https://picsum.photos/seed/club-yazilim/200/200",
                            text = "Süper Burak! Discord sunucumuzdaki #backend kanalına seni bekliyoruz.",
                            timeAgo = "3 saat önce",
                            likes = 7
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Elif Çelik",
                    authorUsername = "@elif.celik",
                    authorAvatar = "https://i.pravatar.cc/150?img=5",
                    text = "Yemekhane menüsü için bildirim özelliği de gelecek mi? Öğle yemeğini kaçırmayalım 🍲",
                    timeAgo = "2 saat önce",
                    likes = 9,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c2_r1",
                            authorName = "Yazılım Topluluğu",
                            authorUsername = "@yazilimtop",
                            authorAvatar = "https://picsum.photos/seed/club-yazilim/200/200",
                            text = "Kesinlikle! Her sabah 11:30'da günün menüsü bildirimi planlıyoruz.",
                            timeAgo = "1 saat önce",
                            likes = 6
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c3",
                    authorName = "Canberk Özkan",
                    authorUsername = "@canberk.oz",
                    authorAvatar = "https://i.pravatar.cc/150?img=38",
                    text = "UI tasarımları Figma'da hazır mı, tasarımcı katkısı gerekiyor mu?",
                    timeAgo = "1 saat önce",
                    likes = 4
                )
            )

            // 4. Yazılım Topluluğu - Kotlin Atölyesi (feed_post_2, mock_post_2)
            pId.contains("feed_post_2") || pId.contains("mock_post_2") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Ali Yılmaz",
                    authorUsername = "@ali.yilmaz",
                    authorAvatar = "https://i.pravatar.cc/150?img=12",
                    text = "B-204 labının projeksiyonunu ve internet erişimini test ettik, her şey hazır! ⚡",
                    timeAgo = "3 saat önce",
                    likes = 11,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Yazılım Topluluğu",
                            authorUsername = "@yazilimtop",
                            authorAvatar = "https://picsum.photos/seed/club-yazilim/200/200",
                            text = "Eline sağlık Ali, harika bir atölye olacak.",
                            timeAgo = "2 saat önce",
                            likes = 5
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Deniz Arda",
                    authorUsername = "@deniz.vcd",
                    authorAvatar = "https://i.pravatar.cc/150?img=60",
                    text = "Sıfırdan başlayanlar için Kotlin temellerine de değinilecek mi?",
                    timeAgo = "2 saat önce",
                    likes = 6,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c2_r1",
                            authorName = "Ali Yılmaz",
                            authorUsername = "@ali.yilmaz",
                            authorAvatar = "https://i.pravatar.cc/150?img=12",
                            text = "Evet Deniz, ilk 45 dakika Kotlin temelleri ve lambda sözdizimiyle başlayacağız.",
                            timeAgo = "1 saat önce",
                            likes = 4
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c3",
                    authorName = "Ayşe Öztürk",
                    authorUsername = "@ayse.ozturk",
                    authorAvatar = "https://i.pravatar.cc/150?img=20",
                    text = "Katılım belgesi verilecek mi acaba?",
                    timeAgo = "1 saat önce",
                    likes = 3
                )
            )

            // 5. Ali Yılmaz - Soru & Tartışma (feed_post_text_ali_soru)
            pId.contains("ali_soru") || pId.contains("mazeret") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Mert Demir",
                    authorUsername = "@mert.demir",
                    authorAvatar = "https://i.pravatar.cc/150?img=33",
                    text = "Mazeret dilekçeleri öğrenci işlerine elden mi teslim ediliyor yoksa OBS üzerinden mi?",
                    timeAgo = "3 saat önce",
                    likes = 8,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Ali Yılmaz",
                            authorUsername = "@ali.yilmaz",
                            authorAvatar = "https://i.pravatar.cc/150?img=12",
                            text = "OBS üzerinden 'Başvuru Talepleri' sekmesinden rapor taramasını yükleyip gönderebiliyorsun Mert.",
                            timeAgo = "2 saat önce",
                            likes = 5
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Elif Çelik",
                    authorUsername = "@elif.celik",
                    authorAvatar = "https://i.pravatar.cc/150?img=5",
                    text = "Kütüphanenin 7/24 olması vize haftasında hayat kurtaracak, geçen dönem çok zorlanmıştık ☕",
                    timeAgo = "2 saat önce",
                    likes = 14,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c2_r1",
                            authorName = "Zeynep Kaya",
                            authorUsername = "@zeynep.kaya",
                            authorAvatar = "https://i.pravatar.cc/150?img=47",
                            text = "Kesinlikle Elif! Gece çorbası ikramı da devam eder umarım.",
                            timeAgo = "1 saat önce",
                            likes = 7
                        )
                    )
                )
            )

            // 6. Zeynep Kaya - Sonbahar Maketi (feed_post_zeynep_1)
            pId.contains("zeynep_1") || pId.contains("maket") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Canberk Özkan",
                    authorUsername = "@canberk.oz",
                    authorAvatar = "https://i.pravatar.cc/150?img=38",
                    text = "Stüdyodaki 36 saatlik uykusuzluğa kesinlikle değmiş Zeynep, jüri bayılacak! 🏛️",
                    timeAgo = "4 saat önce",
                    likes = 16,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Zeynep Kaya",
                            authorUsername = "@zeynep.kaya",
                            authorAvatar = "https://i.pravatar.cc/150?img=47",
                            text = "Çok sağ ol Canberk! Pleksi kesiminde yardımın olmasa yetişmezdi ✨",
                            timeAgo = "3 saat önce",
                            likes = 6
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Ali Yılmaz",
                    authorUsername = "@ali.yilmaz",
                    authorAvatar = "https://i.pravatar.cc/150?img=12",
                    text = "Maketin ışıklandırması ve malzeme seçimi çok estetik duruyor tebrikler!",
                    timeAgo = "3 saat önce",
                    likes = 9
                ),
                PostComment(
                    id = "${postId}_c3",
                    authorName = "Elif Çelik",
                    authorUsername = "@elif.celik",
                    authorAvatar = "https://i.pravatar.cc/150?img=5",
                    text = "Şimdi iyi bir uykuyu hak ettin 😴 Kahve borcum olsun!",
                    timeAgo = "2 saat önce",
                    likes = 8
                )
            )

            // 7. Mert Demir - Sakin Çalışma Yeri Tavsiyesi (feed_post_text_mert_tavsiye)
            pId.contains("mert_tavsiye") || pId.contains("laptop") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Zeynep Kaya",
                    authorUsername = "@zeynep.kaya",
                    authorAvatar = "https://i.pravatar.cc/150?img=47",
                    text = "Mimarlık stüdyolarının alt katındaki fuaye çok sakin ve neredeyse her masada priz var 🔌",
                    timeAgo = "3 saat önce",
                    likes = 12,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Mert Demir",
                            authorUsername = "@mert.demir",
                            authorAvatar = "https://i.pravatar.cc/150?img=33",
                            text = "Süper tavsiye Zeynep, yarın sabah orayı deneyeceğim!",
                            timeAgo = "2 saat önce",
                            likes = 4
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Burak Şahin",
                    authorUsername = "@burak.sahin",
                    authorAvatar = "https://i.pravatar.cc/150?img=59",
                    text = "İletişim terası hava güzelse harika ama rüzgarlı günlerde dikkat et 😂",
                    timeAgo = "2 saat önce",
                    likes = 7
                ),
                PostComment(
                    id = "${postId}_c3",
                    authorName = "Deniz Arda",
                    authorUsername = "@deniz.vcd",
                    authorAvatar = "https://i.pravatar.cc/150?img=60",
                    text = "Güzel Sanatlar kütüphanesi merkez kadar kalabalık olmuyor, orayı da öneririm.",
                    timeAgo = "1 saat önce",
                    likes = 5
                )
            )

            // 8. Müzik Kulübü - Akustik Gece (feed_post_3, mock_post_3)
            pId.contains("feed_post_3") || pId.contains("mock_post_3") || (pId.contains("akustik") && !pId.contains("duyuru")) -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Deniz Arda",
                    authorUsername = "@deniz.vcd",
                    authorAvatar = "https://i.pravatar.cc/150?img=60",
                    text = "Akustik geceler kampüsün en sevdiğim etkinliği 🎸 Şarkı listesi açıklandı mı?",
                    timeAgo = "5 saat önce",
                    likes = 14,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Müzik Kulübü",
                            authorUsername = "@muzik_kulubu",
                            authorAvatar = "https://picsum.photos/seed/club-muzik/200/200",
                            text = "Akustik pop ve rock klasiklerini çalacağız. Sürpriz düetler de var!",
                            timeAgo = "4 saat önce",
                            likes = 8
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Ayşe Öztürk",
                    authorUsername = "@ayse.ozturk",
                    authorAvatar = "https://i.pravatar.cc/150?img=20",
                    text = "Gitar çalan arkadaşlar çok başarılı, bu akşam mutlaka geleceğiz!",
                    timeAgo = "3 saat önce",
                    likes = 9
                ),
                PostComment(
                    id = "${postId}_c3",
                    authorName = "Canberk Özkan",
                    authorUsername = "@canberk.oz",
                    authorAvatar = "https://i.pravatar.cc/150?img=38",
                    text = "Cajon çalan arkadaş kimdi, ritim performansı harikaydı!",
                    timeAgo = "2 saat önce",
                    likes = 6
                )
            )

            // 9. Müzik Kulübü - Bahar Şenliği Seçmeleri (feed_post_text_muzik_duyuru)
            pId.contains("muzik_duyuru") || pId.contains("bahar_senligi") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Ali Yılmaz",
                    authorUsername = "@ali.yilmaz",
                    authorAvatar = "https://i.pravatar.cc/150?img=12",
                    text = "Bizim amatör rock grubu olarak başvuru yaptık! Seçmeler kaç dakika sürüyor?",
                    timeAgo = "4 saat önce",
                    likes = 10,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Müzik Kulübü",
                            authorUsername = "@muzik_kulubu",
                            authorAvatar = "https://picsum.photos/seed/club-muzik/200/200",
                            text = "Her gruba 2 şarkılık (yaklaşık 8 dakika) sahne süresi veriyoruz Ali.",
                            timeAgo = "3 saat önce",
                            likes = 5
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Selin Arslan",
                    authorUsername = "@selin.arslan",
                    authorAvatar = "https://i.pravatar.cc/150?img=25",
                    text = "Solo vokal için piyano eşliği sağlanıyor mu yoksa kendi altyapımızı mı getirmeliyiz?",
                    timeAgo = "2 saat önce",
                    likes = 7
                )
            )

            // 10. Mert Demir - 3D Lamba Renderı (feed_post_mert_1)
            pId.contains("mert_1") || pId.contains("render") || pId.contains("lamba") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Canberk Özkan",
                    authorUsername = "@canberk.oz",
                    authorAvatar = "https://i.pravatar.cc/150?img=38",
                    text = "KeyShot materyalleri çok gerçekçi olmuş, mat alüminyum dokusu tam oturmuş 💡",
                    timeAgo = "4 saat önce",
                    likes = 12,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Mert Demir",
                            authorUsername = "@mert.demir",
                            authorAvatar = "https://i.pravatar.cc/150?img=33",
                            text = "Teşekkürler Canberk, roughness ve bump mapping üzerinde bayağı uğraştım.",
                            timeAgo = "3 saat önce",
                            likes = 4
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Ece Yıldız",
                    authorUsername = "@ece.yildiz",
                    authorAvatar = "https://i.pravatar.cc/150?img=49",
                    text = "Mafsallı kolun hareket açısı kaç derece? Ergonomik açıdan mükemmel görünüyor.",
                    timeAgo = "2 saat önce",
                    likes = 8
                )
            )

            // 11. Doğa Sporları - Belgrad Ormanı (feed_post_6, mock_post_6)
            pId.contains("feed_post_6") || pId.contains("mock_post_6") || pId.contains("belgrad") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Elif Çelik",
                    authorUsername = "@elif.celik",
                    authorAvatar = "https://i.pravatar.cc/150?img=5",
                    text = "Kontenjan dolmadan formu doldurdum! Yanımıza ne almalıyız? 🌲",
                    timeAgo = "4 saat önce",
                    likes = 11,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Doğa Sporları Kulübü",
                            authorUsername = "@doga_kulubu",
                            authorAvatar = "https://picsum.photos/seed/club-doga/200/200",
                            text = "Kaymaz tabanlı ayakkabı, en az 1.5L su ve yağmurluk yeterli Elif!",
                            timeAgo = "3 saat önce",
                            likes = 6
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Burak Şahin",
                    authorUsername = "@burak.sahin",
                    authorAvatar = "https://i.pravatar.cc/150?img=59",
                    text = "Servis pazar sabahı hangi kapıdan hareket edecek?",
                    timeAgo = "2 saat önce",
                    likes = 5
                )
            )

            // 12. Elif Çelik - Kütüphane Vize Kampı (feed_post_elif_1)
            pId.contains("elif_1") || pId.contains("fizyoloji") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Ali Yılmaz",
                    authorUsername = "@ali.yilmaz",
                    authorAvatar = "https://i.pravatar.cc/150?img=12",
                    text = "Tıp fakültesinin kalın kitaplarını görünce mühendislik vizesine şükrettim 😂 Kolay gelsin Elif!",
                    timeAgo = "3 saat önce",
                    likes = 15,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Elif Çelik",
                            authorUsername = "@elif.celik",
                            authorAvatar = "https://i.pravatar.cc/150?img=5",
                            text = "Hahaha teşekkürler Ali, nöroanatomi slaytları bitmek bilmiyor 🙈",
                            timeAgo = "2 saat önce",
                            likes = 7
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Zeynep Kaya",
                    authorUsername = "@zeynep.kaya",
                    authorAvatar = "https://i.pravatar.cc/150?img=47",
                    text = "Kahve molası verirsen 1. kata in, maket yapıştırıcısının kokusundan kaçtım ben de ☕",
                    timeAgo = "2 saat önce",
                    likes = 9
                )
            )

            // 13. Ece Yıldız - Akıllı Saat Konsepti (feed_post_ece_1)
            pId.contains("ece_1") || pId.contains("akilli_saat") || pId.contains("saat") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Mert Demir",
                    authorUsername = "@mert.demir",
                    authorAvatar = "https://i.pravatar.cc/150?img=33",
                    text = "Kordon bağlantı mekanizması çok zarif olmuş ⌚ Hangi malzeme simülasyonunu kullandın?",
                    timeAgo = "3 saat önce",
                    likes = 10,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Ece Yıldız",
                            authorUsername = "@ece.yildiz",
                            authorAvatar = "https://i.pravatar.cc/150?img=49",
                            text = "Manyetik titanyum toka ve sıvı silikon kayış simüle ettim Mert!",
                            timeAgo = "2 saat önce",
                            likes = 5
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Burak Şahin",
                    authorUsername = "@burak.sahin",
                    authorAvatar = "https://i.pravatar.cc/150?img=59",
                    text = "Ekran parlaklığı ve pil ömrü hesaplamalarını da projeye ekleyecek misin?",
                    timeAgo = "1 saat önce",
                    likes = 6
                )
            )

            // 14. Otopark & Ücret Tartışması (-100 Puanlı Gönderi - feed_post_controversial_1)
            pId.contains("controversial") || pId.contains("otopark") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Burak Şahin",
                    authorUsername = "@burak.sahin",
                    authorAvatar = "https://i.pravatar.cc/150?img=59",
                    text = "Kesinlikle katılmıyorum! Anadolu yakasının uzak yerlerinden gelenler için araba tek seçenek. Önce toplu taşımayı çözmek lazım 👎",
                    timeAgo = "4 saat önce",
                    likes = 18,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Mert Demir",
                            authorUsername = "@mert.demir",
                            authorAvatar = "https://i.pravatar.cc/150?img=33",
                            text = "İşte toplanan bütçeyle ring ve ekspres servis sayısı 2 katına çıkarılsın deniyor Burak.",
                            timeAgo = "3 saat önce",
                            likes = -4
                        ),
                        PostComment(
                            id = "${postId}_c1_r2",
                            authorName = "Canberk Özkan",
                            authorUsername = "@canberk.oz",
                            authorAvatar = "https://i.pravatar.cc/150?img=38",
                            text = "Burak çok haklı, sabah 8:30 dersine toplu taşımayla yetişmek imkansız.",
                            timeAgo = "2 saat önce",
                            likes = 9
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Elif Çelik",
                    authorUsername = "@elif.celik",
                    authorAvatar = "https://i.pravatar.cc/150?img=5",
                    text = "Trafik konusunda haklısın ama öğrencilerden ücret almak yerine akademisyen otoparkları düzenlense daha adil olur.",
                    timeAgo = "2 saat önce",
                    likes = 11
                )
            )

            // 15. Kullanıcının Kendi Postu: Kadıköy'de Gün Batımı (user_post_101)
            pId.contains("user_post_101") || pId.contains("gunbatimi") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Mert Demir",
                    authorUsername = "@mert.demir",
                    authorAvatar = "https://i.pravatar.cc/150?img=33",
                    text = "Harika kare! 📸 Kadıköy rıhtımdan mı çektin yoksa Moda tarafından mı?",
                    timeAgo = "1 saat önce",
                    likes = 6,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Furkan Suncul",
                            authorUsername = "@furkanylmz",
                            authorAvatar = UserProfileResolver.getAvatarUrl(context, "Furkan Suncul", "@furkanylmz", isCurrentUser = true),
                            text = "Aynen Mert, rıhtımdan gün batımına 10 dakika kala yakaladım!",
                            timeAgo = "40 dk önce",
                            likes = 3,
                            isUserComment = true
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Zeynep Kaya",
                    authorUsername = "@zeynep.kaya",
                    authorAvatar = "https://i.pravatar.cc/150?img=47",
                    text = "ND filtre mi kullandın Furkan? Deniz çok pürüzsüz duruyor ✨",
                    timeAgo = "45 dk önce",
                    likes = 4
                )
            )

            // 16. Kullanıcının Kendi Postu: İlk Compose Uygulamam (user_post_102)
            pId.contains("user_post_102") || pId.contains("ilk compose") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Burak Şahin",
                    authorUsername = "@burak.sahin",
                    authorAvatar = "https://i.pravatar.cc/150?img=59",
                    text = "Tebrikler Furkan! Jetpack Compose ile declarative UI yazmak XML'e göre çok daha keyifli değil mi? 🚀",
                    timeAgo = "2 saat önce",
                    likes = 8,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Furkan Suncul",
                            authorUsername = "@furkanylmz",
                            authorAvatar = UserProfileResolver.getAvatarUrl(context, "Furkan Suncul", "@furkanylmz", isCurrentUser = true),
                            text = "Kesinlikle Burak! Recomposition mantığına alışınca kod çok daha temiz oluyor.",
                            timeAgo = "1 saat önce",
                            likes = 4,
                            isUserComment = true
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Elif Çelik",
                    authorUsername = "@elif.celik",
                    authorAvatar = "https://i.pravatar.cc/150?img=5",
                    text = "Eline sağlık Furkan, kampüs için çok faydalı bir uygulama olmuş 👏",
                    timeAgo = "1 saat önce",
                    likes = 5
                )
            )

            // 17. Kullanıcının Kendi Postu: Belgrad Ormanı (user_post_103)
            pId.contains("user_post_103") || (pId.contains("orman") && pId.contains("user_post")) -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Doğa Sporları Kulübü",
                    authorUsername = "@doga_kulubu",
                    authorAvatar = "https://picsum.photos/seed/club-doga/200/200",
                    text = "Gruptaki enerjin harikaydı Furkan! Bir sonraki parkurda da bekliyoruz 🌲",
                    timeAgo = "3 saat önce",
                    likes = 7
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Ali Yılmaz",
                    authorUsername = "@ali.yilmaz",
                    authorAvatar = "https://i.pravatar.cc/150?img=12",
                    text = "Göl kenarındaki fotoğrafın ışığı mükemmel çıkmış dostum!",
                    timeAgo = "2 saat önce",
                    likes = 4
                )
            )

            // 18. Kullanıcının Kendi Postu: Satranç Turnuvasında 3.'lük (user_post_104)
            pId.contains("user_post_104") || pId.contains("satranc") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Ali Yılmaz",
                    authorUsername = "@ali.yilmaz",
                    authorAvatar = "https://i.pravatar.cc/150?img=12",
                    text = "Kupayı hak ettin dostum! 5. turdaki vezir fedan maçın kırılma anıydı ♟️🏆",
                    timeAgo = "2 saat önce",
                    likes = 9,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Furkan Suncul",
                            authorUsername = "@furkanylmz",
                            authorAvatar = UserProfileResolver.getAvatarUrl(context, "Furkan Suncul", "@furkanylmz", isCurrentUser = true),
                            text = "Sağ ol Ali! Çok çekişmeli maçtı gerçekten, rövanşı bekliyorum.",
                            timeAgo = "1 saat önce",
                            likes = 3,
                            isUserComment = true
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Satranç Kulübü",
                    authorUsername = "@satranckulup",
                    authorAvatar = "https://picsum.photos/seed/club-satranc/200/200",
                    text = "Tebrikler Furkan! Bahar liginde de takımın vazgeçilmezisin.",
                    timeAgo = "1 saat önce",
                    likes = 6
                )
            )

            // 19. Tiyatro Kulübü - Hamlet Seçmeleri (post_4)
            pId.contains("post_4") || pId.contains("hamlet") || pId.contains("tiyatro") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Deniz Arda",
                    authorUsername = "@deniz.vcd",
                    authorAvatar = "https://i.pravatar.cc/150?img=60",
                    text = "Tirad metinlerini önceden mi ezberlememiz gerekiyor yoksa sahnede mi verilecek?",
                    timeAgo = "3 saat önce",
                    likes = 8,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Tiyatro Kulübü",
                            authorUsername = "@tiyatrokulup",
                            authorAvatar = "https://picsum.photos/seed/club-tiyatro/200/200",
                            text = "İki tiradı önceden ezberlemenizi, doğaçlama kısmını sahnede yapmanızı istiyoruz Deniz.",
                            timeAgo = "2 saat önce",
                            likes = 5
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Ayşe Öztürk",
                    authorUsername = "@ayse.ozturk",
                    authorAvatar = "https://i.pravatar.cc/150?img=20",
                    text = "Dekor ve kostüm ekibi için de başvurular açık mı?",
                    timeAgo = "2 saat önce",
                    likes = 4
                )
            )

            // 20. Girişimcilik Kulübü - Startup Pitch Günü (post_7)
            pId.contains("post_7") || pId.contains("pitch") || pId.contains("girisim") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Burak Şahin",
                    authorUsername = "@burak.sahin",
                    authorAvatar = "https://i.pravatar.cc/150?img=59",
                    text = "Sunum süresi 5 dakika mı yoksa soru-cevap dahil mi? Yatırımcı jürisinde kimler var?",
                    timeAgo = "3 saat önce",
                    likes = 9,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Girişimcilik Kulübü",
                            authorUsername = "@girisimkulup",
                            authorAvatar = "https://picsum.photos/seed/club-girisim/200/200",
                            text = "5 dakika sunum + 3 dakika jüri soru-cevap şeklinde Burak. Jüri listesi hikayelerimizde paylaşıldı!",
                            timeAgo = "2 saat önce",
                            likes = 6
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Ali Yılmaz",
                    authorUsername = "@ali.yilmaz",
                    authorAvatar = "https://i.pravatar.cc/150?img=12",
                    text = "Erken aşama fikirler için prototip şartı aranıyor mu?",
                    timeAgo = "1 saat önce",
                    likes = 5
                )
            )

            // 21. Sinema Kulübü - Kurosawa Haftası (post_8)
            pId.contains("post_8") || pId.contains("kurosawa") || pId.contains("sinema") -> listOf(
                PostComment(
                    id = "${postId}_c1",
                    authorName = "Deniz Arda",
                    authorUsername = "@deniz.vcd",
                    authorAvatar = "https://i.pravatar.cc/150?img=60",
                    text = "Yedi Samuray ve Rashomon gösterimleri hangi günlerde yapılacak?",
                    timeAgo = "4 saat önce",
                    likes = 7,
                    replies = mutableListOf(
                        PostComment(
                            id = "${postId}_c1_r1",
                            authorName = "Sinema Kulübü",
                            authorUsername = "@sinemakulup",
                            authorAvatar = "https://picsum.photos/seed/club-sinema/200/200",
                            text = "Pazartesi Rashomon, Çarşamba Yedi Samuray amfide gösterilecek Deniz!",
                            timeAgo = "3 saat önce",
                            likes = 5
                        )
                    )
                ),
                PostComment(
                    id = "${postId}_c2",
                    authorName = "Canberk Özkan",
                    authorUsername = "@canberk.oz",
                    authorAvatar = "https://i.pravatar.cc/150?img=38",
                    text = "Film sonrası sinema eleştirmeni hocamızla söyleşi olacak mı?",
                    timeAgo = "2 saat önce",
                    likes = 4
                )
            )

            // 22. Diğer Tüm Postlar için Dinamik, Posta Özel Benzersiz Yorumlar
            else -> {
                val hash = Math.abs(postId.hashCode())
                listOf(
                    PostComment(
                        id = "${postId}_c1",
                        authorName = "Ali Yılmaz",
                        authorUsername = "@ali.yilmaz",
                        authorAvatar = "https://i.pravatar.cc/150?img=12",
                        text = "Konu çok dikkat çekici, detayları incelemek harika oldu elinize sağlık! 👍",
                        timeAgo = "${(hash % 4) + 1} saat önce",
                        likes = (hash % 10) + 3,
                        replies = mutableListOf(
                            PostComment(
                                id = "${postId}_c1_r1",
                                authorName = "Zeynep Kaya",
                                authorUsername = "@zeynep.kaya",
                                authorAvatar = "https://i.pravatar.cc/150?img=47",
                                text = "Ali'ye katılıyorum, bu alanda daha fazla paylaşım görmek isteriz ✨",
                                timeAgo = "${(hash % 3) + 1} saat önce",
                                likes = (hash % 6) + 2
                            )
                        )
                    ),
                    PostComment(
                        id = "${postId}_c2",
                        authorName = "Elif Çelik",
                        authorUsername = "@elif.celik",
                        authorAvatar = "https://i.pravatar.cc/150?img=5",
                        text = "Harika bir içerik, kampüs için çok faydalı olmuş 👏",
                        timeAgo = "45 dk önce",
                        likes = (hash % 8) + 1
                    )
                )
            }
        }
    }
}
