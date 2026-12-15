package com.example.e_campus

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class PersistedClubMember(
    val identifier: String,
    val handle: String,
    val name: String,
    val avatarUrl: String,
    val isAdmin: Boolean,
    val isModerator: Boolean,
    val isCurrentUser: Boolean
)

// =====================================================================
// PROFİL VE KULLANICI VERİLERİ YÖNETİCİSİ (HESAP BAZLI İZOLE KALICILIK)
// =====================================================================
class ProfileDataManager(context: Context) {
    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("ecampus_profile_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_INITIALIZED = "account_initialized"
        private const val KEY_NAME = "user_name"
        private const val KEY_USERNAME = "user_handle"
        private const val KEY_BIO = "user_bio"
        private const val KEY_AVATAR = "user_avatar"
        private const val KEY_COVER = "user_cover"
        private const val KEY_POSTS_JSON = "user_posts_json"
        private const val KEY_FOLLOWED_CLUBS = "followed_club_ids"
        private const val KEY_JOINED_CLUBS = "joined_club_ids_set"
        private const val KEY_CUSTOM_CLUBS_JSON = "custom_clubs_json"
        private const val KEY_CLUB_ADMINS_JSON = "club_admins_json"
        private const val KEY_CLUB_MODERATORS_JSON = "club_moderators_json"
        private const val KEY_CLUB_REMOVED_MEMBERS_JSON = "club_removed_members_json"
        private const val KEY_KNOWN_ACCOUNT_KEYS = "known_account_keys_set"
    }

    fun getCurrentAccountKey(): String {
        return UserManager(appContext).getActiveAccountKey()
    }

    private fun prefNameForAccount(accountKey: String): String {
        val normalized = accountKey.trim().lowercase(Locale.getDefault())
        if (normalized.isBlank() || normalized == "default") {
            return "ecampus_profile_prefs"
        }
        val clean = normalized.replace(Regex("[^a-z0-9]"), "_").take(32)
        val hash = normalized.hashCode().toUInt().toString(16)
        return "ecampus_acct_${clean}_$hash"
    }

    private fun accountPrefs(accountKey: String = getCurrentAccountKey()): SharedPreferences {
        return appContext.getSharedPreferences(prefNameForAccount(accountKey), Context.MODE_PRIVATE)
    }

    private fun registerKnownAccountKey(accountKey: String) {
        val normalized = accountKey.trim().lowercase(Locale.getDefault())
        if (normalized.isBlank()) return
        val current = (prefs.getStringSet(KEY_KNOWN_ACCOUNT_KEYS, emptySet()) ?: emptySet()).toMutableSet()
        if (!current.contains(normalized)) {
            current.add(normalized)
            prefs.edit().putStringSet(KEY_KNOWN_ACCOUNT_KEYS, current).apply()
        }
    }

    fun initializeNewAccountProfile(
        accountKey: String,
        name: String,
        username: String,
        bio: String,
        avatarUrl: String,
        coverUrl: String
    ) {
        val normalized = accountKey.trim().lowercase(Locale.getDefault())
        if (normalized.isBlank()) return
        registerKnownAccountKey(normalized)
        val formattedHandle = if (username.startsWith("@")) username else "@$username"
        accountPrefs(normalized).edit()
            .putBoolean(KEY_INITIALIZED, true)
            .putString(KEY_NAME, name.trim())
            .putString(KEY_USERNAME, formattedHandle)
            .putString(KEY_BIO, bio)
            .putString(KEY_AVATAR, avatarUrl)
            .putString(KEY_COVER, coverUrl)
            .putString(KEY_POSTS_JSON, "[]")
            .putStringSet(KEY_FOLLOWED_CLUBS, emptySet())
            .putStringSet(KEY_JOINED_CLUBS, emptySet())
            .apply()
    }

    fun ensureAccountInitialized(user: User) {
        val normalized = user.email.trim().lowercase(Locale.getDefault())
        if (normalized.isBlank() || normalized == "default") return
        registerKnownAccountKey(normalized)
        val ap = accountPrefs(normalized)
        if (!ap.getBoolean(KEY_INITIALIZED, false)) {
            val registered = UserManager(appContext).getUserByEmail(normalized)
            val fallbackHandle = "@" + user.fullName.lowercase(Locale.getDefault())
                .replace("ı", "i").replace("ğ", "g").replace("ü", "u")
                .replace("ş", "s").replace("ö", "o").replace("ç", "c")
                .replace(Regex("[^a-z0-9]"), ".").trim('.').ifBlank { "student" }
            initializeNewAccountProfile(
                accountKey = normalized,
                name = registered?.name ?: user.fullName,
                username = registered?.username ?: fallbackHandle,
                bio = registered?.bio
                    ?: "Merhaba! ECampus'e yeni katıldım. Kampüs etkinliklerini ve toplulukları keşfediyorum ✨",
                avatarUrl = registered?.avatarUrl ?: "https://i.pravatar.cc/150?img=15",
                coverUrl = registered?.coverUrl ?: "https://picsum.photos/seed/cover-${fallbackHandle.removePrefix("@")}/600/400"
            )
        }
    }

    // -------------------------------------------------------------
    // 1. Profil Bilgileri (Kapak, Avatar, İsim, Bio)
    // -------------------------------------------------------------
    fun getUserName(defaultName: String = "Furkan Suncul"): String {
        val key = getCurrentAccountKey()
        val ap = accountPrefs(key)
        val stored = ap.getString(KEY_NAME, null)
        if (!stored.isNullOrBlank()) return stored
        if (key != "default") {
            val activeName = UserManager(appContext).getActiveUser()?.fullName
            if (!activeName.isNullOrBlank()) return activeName
        }
        return defaultName
    }

    fun getUserHandle(): String {
        val key = getCurrentAccountKey()
        val ap = accountPrefs(key)
        val stored = ap.getString(KEY_USERNAME, null)
        if (!stored.isNullOrBlank()) return stored
        if (key != "default") {
            val reg = UserManager(appContext).getUserByEmail(key)
            if (reg != null && reg.username.isNotBlank()) return reg.username
        }
        return "@furkanylmz"
    }

    fun getUserBio(): String {
        val key = getCurrentAccountKey()
        val ap = accountPrefs(key)
        val stored = ap.getString(KEY_BIO, null)
        if (stored != null) return stored
        if (key != "default") {
            return "Merhaba! ECampus'e yeni katıldım. Kampüs etkinliklerini, dersleri ve kulüpleri keşfediyorum ✨"
        }
        return "Bilgisayar Mühendisliği 3. sınıf • Fotoğraf ve yazılım meraklısı 📷💻"
    }

    fun getAvatarUrl(): String {
        val key = getCurrentAccountKey()
        val ap = accountPrefs(key)
        val stored = ap.getString(KEY_AVATAR, null)
        if (!stored.isNullOrBlank()) return stored
        if (key != "default") {
            val reg = UserManager(appContext).getUserByEmail(key)
            if (reg != null && reg.avatarUrl.isNotBlank()) return reg.avatarUrl
        }
        return "https://i.pravatar.cc/150?img=15"
    }

    fun getCoverUrl(): String {
        val key = getCurrentAccountKey()
        val ap = accountPrefs(key)
        val stored = ap.getString(KEY_COVER, null)
        if (!stored.isNullOrBlank()) return stored
        if (key != "default") {
            val reg = UserManager(appContext).getUserByEmail(key)
            if (reg != null && reg.coverUrl.isNotBlank()) return reg.coverUrl
        }
        return "https://picsum.photos/seed/profil-kapak/600/400"
    }

    fun updateProfile(
        name: String? = null,
        bio: String? = null,
        avatarUrl: String? = null,
        coverUrl: String? = null,
        username: String? = null
    ) {
        val accountKey = getCurrentAccountKey()
        registerKnownAccountKey(accountKey)
        val editor = accountPrefs(accountKey).edit().putBoolean(KEY_INITIALIZED, true)
        name?.let { editor.putString(KEY_NAME, it) }
        bio?.let { editor.putString(KEY_BIO, it) }
        avatarUrl?.let { editor.putString(KEY_AVATAR, it) }
        coverUrl?.let { editor.putString(KEY_COVER, it) }
        username?.let {
            val formatted = if (it.startsWith("@")) it else "@$it"
            editor.putString(KEY_USERNAME, formatted)
        }
        editor.apply()

        UserManager(appContext).updateRegisteredUserProfile(
            email = accountKey,
            name = name,
            username = username,
            bio = bio,
            avatarUrl = avatarUrl,
            coverUrl = coverUrl
        )
        PostInteractionManager.notifyInteractionChanged()
    }

    // -------------------------------------------------------------
    // 2. Kullanıcının Kendi Gönderileri ve Kampüs Geneli Gönderiler
    // -------------------------------------------------------------
    fun getUserPosts(): List<MockPost> {
        return getPostsForAccount(getCurrentAccountKey())
    }

    fun getPostsForAccount(accountKey: String): List<MockPost> {
        val normalized = accountKey.trim().lowercase(Locale.getDefault()).ifBlank { "default" }
        val ap = accountPrefs(normalized)
        val jsonString = ap.getString(KEY_POSTS_JSON, null)
        if (jsonString.isNullOrBlank()) {
            if (normalized == "default" && !ap.getBoolean(KEY_INITIALIZED, false)) {
                saveUserPosts(mockUserPosts)
                return mockUserPosts
            }
            return emptyList()
        }

        val registeredProfile = if (normalized != "default") {
            UserManager(appContext).getUserByEmail(normalized)
        } else {
            null
        }
        val fallbackName = ap.getString(KEY_NAME, null) ?: registeredProfile?.name ?: "Furkan Suncul"
        val fallbackHandle = ap.getString(KEY_USERNAME, null) ?: registeredProfile?.username ?: "@furkanylmz"
        val fallbackAvatar = ap.getString(KEY_AVATAR, null) ?: registeredProfile?.avatarUrl ?: "https://i.pravatar.cc/150?img=15"
        val allClubs = getAllClubs()

        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<MockPost>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val clubId = obj.optInt("clubId", 1)
                val targetClub = allClubs.find { it.id == clubId } ?: mockClubs[0]
                val privacyName = obj.optString("privacy", PostPrivacy.EVERYONE.name)
                val privacy = try { PostPrivacy.valueOf(privacyName) } catch (_: Exception) { PostPrivacy.EVERYONE }
                val excludedArray = obj.optJSONArray("excludedUserNames") ?: JSONArray()
                val excludedList = mutableListOf<String>()
                for (j in 0 until excludedArray.length()) {
                    excludedList.add(excludedArray.getString(j))
                }
                val isClubPost = obj.optBoolean("isClubPost", true)
                val timestamp = obj.optLong("timestamp", 0L)
                val isAnonymous = obj.optBoolean("isAnonymous", false)
                val anonymousName = obj.optString("anonymousName", "")
                val storedAvatar = obj.optString("authorAvatar", "")
                val resolvedAvatar = if (isAnonymous) "" else storedAvatar.ifBlank { fallbackAvatar }
                list.add(
                    MockPost(
                        id = obj.getInt("id"),
                        club = targetClub,
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        date = obj.optString("date", "Bugün"),
                        imageUrl = obj.optString("imageUrl", ""),
                        likes = obj.optInt("likes", 120),
                        comments = obj.optInt("comments", 14),
                        privacy = privacy,
                        excludedUserNames = excludedList,
                        authorName = obj.optString("authorName", fallbackName),
                        authorUsername = obj.optString("authorUsername", fallbackHandle),
                        authorAvatar = resolvedAvatar,
                        isClubPost = isClubPost,
                        timestamp = if (timestamp > 0L) timestamp else parseDateToTimestamp(obj.optString("date", "Bugün")),
                        isAnonymous = isAnonymous,
                        anonymousName = anonymousName
                    )
                )
            }
            list
        } catch (_: Exception) {
            if (normalized == "default") mockUserPosts else emptyList()
        }
    }

    fun getAllAccountsPosts(): List<MockPost> {
        val keys = (prefs.getStringSet(KEY_KNOWN_ACCOUNT_KEYS, emptySet()) ?: emptySet()).toMutableSet()
        keys.add("default")
        keys.add(getCurrentAccountKey())
        UserManager(appContext).getAllAccounts().forEach {
            val email = it.email.trim().lowercase(Locale.getDefault())
            if (email.isNotBlank()) keys.add(email)
        }
        val combined = mutableListOf<MockPost>()
        keys.forEach { key ->
            combined.addAll(getPostsForAccount(key))
        }
        return combined
            .distinctBy { it.id }
            .sortedByDescending { if (it.timestamp > 0L) it.timestamp else parseDateToTimestamp(it.date) }
    }

    fun saveUserPosts(posts: List<MockPost>) {
        val accountKey = getCurrentAccountKey()
        registerKnownAccountKey(accountKey)
        val currentAvatar = getAvatarUrl()
        val jsonArray = JSONArray()
        for (post in posts) {
            val obj = JSONObject()
            obj.put("id", post.id)
            obj.put("clubId", post.club.id)
            obj.put("title", post.title)
            obj.put("description", post.description)
            obj.put("date", post.date)
            obj.put("imageUrl", post.imageUrl)
            obj.put("likes", post.likes)
            obj.put("comments", post.comments)
            obj.put("privacy", post.privacy.name)
            val excludedArray = JSONArray()
            post.excludedUserNames.forEach { excludedArray.put(it) }
            obj.put("excludedUserNames", excludedArray)
            obj.put("authorName", post.authorName)
            obj.put("authorUsername", post.authorUsername)
            obj.put("authorAvatar", if (post.isAnonymous) "" else post.authorAvatar.ifBlank { currentAvatar })
            obj.put("isClubPost", post.isClubPost)
            obj.put("timestamp", if (post.timestamp > 0L) post.timestamp else parseDateToTimestamp(post.date))
            obj.put("isAnonymous", post.isAnonymous)
            obj.put("anonymousName", post.anonymousName)
            jsonArray.put(obj)
        }
        accountPrefs(accountKey).edit()
            .putBoolean(KEY_INITIALIZED, true)
            .putString(KEY_POSTS_JSON, jsonArray.toString())
            .apply()
    }

    fun addNewUserPost(
        title: String,
        description: String,
        imageUrl: String = "",
        privacy: PostPrivacy = PostPrivacy.EVERYONE,
        excludedUserNames: List<String> = emptyList(),
        clubId: Int = 1,
        isClubPost: Boolean = true,
        timestamp: Long = System.currentTimeMillis(),
        isAnonymous: Boolean = false,
        anonymousName: String = ""
    ): MockPost {
        val current = getUserPosts().toMutableList()
        val newId = ((System.currentTimeMillis() % 100000).toInt())
        val club = getAllClubs().find { it.id == clubId } ?: mockClubs[0]
        val effectiveAuthorName = if (isAnonymous) {
            anonymousName.ifBlank { "Anonim Kullanıcı" }
        } else {
            getUserName()
        }
        val effectiveAuthorHandle = if (isAnonymous) {
            "@${effectiveAuthorName.lowercase().replace(" ", "")}"
        } else {
            getUserHandle()
        }
        val effectiveAuthorAvatar = if (isAnonymous) "" else getAvatarUrl()

        val newPost = MockPost(
            id = newId,
            club = club,
            title = title.ifBlank { "Kampüs Paylaşımı" },
            description = description,
            date = "Şimdi",
            imageUrl = imageUrl,
            likes = 0,
            comments = 0,
            privacy = privacy,
            excludedUserNames = excludedUserNames,
            authorName = effectiveAuthorName,
            authorUsername = effectiveAuthorHandle,
            authorAvatar = effectiveAuthorAvatar,
            isClubPost = isClubPost,
            timestamp = timestamp,
            isAnonymous = isAnonymous,
            anonymousName = effectiveAuthorName
        )
        current.add(0, newPost)
        saveUserPosts(current)
        return newPost
    }

    fun updatePostPrivacy(postId: Int, newPrivacy: PostPrivacy, excludedUsers: List<String> = emptyList()) {
        val current = getUserPosts().toMutableList()
        val idx = current.indexOfFirst { it.id == postId }
        if (idx != -1) {
            val updated = current[idx].copy(
                privacy = newPrivacy,
                excludedUserNames = excludedUsers
            )
            current[idx] = updated
            saveUserPosts(current)
        }
    }

    fun updatePost(updatedPost: MockPost) {
        val currentPosts = getUserPosts().toMutableList()
        val index = currentPosts.indexOfFirst { it.id == updatedPost.id }
        if (index != -1) {
            currentPosts[index] = updatedPost
            saveUserPosts(currentPosts)
        }
    }

    fun deletePost(postId: Int) {
        val currentPosts = getUserPosts().filter { it.id != postId }
        saveUserPosts(currentPosts)
    }

    // -------------------------------------------------------------
    // 3. Kulüp Takip Etme / Takip Edilenler Sayısı
    // -------------------------------------------------------------
    fun getFollowedClubIds(): Set<Int> {
        val accountKey = getCurrentAccountKey()
        val defaultFollowed = if (accountKey == "default") setOf("1", "2", "3", "6") else emptySet()
        val set = accountPrefs(accountKey).getStringSet(KEY_FOLLOWED_CLUBS, defaultFollowed) ?: defaultFollowed
        return set.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun isClubFollowed(clubId: Int): Boolean {
        return getFollowedClubIds().contains(clubId)
    }

    fun toggleClubFollow(clubId: Int): Boolean {
        val accountKey = getCurrentAccountKey()
        val current = getFollowedClubIds().toMutableSet()
        val isNowFollowed = if (current.contains(clubId)) {
            current.remove(clubId)
            false
        } else {
            current.add(clubId)
            true
        }
        val stringSet = current.map { it.toString() }.toSet()
        accountPrefs(accountKey).edit().putStringSet(KEY_FOLLOWED_CLUBS, stringSet).apply()
        PostInteractionManager.notifyInteractionChanged()
        return isNowFollowed
    }

    fun getFollowedClubCount(): Int {
        return getFollowedClubIds().size
    }

    // -------------------------------------------------------------
    // 4. Kulüplere Katılma / Katılma İsteği (Your Communities)
    // -------------------------------------------------------------
    fun getJoinedClubIds(): Set<Int> {
        val accountKey = getCurrentAccountKey()
        val defaultJoined = if (accountKey == "default") setOf("11", "12", "13") else emptySet()
        val set = accountPrefs(accountKey).getStringSet(KEY_JOINED_CLUBS, defaultJoined) ?: defaultJoined
        return set.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun isClubJoined(clubId: Int): Boolean {
        return getJoinedClubIds().contains(clubId)
    }

    fun toggleClubJoin(clubId: Int): Boolean {
        val accountKey = getCurrentAccountKey()
        val current = getJoinedClubIds().toMutableSet()
        val isNowJoined = if (current.contains(clubId)) {
            current.remove(clubId)
            false
        } else {
            current.add(clubId)
            true
        }
        val stringSet = current.map { it.toString() }.toSet()
        accountPrefs(accountKey).edit().putStringSet(KEY_JOINED_CLUBS, stringSet).apply()
        if (isNowJoined) {
            unmarkClubMemberRemoved(clubId, accountKey)
            unmarkClubMemberRemoved(clubId, getUserHandle())
        }
        PostInteractionManager.notifyInteractionChanged()
        return isNowJoined
    }

    fun getJoinedClubs(): List<MockClub> {
        val ids = getJoinedClubIds()
        return getAllClubs().filter { ids.contains(it.id) }
    }

    // -------------------------------------------------------------
    // 4.5. Özel Oluşturulan Topluluklar (Create New Community)
    // -------------------------------------------------------------
    fun getCustomClubs(): List<MockClub> {
        val jsonStr = prefs.getString(KEY_CUSTOM_CLUBS_JSON, null) ?: return emptyList()
        return try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<MockClub>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    MockClub(
                        id = obj.getInt("id"),
                        name = obj.getString("name"),
                        tag = obj.getString("tag"),
                        imageUrl = obj.getString("imageUrl"),
                        members = obj.optInt("members", 1),
                        bio = obj.optString("bio", ""),
                        followers = obj.optInt("followers", 1),
                        coverUrl = obj.optString("coverUrl", "https://picsum.photos/seed/club-cover/600/400")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveCustomClubs(clubs: List<MockClub>) {
        val jsonArray = JSONArray()
        for (club in clubs) {
            val obj = JSONObject()
            obj.put("id", club.id)
            obj.put("name", club.name)
            obj.put("tag", club.tag)
            obj.put("imageUrl", club.imageUrl)
            obj.put("members", club.members)
            obj.put("bio", club.bio)
            obj.put("followers", club.followers)
            obj.put("coverUrl", club.coverUrl)
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_CLUBS_JSON, jsonArray.toString()).apply()
    }

    fun getAllClubs(): List<MockClub> {
        return getCustomClubs() + mockClubs
    }

    fun createCommunity(name: String, description: String, topics: List<String> = emptyList()): MockClub {
        val trimmedName = name.trim()
        val trimmedDesc = description.trim()
        val newId = 100 + (System.currentTimeMillis() % 100000).toInt()
        val tagBody = trimmedName.replace(Regex("[^a-zA-Z0-9ğüşöçıİĞÜŞÖÇ]"), "").take(18).ifBlank { "Community" }
        val cleanTag = "#$tagBody"
        val cleanTopics = topics.map { it.trim() }.filter { it.isNotBlank() }.take(3)
        val topicPrefix = if (cleanTopics.isNotEmpty()) "[${cleanTopics.joinToString(", ")}] " else ""
        val finalBio = if (trimmedDesc.isNotBlank()) {
            "$topicPrefix$trimmedDesc"
        } else if (cleanTopics.isNotEmpty()) {
            "Yeditepe Üniversitesi ${cleanTopics.joinToString(", ")} topluluğu."
        } else {
            "Yeditepe Üniversitesi öğrenci topluluğu."
        }

        val newClub = MockClub(
            id = newId,
            name = trimmedName,
            tag = cleanTag,
            imageUrl = "https://picsum.photos/seed/club-$newId/200/200",
            members = 1,
            bio = finalBio,
            followers = 1,
            coverUrl = "https://picsum.photos/seed/cover-$newId/600/400"
        )

        val currentCustom = getCustomClubs().toMutableList()
        currentCustom.add(0, newClub)
        saveCustomClubs(currentCustom)

        val accountKey = getCurrentAccountKey()
        registerKnownAccountKey(accountKey)

        // Oluşturan kişiyi kalıcı yönetici (admin) olarak bağla
        val admins = getClubAdminsMap()
        admins[newId] = accountKey
        saveClubAdminsMap(admins)

        // Yeni topluluk için boş moderatör listesi kaydet
        saveClubModeratorIdentifiers(newId, emptySet())

        val joinedSet = getJoinedClubIds().map { it.toString() }.toMutableSet()
        joinedSet.add(newId.toString())
        val followedSet = getFollowedClubIds().map { it.toString() }.toMutableSet()
        followedSet.add(newId.toString())

        accountPrefs(accountKey).edit()
            .putStringSet(KEY_JOINED_CLUBS, joinedSet)
            .putStringSet(KEY_FOLLOWED_CLUBS, followedSet)
            .apply()

        PostInteractionManager.notifyInteractionChanged()
        return newClub
    }

    // -------------------------------------------------------------
    // 4.6. Topluluk Yöneticiliği, Moderatörlük ve Üyeler (Kalıcı)
    // -------------------------------------------------------------
    private fun matchesCurrentUser(identifier: String?): Boolean {
        if (identifier.isNullOrBlank()) return false
        val normalizedId = identifier.trim().lowercase(Locale.getDefault())
        val accountKey = getCurrentAccountKey().trim().lowercase(Locale.getDefault())
        val handle = getUserHandle().trim().lowercase(Locale.getDefault())
        val bareId = normalizedId.removePrefix("@")
        val bareHandle = handle.removePrefix("@")
        return normalizedId == accountKey ||
            normalizedId == handle ||
            (bareId.isNotBlank() && bareId == bareHandle)
    }

    private fun resolveToAccountIdentifier(identifier: String): String {
        val trimmed = identifier.trim().lowercase(Locale.getDefault())
        val bare = trimmed.removePrefix("@")
        val registered = UserManager(appContext).getRegisteredUsers()
        val matched = registered.firstOrNull {
            it.email.equals(trimmed, ignoreCase = true) ||
                it.username.trim().lowercase(Locale.getDefault()) == trimmed ||
                it.username.trim().lowercase(Locale.getDefault()).removePrefix("@") == bare
        }
        return matched?.email?.trim()?.lowercase(Locale.getDefault())?.ifBlank { null } ?: trimmed
    }

    private fun getClubAdminsMap(): MutableMap<Int, String> {
        val jsonStr = prefs.getString(KEY_CLUB_ADMINS_JSON, null) ?: return mutableMapOf()
        return try {
            val obj = JSONObject(jsonStr)
            val map = mutableMapOf<Int, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val clubId = key.toIntOrNull()
                if (clubId != null) {
                    map[clubId] = obj.getString(key)
                }
            }
            map
        } catch (_: Exception) {
            mutableMapOf()
        }
    }

    private fun saveClubAdminsMap(map: Map<Int, String>) {
        val obj = JSONObject()
        map.forEach { (clubId, adminId) ->
            obj.put(clubId.toString(), adminId)
        }
        prefs.edit().putString(KEY_CLUB_ADMINS_JSON, obj.toString()).apply()
    }

    private fun getClubModeratorsRoot(): JSONObject {
        val jsonStr = prefs.getString(KEY_CLUB_MODERATORS_JSON, null) ?: return JSONObject()
        return try {
            JSONObject(jsonStr)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun saveClubModeratorIdentifiers(clubId: Int, identifiers: Set<String>) {
        val root = getClubModeratorsRoot()
        val arr = JSONArray()
        identifiers.forEach { arr.put(it.trim().lowercase(Locale.getDefault())) }
        root.put(clubId.toString(), arr)
        prefs.edit().putString(KEY_CLUB_MODERATORS_JSON, root.toString()).apply()
    }

    fun getClubModerators(clubId: Int): Set<String> {
        val root = getClubModeratorsRoot()
        val key = clubId.toString()
        if (!root.has(key)) {
            return if (clubId < 100) {
                setOf("@merveckmk_", "@berresip", "@ipkeyeni")
            } else {
                emptySet()
            }
        }
        val arr = root.optJSONArray(key) ?: return emptySet()
        val set = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            val item = arr.optString(i, "").trim().lowercase(Locale.getDefault())
            if (item.isNotBlank()) set.add(item)
        }
        return set
    }

    fun setClubModerator(clubId: Int, identifier: String, isModerator: Boolean) {
        val resolved = resolveToAccountIdentifier(identifier)
        val bare = identifier.trim().lowercase(Locale.getDefault()).removePrefix("@")
        val current = getClubModerators(clubId).toMutableSet()
        if (isModerator) {
            current.add(resolved)
        } else {
            current.removeAll {
                it.equals(resolved, ignoreCase = true) ||
                    it.equals(identifier.trim(), ignoreCase = true) ||
                    (bare.isNotBlank() && it.removePrefix("@").equals(bare, ignoreCase = true))
            }
        }
        saveClubModeratorIdentifiers(clubId, current)
        PostInteractionManager.notifyInteractionChanged()
    }

    private fun getRemovedMembersRoot(): JSONObject {
        val jsonStr = prefs.getString(KEY_CLUB_REMOVED_MEMBERS_JSON, null) ?: return JSONObject()
        return try {
            JSONObject(jsonStr)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun getRemovedClubMembers(clubId: Int): Set<String> {
        val root = getRemovedMembersRoot()
        val arr = root.optJSONArray(clubId.toString()) ?: return emptySet()
        val set = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            val item = arr.optString(i, "").trim().lowercase(Locale.getDefault())
            if (item.isNotBlank()) set.add(item)
        }
        return set
    }

    private fun unmarkClubMemberRemoved(clubId: Int, identifier: String) {
        val trimmed = identifier.trim().lowercase(Locale.getDefault())
        if (trimmed.isBlank()) return
        val bare = trimmed.removePrefix("@")
        val current = getRemovedClubMembers(clubId).toMutableSet()
        val changed = current.removeAll {
            it.equals(trimmed, ignoreCase = true) ||
                (bare.isNotBlank() && it.removePrefix("@").equals(bare, ignoreCase = true))
        }
        if (changed) {
            val root = getRemovedMembersRoot()
            val arr = JSONArray()
            current.forEach { arr.put(it) }
            root.put(clubId.toString(), arr)
            prefs.edit().putString(KEY_CLUB_REMOVED_MEMBERS_JSON, root.toString()).apply()
        }
    }

    fun removeClubMember(clubId: Int, identifier: String) {
        val resolved = resolveToAccountIdentifier(identifier)
        val trimmed = identifier.trim().lowercase(Locale.getDefault())
        val bare = trimmed.removePrefix("@")

        val removed = getRemovedClubMembers(clubId).toMutableSet()
        removed.add(resolved)
        if (trimmed.isNotBlank()) removed.add(trimmed)

        val root = getRemovedMembersRoot()
        val arr = JSONArray()
        removed.forEach { arr.put(it) }
        root.put(clubId.toString(), arr)
        prefs.edit().putString(KEY_CLUB_REMOVED_MEMBERS_JSON, root.toString()).apply()

        setClubModerator(clubId, resolved, isModerator = false)

        // Eğer kayıtlı bir kullanıcıysa katıldığı topluluklardan da çıkar
        val registered = UserManager(appContext).getRegisteredUsers()
        val matchedUser = registered.firstOrNull {
            it.email.equals(resolved, ignoreCase = true) ||
                it.username.trim().lowercase(Locale.getDefault()) == trimmed ||
                it.username.trim().lowercase(Locale.getDefault()).removePrefix("@") == bare
        }
        if (matchedUser != null && matchedUser.email.isNotBlank()) {
            val targetEmail = matchedUser.email.trim().lowercase(Locale.getDefault())
            val targetPrefs = accountPrefs(targetEmail)
            val joined = (targetPrefs.getStringSet(KEY_JOINED_CLUBS, emptySet()) ?: emptySet()).toMutableSet()
            if (joined.remove(clubId.toString())) {
                targetPrefs.edit().putStringSet(KEY_JOINED_CLUBS, joined).apply()
            }
        }

        PostInteractionManager.notifyInteractionChanged()
    }

    fun isCurrentUserAdmin(clubId: Int): Boolean {
        val admins = getClubAdminsMap()
        val storedAdmin = admins[clubId]
        return if (storedAdmin != null) {
            matchesCurrentUser(storedAdmin)
        } else {
            getCurrentAccountKey() == "default" && clubId in setOf(11, 12, 13)
        }
    }

    fun isCurrentUserModerator(clubId: Int): Boolean {
        if (isCurrentUserAdmin(clubId)) return false
        val mods = getClubModerators(clubId)
        return mods.any { matchesCurrentUser(it) }
    }

    fun canManageCommunity(clubId: Int): Boolean {
        return isCurrentUserAdmin(clubId) || isCurrentUserModerator(clubId)
    }

    fun getManagedCommunities(): List<MockClub> {
        return getAllClubs().filter { isCurrentUserAdmin(it.id) }
    }

    fun getModeratedCommunities(): List<MockClub> {
        return getAllClubs().filter { isCurrentUserModerator(it.id) }
    }

    fun transferCommunityAdmin(clubId: Int, newAdminIdentifier: String) {
        val resolved = resolveToAccountIdentifier(newAdminIdentifier)
        val admins = getClubAdminsMap()
        admins[clubId] = resolved
        saveClubAdminsMap(admins)

        // Yeni yöneticiyi moderatör listesinden çıkar (artık tam yönetici)
        setClubModerator(clubId, resolved, isModerator = false)

        // Kayıtlı bir kullanıcıya devredildiyse, onun üye olduğu topluluklar listesine de ekle
        val targetUser = UserManager(appContext).getUserByEmail(resolved)
        if (targetUser != null) {
            val targetPrefs = accountPrefs(resolved)
            val joined = (targetPrefs.getStringSet(KEY_JOINED_CLUBS, emptySet()) ?: emptySet()).toMutableSet()
            joined.add(clubId.toString())
            targetPrefs.edit().putStringSet(KEY_JOINED_CLUBS, joined).apply()
            unmarkClubMemberRemoved(clubId, resolved)
        }

        PostInteractionManager.notifyInteractionChanged()
    }

    fun getClubMemberProfiles(clubId: Int): List<PersistedClubMember> {
        val admins = getClubAdminsMap()
        val adminIdentifier = admins[clubId] ?: if (clubId in setOf(11, 12, 13)) "default" else ""
        val modSet = getClubModerators(clubId)
        val removedSet = getRemovedClubMembers(clubId)
        val registeredUsers = UserManager(appContext).getRegisteredUsers()
        val activeKey = getCurrentAccountKey()
        val result = mutableListOf<PersistedClubMember>()
        val seenKeys = mutableSetOf<String>()

        fun isRemoved(idOrHandle: String): Boolean {
            val norm = idOrHandle.trim().lowercase(Locale.getDefault())
            val bare = norm.removePrefix("@")
            return removedSet.any {
                it.equals(norm, ignoreCase = true) ||
                    (bare.isNotBlank() && it.removePrefix("@").equals(bare, ignoreCase = true))
            }
        }

        fun matchesSet(set: Set<String>, vararg candidates: String): Boolean {
            return candidates.any { c ->
                val norm = c.trim().lowercase(Locale.getDefault())
                val bare = norm.removePrefix("@")
                norm.isNotBlank() && set.any {
                    it.equals(norm, ignoreCase = true) ||
                        (bare.isNotBlank() && it.removePrefix("@").equals(bare, ignoreCase = true))
                }
            }
        }

        fun matchesAdmin(vararg candidates: String): Boolean {
            if (adminIdentifier.isBlank()) return false
            val adminNorm = adminIdentifier.trim().lowercase(Locale.getDefault())
            val adminBare = adminNorm.removePrefix("@")
            return candidates.any { c ->
                val norm = c.trim().lowercase(Locale.getDefault())
                val bare = norm.removePrefix("@")
                norm.isNotBlank() && (norm == adminNorm || (bare.isNotBlank() && bare == adminBare))
            }
        }

        // 1. Aktif hesap (admin, moderatör veya üye ise)
        val currentHandle = getUserHandle()
        val currentName = getUserName()
        val currentAvatar = getAvatarUrl()
        val currentIsAdmin = isCurrentUserAdmin(clubId)
        val currentIsMod = isCurrentUserModerator(clubId)
        val currentIsJoined = isClubJoined(clubId)
        if ((currentIsAdmin || currentIsMod || currentIsJoined) &&
            (!isRemoved(activeKey) && !isRemoved(currentHandle) || currentIsAdmin)
        ) {
            result.add(
                PersistedClubMember(
                    identifier = activeKey,
                    handle = currentHandle,
                    name = currentName,
                    avatarUrl = currentAvatar,
                    isAdmin = currentIsAdmin,
                    isModerator = currentIsAdmin || currentIsMod,
                    isCurrentUser = true
                )
            )
            seenKeys.add(activeKey.lowercase(Locale.getDefault()))
            seenKeys.add(currentHandle.trim().lowercase(Locale.getDefault()))
        }

        // 2. Kayıtlı diğer hesaplar (admin, moderatör veya topluluğa katılmış olanlar)
        for (reg in registeredUsers) {
            val regEmail = reg.email.trim().lowercase(Locale.getDefault())
            val regHandle = reg.username.trim()
            val regHandleNorm = regHandle.lowercase(Locale.getDefault())
            if (regEmail.isBlank()) continue
            if (seenKeys.contains(regEmail) || seenKeys.contains(regHandleNorm)) continue

            val ap = accountPrefs(regEmail)
            val joinedSet = ap.getStringSet(KEY_JOINED_CLUBS, emptySet()) ?: emptySet()
            val isAdminMember = matchesAdmin(regEmail, regHandle)
            val isModMember = matchesSet(modSet, regEmail, regHandle)
            val isJoinedMember = joinedSet.contains(clubId.toString())

            if ((isAdminMember || isModMember || isJoinedMember) &&
                (!isRemoved(regEmail) && !isRemoved(regHandle) || isAdminMember)
            ) {
                result.add(
                    PersistedClubMember(
                        identifier = regEmail,
                        handle = regHandle,
                        name = reg.name,
                        avatarUrl = reg.avatarUrl,
                        isAdmin = isAdminMember,
                        isModerator = isAdminMember || isModMember,
                        isCurrentUser = matchesCurrentUser(regEmail)
                    )
                )
                seenKeys.add(regEmail)
                seenKeys.add(regHandleNorm)
            }
        }

        // 3. Yerleşik topluluklarda (clubId < 100) varsayılan üyeler
        if (clubId < 100) {
            val defaultMocks = listOf(
                Triple("@merveckmk_", "Merve Çakmak", "https://i.pravatar.cc/150?img=47"),
                Triple("@berresip", "Berre Sipahi", "https://i.pravatar.cc/150?img=5"),
                Triple("@ipkeyeni", "İpek Yeni", "https://i.pravatar.cc/150?img=25"),
                Triple("@d_enizz", "Deniz Kaya", "https://i.pravatar.cc/150?img=60"),
                Triple("@hmyra_k", "Hümeyra K.", "https://i.pravatar.cc/150?img=20")
            )
            defaultMocks.forEach { (handle, name, avatar) ->
                val norm = handle.lowercase(Locale.getDefault())
                if (!seenKeys.contains(norm) && !isRemoved(norm)) {
                    val isAdminMember = matchesAdmin(norm)
                    val isModMember = matchesSet(modSet, norm)
                    result.add(
                        PersistedClubMember(
                            identifier = norm,
                            handle = handle,
                            name = name,
                            avatarUrl = avatar,
                            isAdmin = isAdminMember,
                            isModerator = isAdminMember || isModMember,
                            isCurrentUser = false
                        )
                    )
                    seenKeys.add(norm)
                }
            }
        }

        return result.sortedWith(
            compareByDescending<PersistedClubMember> { it.isAdmin }
                .thenByDescending { it.isModerator }
                .thenByDescending { it.isCurrentUser }
        )
    }

    // -------------------------------------------------------------
    // 5. Yönetilen Topluluk Bilgileri (İsim / Açıklama Güncelleme)
    // -------------------------------------------------------------
    fun getClubName(club: MockClub): String {
        return prefs.getString("club_name_${club.id}", club.name) ?: club.name
    }

    fun getClubBio(club: MockClub): String {
        return prefs.getString("club_bio_${club.id}", club.bio) ?: club.bio
    }

    fun updateClubInfo(clubId: Int, name: String? = null, bio: String? = null) {
        val editor = prefs.edit()
        name?.let { if (it.isNotBlank()) editor.putString("club_name_$clubId", it.trim()) }
        bio?.let { if (it.isNotBlank()) editor.putString("club_bio_$clubId", it.trim()) }
        editor.apply()

        val customClubs = getCustomClubs().toMutableList()
        val customIdx = customClubs.indexOfFirst { it.id == clubId }
        if (customIdx != -1) {
            val existing = customClubs[customIdx]
            customClubs[customIdx] = existing.copy(
                name = name?.trim()?.ifBlank { existing.name } ?: existing.name,
                bio = bio?.trim()?.ifBlank { existing.bio } ?: existing.bio
            )
            saveCustomClubs(customClubs)
        }

        PostInteractionManager.notifyInteractionChanged()
    }
}

// -------------------------------------------------------------
// Takipçi Modeli (Kullanıcının istediği temsili 10 kişi)
// -------------------------------------------------------------
data class MockFollower(
    val id: Int,
    val name: String,
    val username: String,
    val department: String,
    val avatarUrl: String,
    val isFollowingBack: Boolean = true
)

val mockFollowersList = listOf(
    MockFollower(1, "Ali Yılmaz", "@ali.yilmaz", "Bilgisayar Mühendisliği", "https://i.pravatar.cc/150?img=12", true),
    MockFollower(2, "Zeynep Kaya", "@zeynep.kaya", "Mimarlık Fakültesi", "https://i.pravatar.cc/150?img=47", true),
    MockFollower(3, "Mert Demir", "@mert.demir", "Endüstriyel Tasarım", "https://i.pravatar.cc/150?img=33", false),
    MockFollower(4, "Elif Çelik", "@elif.celik", "Tıp Fakültesi", "https://i.pravatar.cc/150?img=5", true),
    MockFollower(5, "Burak Şahin", "@burak.sahin", "Görsel İletişim Tasarımı", "https://i.pravatar.cc/150?img=59", true),
    MockFollower(6, "Selin Arslan", "@selin.arslan", "Psikoloji Bölümü", "https://i.pravatar.cc/150?img=25", false),
    MockFollower(7, "Can Yıldırım", "@can.yildirim", "Hukuk Fakültesi", "https://i.pravatar.cc/150?img=68", true),
    MockFollower(8, "Ayşe Öztürk", "@ayse.ozturk", "Diş Hekimliği", "https://i.pravatar.cc/150?img=20", true),
    MockFollower(9, "Emre Koç", "@emre.koc", "Makine Mühendisliği", "https://i.pravatar.cc/150?img=11", false),
    MockFollower(10, "Deniz Aydın", "@deniz.aydin", "İletişim Fakültesi", "https://i.pravatar.cc/150?img=60", true)
)

