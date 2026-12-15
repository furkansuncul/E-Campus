package com.example.e_campus

import android.content.Context
import java.util.Locale

/**
 * Kullanıcı ve kulüp profilleri için merkezi bilgi çözümleyici.
 * Yorumlar, yanıtlar, profil ekranları ve ana sayfa akışında profil fotoğraflarının
 * her zaman güncel ve tutarlı bir kaynaktan (merkezden) çekilmesini sağlar.
 */
object UserProfileResolver {

    /**
     * İsim, kullanıcı adı veya durum bilgisine göre profil fotoğrafı URL'sini döndürür.
     */
    fun getAvatarUrl(
        context: Context,
        name: String,
        username: String = "",
        isCurrentUser: Boolean = false,
        fallback: String = ""
    ): String {
        val profileManager = ProfileDataManager(context)
        val currentUserName = profileManager.getUserName()
        val currentUserHandle = profileManager.getUserHandle()
        val currentUserAvatar = profileManager.getAvatarUrl()

        val cleanName = name.trim().lowercase(Locale.getDefault())
        val cleanHandle = username.trim().lowercase(Locale.getDefault()).replace("@", "")
        val myCleanName = currentUserName.trim().lowercase(Locale.getDefault())
        val myCleanHandle = currentUserHandle.trim().lowercase(Locale.getDefault()).replace("@", "")

        // 1. Kendi profilimiz mi? (Oturum açmış kullanıcı)
        if (isCurrentUser ||
            cleanName == myCleanName ||
            (cleanHandle.isNotBlank() && cleanHandle == myCleanHandle)
        ) {
            return currentUserAvatar
        }

        // 2. Kampüs kullanıcı profili mi? (UserManager veritabanı)
        val userManager = UserManager(context)
        val allUsers = userManager.getAllUsers()
        val matchedUser = allUsers.firstOrNull {
            it.name.trim().lowercase(Locale.getDefault()) == cleanName ||
            (cleanHandle.isNotBlank() && it.username.trim().lowercase(Locale.getDefault()).replace("@", "") == cleanHandle)
        }

        if (matchedUser != null && matchedUser.avatarUrl.isNotBlank()) {
            return matchedUser.avatarUrl
        }

        // 3. Kulüp / Topluluk profili mi? (mockClubs)
        val matchedClub = mockClubs.firstOrNull {
            it.name.trim().lowercase(Locale.getDefault()) == cleanName ||
            cleanName.contains(it.name.trim().lowercase(Locale.getDefault())) ||
            it.name.trim().lowercase(Locale.getDefault()).contains(cleanName)
        }

        if (matchedClub != null && matchedClub.imageUrl.isNotBlank()) {
            return matchedClub.imageUrl
        }

        // 4. Fallback URL
        return if (fallback.isNotBlank()) fallback else "https://i.pravatar.cc/150?img=12"
    }

    /**
     * İsim veya kullanıcı adına göre UserProfileData döndürür.
     */
    fun getUserProfile(
        context: Context,
        name: String,
        username: String = "",
        isCurrentUser: Boolean = false
    ): UserProfileData? {
        val profileManager = ProfileDataManager(context)
        val currentUserName = profileManager.getUserName()
        val currentUserHandle = profileManager.getUserHandle()

        val cleanName = name.trim().lowercase(Locale.getDefault())
        val cleanHandle = username.trim().lowercase(Locale.getDefault()).replace("@", "")
        val myCleanName = currentUserName.trim().lowercase(Locale.getDefault())
        val myCleanHandle = currentUserHandle.trim().lowercase(Locale.getDefault()).replace("@", "")

        if (isCurrentUser ||
            cleanName == myCleanName ||
            (cleanHandle.isNotBlank() && cleanHandle == myCleanHandle)
        ) {
            return UserProfileData(
                id = "current_user",
                name = profileManager.getUserName(),
                username = profileManager.getUserHandle(),
                department = "Bilgisayar Mühendisliği 3. sınıf",
                bio = profileManager.getUserBio(),
                avatarUrl = profileManager.getAvatarUrl(),
                coverUrl = profileManager.getCoverUrl()
            )
        }

        val userManager = UserManager(context)
        return userManager.getUserByName(name)
            ?: (if (username.isNotBlank()) userManager.getUserByName(username) else null)
    }
}

