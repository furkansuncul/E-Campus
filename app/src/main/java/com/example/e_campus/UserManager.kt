package com.example.e_campus

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class User(
    val fullName: String,
    val email: String,
    val password: String
)

data class UserProfileData(
    val id: String,
    val name: String,
    val username: String,
    val email: String = "",
    val department: String,
    val bio: String,
    val avatarUrl: String,
    val coverUrl: String,
    val followerCount: Int = 120,
    val followingCount: Int = 85,
    val isRegisteredUser: Boolean = false
)

class UserManager(context: Context) {
    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ecampus_user_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_PASSWORD = "password"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_REGISTERED_USERS_JSON = "registered_users_list_json"
        private const val KEY_ACCOUNTS_JSON = "registered_accounts_credentials_json"
        private const val KEY_ACTIVE_ACCOUNT_EMAIL = "active_account_email"
        private const val KEY_FOLLOWED_USERS = "followed_user_ids_set"

        val defaultCampusUsers = listOf(
            UserProfileData(
                id = "user_ali",
                name = "Ali Yılmaz",
                username = "@ali.yilmaz",
                department = "Bilgisayar Mühendisliği 3. Sınıf",
                bio = "Yeditepe CS • Android & Kotlin sevdalısı 💻 Kampüs etkinliklerinde görüşelim!",
                avatarUrl = "https://i.pravatar.cc/150?img=12",
                coverUrl = "https://picsum.photos/seed/user-ali-cover/600/400",
                followerCount = 312,
                followingCount = 145
            ),
            UserProfileData(
                id = "user_zeynep",
                name = "Zeynep Kaya",
                username = "@zeynep.kaya",
                department = "Mimarlık Fakültesi 4. Sınıf",
                bio = "Mimarlık stüdyosunda sabahlayanlar kulübü başkanı 📐☕ Tasarım ve sanat tutkunu.",
                avatarUrl = "https://i.pravatar.cc/150?img=47",
                coverUrl = "https://picsum.photos/seed/user-zeynep-cover/600/400",
                followerCount = 428,
                followingCount = 190
            ),
            UserProfileData(
                id = "user_mert",
                name = "Mert Demir",
                username = "@mert.demir",
                department = "Endüstriyel Tasarım 2. Sınıf",
                bio = "3D modelleme, render ve ergonomi çalışmaları ✏️ Kampüste kahveye her zaman varım.",
                avatarUrl = "https://i.pravatar.cc/150?img=33",
                coverUrl = "https://picsum.photos/seed/user-mert-cover/600/400",
                followerCount = 195,
                followingCount = 110
            ),
            UserProfileData(
                id = "user_elif",
                name = "Elif Çelik",
                username = "@elif.celik",
                department = "Tıp Fakültesi 3. Sınıf",
                bio = "Geleceğin hekimi 🩺 Stetoskop, notlar ve bolca kahve. Doğa sporları kulübü üyesi 🌲",
                avatarUrl = "https://i.pravatar.cc/150?img=5",
                coverUrl = "https://picsum.photos/seed/user-elif-cover/600/400",
                followerCount = 280,
                followingCount = 95
            ),
            UserProfileData(
                id = "user_burak",
                name = "Burak Şahin",
                username = "@burak.sahin",
                department = "Görsel İletişim Tasarımı",
                bio = "Grafik tasarım, UI/UX ve hareketli grafikler 🎨 Fotoğrafçılık kulübü yönetim kurulu.",
                avatarUrl = "https://i.pravatar.cc/150?img=59",
                coverUrl = "https://picsum.photos/seed/user-burak-cover/600/400",
                followerCount = 230,
                followingCount = 135
            ),
            UserProfileData(
                id = "user_selin",
                name = "Selin Arslan",
                username = "@selin.arslan",
                department = "Psikoloji Bölümü",
                bio = "Bilişsel psikoloji araştırmacısı 🧠 Kitaplar, kahve ve kampüs kedileri.",
                avatarUrl = "https://i.pravatar.cc/150?img=25",
                coverUrl = "https://picsum.photos/seed/user-selin-cover/600/400",
                followerCount = 310,
                followingCount = 160
            ),
            UserProfileData(
                id = "user_can",
                name = "Can Yıldırım",
                username = "@can.yildirim",
                department = "Hukuk Fakültesi",
                bio = "Münazara ve uluslararası hukuk ⚖️ Savunma sanatı ve hitabet seminerleri.",
                avatarUrl = "https://i.pravatar.cc/150?img=68",
                coverUrl = "https://picsum.photos/seed/user-can-cover/600/400",
                followerCount = 175,
                followingCount = 80
            ),
            UserProfileData(
                id = "user_ayse",
                name = "Ayşe Öztürk",
                username = "@ayse.ozturk",
                department = "Diş Hekimliği",
                bio = "Gülüş tasarımı ve klinik staj günleri 🦷 Girişimcilik kulübü üyesi 💡",
                avatarUrl = "https://i.pravatar.cc/150?img=20",
                coverUrl = "https://picsum.photos/seed/user-ayse-cover/600/400",
                followerCount = 245,
                followingCount = 115
            ),
            UserProfileData(
                id = "user_ece",
                name = "Ece Yıldız",
                username = "@ece.yildiz",
                department = "Endüstriyel Tasarım 3. Sınıf",
                bio = "Giyilebilir teknoloji ve akıllı ürün konseptleri ⌚ Yeni fikirleri tartışalım!",
                avatarUrl = "https://i.pravatar.cc/150?img=24",
                coverUrl = "https://picsum.photos/seed/user-ece-cover/600/400",
                followerCount = 380,
                followingCount = 170
            ),
            UserProfileData(
                id = "user_canberk",
                name = "Canberk Özkan",
                username = "@canberk.oz",
                department = "Mimarlık Fakültesi",
                bio = "Parametrik tasarım ve maket atölyesi 🏛️ 36 saat uykusuz proje jürileri.",
                avatarUrl = "https://i.pravatar.cc/150?img=38",
                coverUrl = "https://picsum.photos/seed/user-canberk-cover/600/400",
                followerCount = 215,
                followingCount = 105
            ),
            UserProfileData(
                id = "user_merve",
                name = "Merve Aydın",
                username = "@merve.bio",
                department = "Genetik ve Biyomühendislik",
                bio = "Moleküler biyoloji ve hücre kültürü 🔬 Bilim üretmek en büyük tutkum.",
                avatarUrl = "https://i.pravatar.cc/150?img=49",
                coverUrl = "https://picsum.photos/seed/user-merve-cover/600/400",
                followerCount = 290,
                followingCount = 125
            ),
            UserProfileData(
                id = "user_deniz",
                name = "Deniz Arda",
                username = "@deniz.vcd",
                department = "Görsel İletişim 2. Sınıf",
                bio = "Tipografi, harf sanatı ve serigrafi baskı 🖋️ Kütüphane fuaye sergimi ziyaret edin!",
                avatarUrl = "https://i.pravatar.cc/150?img=60",
                coverUrl = "https://picsum.photos/seed/user-deniz-cover/600/400",
                followerCount = 185,
                followingCount = 90
            )
        )
    }

    // -------------------------------------------------------------
    // Kullanıcı Kayıt & Çoklu Hesap Oturum İşlemleri
    // -------------------------------------------------------------
    fun getAllAccounts(): List<User> {
        val list = mutableListOf<User>()
        val jsonStr = prefs.getString(KEY_ACCOUNTS_JSON, null)
        if (!jsonStr.isNullOrBlank()) {
            try {
                val jsonArray = JSONArray(jsonStr)
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val email = obj.optString("email", "").trim().lowercase(Locale.getDefault())
                    val fullName = obj.optString("fullName", "").trim()
                    val password = obj.optString("password", "")
                    if (email.isNotBlank()) {
                        list.add(User(fullName = fullName, email = email, password = password))
                    }
                }
            } catch (_: Exception) {
            }
        }

        val legacy = getSavedUser()
        if (legacy != null) {
            val legacyEmail = legacy.email.trim().lowercase(Locale.getDefault())
            if (legacyEmail.isNotBlank() && list.none { it.email.equals(legacyEmail, ignoreCase = true) }) {
                list.add(legacy.copy(email = legacyEmail))
            }
        }
        return list
    }

    private fun saveAllAccounts(accounts: List<User>) {
        val jsonArray = JSONArray()
        for (account in accounts) {
            val obj = JSONObject()
            obj.put("fullName", account.fullName)
            obj.put("email", account.email.trim().lowercase(Locale.getDefault()))
            obj.put("password", account.password)
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_ACCOUNTS_JSON, jsonArray.toString()).apply()
    }

    fun isEmailRegistered(email: String): Boolean {
        val normalized = email.trim().lowercase(Locale.getDefault())
        if (normalized.isBlank()) return false
        return getAllAccounts().any { it.email.equals(normalized, ignoreCase = true) }
    }

    fun getActiveUser(): User? {
        val activeEmail = prefs.getString(KEY_ACTIVE_ACCOUNT_EMAIL, null)
            ?.trim()
            ?.lowercase(Locale.getDefault())
            ?.ifBlank { null }
        val accounts = getAllAccounts()
        if (activeEmail != null) {
            accounts.firstOrNull { it.email.equals(activeEmail, ignoreCase = true) }?.let { return it }
        }
        return if (isLoggedIn()) getSavedUser() else null
    }

    fun getActiveAccountKey(): String {
        return getActiveUser()?.email?.trim()?.lowercase(Locale.getDefault())?.ifBlank { null } ?: "default"
    }

    fun getUserByEmail(email: String): UserProfileData? {
        val normalized = email.trim().lowercase(Locale.getDefault())
        if (normalized.isBlank()) return null
        return getRegisteredUsers().firstOrNull { it.email.equals(normalized, ignoreCase = true) }
    }

    fun updateRegisteredUserProfile(
        email: String,
        name: String? = null,
        username: String? = null,
        bio: String? = null,
        avatarUrl: String? = null,
        coverUrl: String? = null
    ) {
        val normalized = email.trim().lowercase(Locale.getDefault())
        if (normalized.isBlank() || normalized == "default") return

        val registeredList = getRegisteredUsers().toMutableList()
        val idx = registeredList.indexOfFirst { it.email.equals(normalized, ignoreCase = true) }
        if (idx != -1) {
            val current = registeredList[idx]
            val formattedHandle = username?.let { if (it.startsWith("@")) it else "@$it" }
            registeredList[idx] = current.copy(
                name = name?.trim()?.ifBlank { current.name } ?: current.name,
                username = formattedHandle?.ifBlank { current.username } ?: current.username,
                bio = bio ?: current.bio,
                avatarUrl = avatarUrl?.ifBlank { current.avatarUrl } ?: current.avatarUrl,
                coverUrl = coverUrl?.ifBlank { current.coverUrl } ?: current.coverUrl
            )
            saveRegisteredUsers(registeredList)
        }

        if (!name.isNullOrBlank()) {
            val trimmedName = name.trim()
            val accounts = getAllAccounts().toMutableList()
            val accIdx = accounts.indexOfFirst { it.email.equals(normalized, ignoreCase = true) }
            if (accIdx != -1) {
                accounts[accIdx] = accounts[accIdx].copy(fullName = trimmedName)
                saveAllAccounts(accounts)
            }
            if (getActiveAccountKey().equals(normalized, ignoreCase = true)) {
                prefs.edit().putString(KEY_FULL_NAME, trimmedName).apply()
            }
        }
    }

    fun registerUser(fullName: String, email: String, password: String): Boolean {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim().lowercase(Locale.getDefault())
        if (trimmedName.isBlank() || trimmedEmail.isBlank()) return false

        if (isEmailRegistered(trimmedEmail)) {
            return false
        }

        // 1. Çoklu hesap kayıt defterine ekle
        val accounts = getAllAccounts().toMutableList()
        val newAccount = User(fullName = trimmedName, email = trimmedEmail, password = password)
        accounts.add(newAccount)
        saveAllAccounts(accounts)

        // Login ekranında son girilen bilgi olarak ön doldurma kolaylığı sağla (eski hesapları silmeden)
        prefs.edit()
            .putString(KEY_FULL_NAME, trimmedName)
            .putString(KEY_EMAIL, trimmedEmail)
            .putString(KEY_PASSWORD, password)
            .apply()

        // 2. Yeni kullanıcıyı tüm kullanıcıların profil veritabanına ekle
        val registeredList = getRegisteredUsers().toMutableList()
        val baseHandle = generateUsername(trimmedName).ifBlank { "student" }
        var candidateHandle = baseHandle
        var suffix = 2
        while (registeredList.any {
                it.username.removePrefix("@").equals(candidateHandle, ignoreCase = true)
            }
        ) {
            candidateHandle = "${baseHandle}${suffix}"
            suffix++
        }

        val avatarSeed = (registeredList.size * 7 + 13) % 70 + 1
        val newProfile = UserProfileData(
            id = "reg_user_${System.currentTimeMillis()}_${accounts.size}",
            name = trimmedName,
            username = "@$candidateHandle",
            email = trimmedEmail,
            department = "Yeditepe Öğrencisi • Yeni Üye 🎓",
            bio = "Merhaba! ECampus'e yeni katıldım. Kampüs etkinliklerini, dersleri ve kulüpleri keşfediyorum ✨",
            avatarUrl = "https://i.pravatar.cc/150?img=$avatarSeed",
            coverUrl = "https://picsum.photos/seed/cover-$candidateHandle/600/400",
            followerCount = 1,
            followingCount = 0,
            isRegisteredUser = true
        )

        val existingIndex = registeredList.indexOfFirst { it.email.equals(trimmedEmail, ignoreCase = true) }
        if (existingIndex != -1) {
            registeredList[existingIndex] = newProfile
        } else {
            registeredList.add(0, newProfile)
        }
        saveRegisteredUsers(registeredList)

        // 3. Bu yeni hesap için tamamen izole profil, topluluk ve gönderi alanı oluştur
        ProfileDataManager(appContext).initializeNewAccountProfile(
            accountKey = trimmedEmail,
            name = trimmedName,
            username = newProfile.username,
            bio = newProfile.bio,
            avatarUrl = newProfile.avatarUrl,
            coverUrl = newProfile.coverUrl
        )
        return true
    }

    private fun generateUsername(fullName: String): String {
        return fullName.lowercase(Locale.getDefault())
            .replace("ı", "i")
            .replace("ğ", "g")
            .replace("ü", "u")
            .replace("ş", "s")
            .replace("ö", "o")
            .replace("ç", "c")
            .replace(Regex("[^a-z0-9]"), ".")
            .trim('.')
    }

    fun getSavedUser(): User? {
        val name = prefs.getString(KEY_FULL_NAME, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val password = prefs.getString(KEY_PASSWORD, null) ?: return null
        return User(fullName = name, email = email, password = password)
    }

    fun validateLogin(email: String, password: String): Boolean {
        val normalized = email.trim().lowercase(Locale.getDefault())
        return getAllAccounts().any {
            it.email.equals(normalized, ignoreCase = true) && it.password == password
        }
    }

    fun authenticateAndLogin(email: String, password: String, rememberMe: Boolean): User? {
        val normalized = email.trim().lowercase(Locale.getDefault())
        val matched = getAllAccounts().firstOrNull {
            it.email.equals(normalized, ignoreCase = true) && it.password == password
        } ?: return null

        prefs.edit()
            .putString(KEY_ACTIVE_ACCOUNT_EMAIL, matched.email)
            .putString(KEY_FULL_NAME, matched.fullName)
            .putString(KEY_EMAIL, matched.email)
            .putString(KEY_PASSWORD, matched.password)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putBoolean(KEY_REMEMBER_ME, rememberMe)
            .apply()

        ProfileDataManager(appContext).ensureAccountInitialized(matched)
        PostInteractionManager.notifyInteractionChanged()
        return matched
    }

    fun setLoggedIn(loggedIn: Boolean) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, loggedIn).apply()
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun setRememberMe(remember: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBER_ME, remember).apply()
    }

    fun isRememberMe(): Boolean {
        return prefs.getBoolean(KEY_REMEMBER_ME, false)
    }

    fun logout() {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .remove(KEY_ACTIVE_ACCOUNT_EMAIL)
            .apply()
        PostInteractionManager.notifyInteractionChanged()
    }

    // -------------------------------------------------------------
    // Kayıtlı Kullanıcılar Listesi (Kalıcı JSON)
    // -------------------------------------------------------------
    fun getRegisteredUsers(): List<UserProfileData> {
        val jsonStr = prefs.getString(KEY_REGISTERED_USERS_JSON, null) ?: return emptyList()
        return try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<UserProfileData>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    UserProfileData(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        username = obj.getString("username"),
                        email = obj.optString("email", ""),
                        department = obj.optString("department", "Yeditepe Öğrencisi 🎓"),
                        bio = obj.optString("bio", ""),
                        avatarUrl = obj.getString("avatarUrl"),
                        coverUrl = obj.getString("coverUrl"),
                        followerCount = obj.optInt("followerCount", 1),
                        followingCount = obj.optInt("followingCount", 4),
                        isRegisteredUser = true
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveRegisteredUsers(users: List<UserProfileData>) {
        val jsonArray = JSONArray()
        for (u in users) {
            val obj = JSONObject()
            obj.put("id", u.id)
            obj.put("name", u.name)
            obj.put("username", u.username)
            obj.put("email", u.email)
            obj.put("department", u.department)
            obj.put("bio", u.bio)
            obj.put("avatarUrl", u.avatarUrl)
            obj.put("coverUrl", u.coverUrl)
            obj.put("followerCount", u.followerCount)
            obj.put("followingCount", u.followingCount)
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_REGISTERED_USERS_JSON, jsonArray.toString()).apply()
    }

    // -------------------------------------------------------------
    // Tüm Kullanıcılar: Kayıt Olanlar + Yerleşik Kampüs Öğrencileri
    // -------------------------------------------------------------
    fun getAllUsers(): List<UserProfileData> {
        val registered = getRegisteredUsers()
        val registeredNames = registered.map { it.name.lowercase(Locale.getDefault()) }.toSet()
        val nonDuplicatedDefaults = defaultCampusUsers.filterNot {
            registeredNames.contains(it.name.lowercase(Locale.getDefault()))
        }
        return registered + nonDuplicatedDefaults
    }

    fun getUserByName(name: String): UserProfileData? {
        val clean = name.trim().lowercase(Locale.getDefault())
        return getAllUsers().firstOrNull {
            it.name.lowercase(Locale.getDefault()) == clean ||
            it.name.lowercase(Locale.getDefault()).contains(clean) ||
            clean.contains(it.name.lowercase(Locale.getDefault())) ||
            it.username.lowercase(Locale.getDefault()).replace("@", "") == clean.replace("@", "")
        }
    }

    fun getUserById(id: String): UserProfileData? {
        return getAllUsers().firstOrNull { it.id == id }
    }

    // -------------------------------------------------------------
    // Kullanıcı Takip Etme / Takipten Çıkma (Kalıcı SharedPreferences)
    // -------------------------------------------------------------
    private fun followedUsersPrefKey(): String = "${KEY_FOLLOWED_USERS}_${getActiveAccountKey()}"

    fun getFollowedUserIds(): Set<String> {
        val defaultFollowed = if (getActiveAccountKey() == "default") {
            setOf("user_ali", "user_zeynep", "user_mert", "user_elif")
        } else {
            emptySet()
        }
        return prefs.getStringSet(followedUsersPrefKey(), defaultFollowed)?.toSet() ?: defaultFollowed
    }

    fun isUserFollowed(userId: String): Boolean {
        return getFollowedUserIds().contains(userId)
    }

    fun toggleFollowUser(userId: String): Boolean {
        val current = getFollowedUserIds().toMutableSet()
        val isNowFollowed = if (current.contains(userId)) {
            current.remove(userId)
            false
        } else {
            current.add(userId)
            true
        }
        prefs.edit().putStringSet(followedUsersPrefKey(), current).apply()
        return isNowFollowed
    }

    // Kullanıcıya ait topluluk gönderileri
    fun getUserPosts(user: UserProfileData): List<MockPost> {
        val clubFoto = mockClubs[0]
        val clubYazilim = mockClubs[1]
        val clubMuzik = mockClubs[2]
        val clubSportify = mockClubs[10]
        val clubYugda = mockClubs[11]

        val rawPosts = if (user.isRegisteredUser) {
            listOf(
                MockPost(
                    id = user.id.hashCode() + 1,
                    club = clubYazilim,
                    title = "ECampus'e Hoş Bulduk! 🎓",
                    description = "Kampüs topluluklarına ve etkinliklerine katıldım. Hepinize selamlar!",
                    date = "Yeni Paylaşıldı",
                    imageUrl = user.coverUrl,
                    likes = 42,
                    comments = 8
                )
            )
        } else {
            when (user.name) {
                "Ali Yılmaz" -> listOf(
                    MockPost(301, clubYazilim, "Kotlin & Jetpack Compose Çalıştayı", "Atölyemizde harika bir gün geçirdik. Katılan herkese teşekkürler!", "Dün", "https://picsum.photos/seed/post-ali-1/600/400", 185, 24),
                    MockPost(302, clubSportify, "Akşam Basketbol & Koşu Buluşması 🏀", "Sportify ile sahada buluşuyoruz, tüm arkadaşları bekleriz!", "3 gün önce", "https://picsum.photos/seed/sportify-3x3/600/400", 140, 16)
                )
                "Zeynep Kaya" -> listOf(
                    MockPost(303, clubFoto, "Sonbahar Fotoğraf Sergisi", "Karanlık odada basılan fotoğraflarımız fuayede sergileniyor 📸", "2 gün önce", "https://picsum.photos/seed/post-zeynep-1/600/400", 230, 31),
                    MockPost(304, clubYugda, "3D Tasarım & Modelleme Çalışması 📐", "Jüri ve game jam öncesi son tasarım çalışmaları bitti!", "5 gün önce", "https://picsum.photos/seed/post-zeynep-2/600/400", 195, 22)
                )
                "Ece Yıldız" -> listOf(
                    MockPost(305, clubYazilim, "Giyilebilir Teknoloji Konseptim ⌚", "Son 3 aydır üzerinde çalıştığım akıllı saat modellemesi bitti. Render detayları yayında!", "4 gün önce", "https://picsum.photos/seed/post-ece-1/600/400", 310, 45)
                )
                "Canberk Özkan" -> listOf(
                    MockPost(306, clubFoto, "Jüri Öncesi Son Maket Sabahlaması 🏛️", "36 saattir ayaktayız ama proje maketi nihayet bitti. Kahve bağışçıları aranıyor!", "5 gün önce", "https://picsum.photos/seed/post-canberk-1/600/400", 240, 28)
                )
                "Merve Aydın" -> listOf(
                    MockPost(307, clubYazilim, "Hücre Kültürü Laboratuvarı Gözlemleri 🔬", "Floresan mikroskobu altında protein ekspresyonunu ilk kez net yakaladık ✨", "1 hafta önce", "https://picsum.photos/seed/post-merve-1/600/400", 275, 33)
                )
                "Deniz Arda" -> listOf(
                    MockPost(308, clubMuzik, "Kütüphane Fuayesinde Tipografi Sergim 🖋️", "El yapımı harf tasarımlarımı görmek isteyen herkesi bu hafta kütüphaneye beklerim.", "1 hafta önce", "https://picsum.photos/seed/post-deniz-1/600/400", 190, 18)
                )
                else -> listOf(
                    MockPost(
                        id = user.id.hashCode() + 2,
                        club = clubSportify,
                        title = "${user.name} ile Kampüs Günleri",
                        description = "Güneşli bir kampüs gününde ders aralarındaki en güzel anlar ☀️📚",
                        date = "Bu Hafta",
                        imageUrl = user.coverUrl,
                        likes = 115,
                        comments = 14
                    )
                )
            }
        }
        return rawPosts.map { it.copy(isClubPost = true) }
    }
}
