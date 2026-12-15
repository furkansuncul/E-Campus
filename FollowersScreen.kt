package com.example.e_campus

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MockFollowingUser(
    val id: Int,
    val name: String,
    val username: String,
    val subtitle: String,
    val avatarUrl: String,
    val isClub: Boolean = false,
    val clubId: Int? = null,
    val userId: String? = null
)

@Composable
fun FollowersScreen(
    initialTab: Int = 0, // 0: Takipçiler, 1: Takip Edilenler
    onNavigateBack: () -> Unit,
    onClubClick: (MockClub) -> Unit = {},
    onUserClick: (UserProfileData) -> Unit = {},
    primaryBlue: Color = Color(0xFF0052CC)
) {
    BackHandler {
        onNavigateBack()
    }

    val context = LocalContext.current
    val dataManager = remember { ProfileDataManager(context) }
    val userManager = remember { UserManager(context) }
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }

    // Kayıtlı yeni kullanıcılar ve varsayılan takipçiler
    val registeredUsers = remember { userManager.getRegisteredUsers() }
    val combinedFollowersList = remember(registeredUsers) {
        val regFollowers = registeredUsers.mapIndexed { idx, reg ->
            MockFollower(
                id = 9000 + idx,
                name = reg.name,
                username = reg.username,
                department = reg.department,
                avatarUrl = reg.avatarUrl,
                isFollowingBack = true
            )
        }
        regFollowers + mockFollowersList
    }

    // Takipçiler (Kayıt olanlar + Temsili kişiler)
    val followers = remember(combinedFollowersList) {
        mutableStateListOf<MockFollower>().apply { addAll(combinedFollowersList) }
    }
    val followingBackMap = remember(combinedFollowersList) {
        mutableStateOf(combinedFollowersList.associate { it.id to it.isFollowingBack }.toMutableMap())
    }

    // Takip Edilen Kulüpler ve Kişiler (SharedPreferences'tan canlı okunur)
    var followedClubIds by remember { mutableStateOf(dataManager.getFollowedClubIds()) }
    var followedUserIds by remember { mutableStateOf(userManager.getFollowedUserIds()) }

    // Takip Edilen kulüplerin MockClub listesi
    val followedClubsList = mockClubs.filter { followedClubIds.contains(it.id) }

    // Takip Edilen kullanıcıların listesi (UserManager'dan canlı ve kalıcı)
    val allCampusUsers = remember(registeredUsers) { userManager.getAllUsers() }
    val followedUsersList = allCampusUsers.filter { followedUserIds.contains(it.id) }

    // Takip Edilenler sekmesi için birleşik liste (Kulüpler + Kişiler)
    val allFollowingItems = remember(followedClubIds, followedUserIds) {
        val list = mutableListOf<MockFollowingUser>()
        // Önce takip edilen kulüpler
        followedClubsList.forEach { club ->
            list.add(
                MockFollowingUser(
                    id = club.id,
                    name = club.name,
                    username = club.tag,
                    subtitle = "${club.members} üye • Topluluk",
                    avatarUrl = club.imageUrl,
                    isClub = true,
                    clubId = club.id
                )
            )
        }
        // Sonra takip edilen kişiler (Profilde ya da listede takip edilen tüm gerçek kullanıcılar)
        followedUsersList.forEach { u ->
            list.add(
                MockFollowingUser(
                    id = u.id.hashCode(),
                    name = u.name,
                    username = u.username,
                    subtitle = u.department,
                    avatarUrl = u.avatarUrl,
                    isClub = false,
                    userId = u.id
                )
            )
        }
        list
    }

    // Filtreleme
    val filteredFollowers = followers.filter {
        it.name.contains(searchQuery.trim(), ignoreCase = true) ||
                it.username.contains(searchQuery.trim(), ignoreCase = true) ||
                it.department.contains(searchQuery.trim(), ignoreCase = true)
    }

    val filteredFollowing = allFollowingItems.filter {
        it.name.contains(searchQuery.trim(), ignoreCase = true) ||
                it.username.contains(searchQuery.trim(), ignoreCase = true) ||
                it.subtitle.contains(searchQuery.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // -------------------------------------------------------------
        // 1. Üst Bar: Geri Tuşu + Başlık
        // -------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = Color(0xFF1E293B)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = if (selectedTab == 0) "Takipçiler" else "Takip Edilenler",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = if (selectedTab == 0) "${followers.size} kişi seni takip ediyor" else "${allFollowingItems.size} topluluk ve kişiyi takip ediyorsun",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        // -------------------------------------------------------------
        // 2. Sekmeler (Instagram Tarzı: Takipçiler / Takip Edilen)
        // -------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val tabs = listOf("Takipçi (${followers.size})", "Takip Edilen (${allFollowingItems.size})")
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = index }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) primaryBlue else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isSelected) 2.5.dp else 1.dp)
                            .background(if (isSelected) primaryBlue else Color(0xFFE2E8F0))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // -------------------------------------------------------------
        // 3. Arama Çubuğu
        // -------------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .height(42.dp)
                .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            if (selectedTab == 0) "Takipçilerde ara..." else "Takip edilenlerde ara...",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = Color(0xFF1E293B)),
                        cursorBrush = SolidColor(primaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // -------------------------------------------------------------
        // 4. Liste Görünümü
        // -------------------------------------------------------------
        if (selectedTab == 0) {
            // =========================================================
            // SEKME 0: TAKİPÇİLER (10 Kişi)
            // =========================================================
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredFollowers, key = { it.id }) { follower ->
                    val matchedUser = allCampusUsers.find { it.name.equals(follower.name, ignoreCase = true) || it.username.equals(follower.username, ignoreCase = true) }
                    val isUserFollowed = if (matchedUser != null) followedUserIds.contains(matchedUser.id) else (followingBackMap.value[follower.id] == true)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val u = matchedUser ?: userManager.getUserByName(follower.name) ?: UserProfileData(
                                        id = "follower_${follower.id}",
                                        name = follower.name,
                                        username = follower.username,
                                        department = follower.department,
                                        bio = "Yeditepe Üniversitesi • ${follower.department}",
                                        avatarUrl = follower.avatarUrl,
                                        coverUrl = "https://picsum.photos/seed/follower-${follower.id}/600/400"
                                    )
                                    onUserClick(u)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFCBD5E1))
                            ) {
                                RemoteImage(url = follower.avatarUrl, contentDescription = follower.name)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = follower.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = follower.username,
                                    fontSize = 11.sp,
                                    color = primaryBlue,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = follower.department,
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Geri Takip Et / Takipte Butonu (Kalıcı SharedPreferences Senkronizasyonu)
                        Button(
                            onClick = {
                                if (matchedUser != null) {
                                    val newStatus = userManager.toggleFollowUser(matchedUser.id)
                                    followedUserIds = userManager.getFollowedUserIds()
                                    val updated = followingBackMap.value.toMutableMap()
                                    updated[follower.id] = newStatus
                                    followingBackMap.value = updated
                                    val msg = if (newStatus) "${follower.name} takip edildi" else "${follower.name} takipten çıkarıldı"
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                } else {
                                    val newStatus = !isUserFollowed
                                    val updated = followingBackMap.value.toMutableMap()
                                    updated[follower.id] = newStatus
                                    followingBackMap.value = updated
                                    val msg = if (newStatus) "${follower.name} takip edildi" else "${follower.name} takipten çıkarıldı"
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.height(34.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isUserFollowed) Color(0xFFE2E8F0) else primaryBlue,
                                contentColor = if (isUserFollowed) Color(0xFF334155) else Color.White
                            )
                        ) {
                            Icon(
                                imageVector = if (isUserFollowed) Icons.Outlined.Check else Icons.Outlined.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isUserFollowed) "Takipte" else "Takip Et",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        } else {
            // =========================================================
            // SEKME 1: TAKİP EDİLENLER (Kulüpler + Kişiler)
            // =========================================================
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredFollowing.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Aramanızla eşleşen takip edilen bulunamadı.", color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(filteredFollowing, key = { "${if (it.isClub) "club" else "user"}_${it.id}" }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                .clickable {
                                    if (item.isClub && item.clubId != null) {
                                        val club = mockClubs.find { it.id == item.clubId }
                                        if (club != null) onClubClick(club)
                                    } else {
                                        val u = (if (item.userId != null) userManager.getUserById(item.userId) else null)
                                            ?: userManager.getUserByName(item.name)
                                            ?: UserProfileData(
                                                id = item.userId ?: "following_${item.id}",
                                                name = item.name,
                                                username = item.username,
                                                department = item.subtitle,
                                                bio = "Yeditepe Üniversitesi öğrencisi 📚",
                                                avatarUrl = item.avatarUrl,
                                                coverUrl = "https://picsum.photos/seed/following-${item.id}/600/400"
                                            )
                                        onUserClick(u)
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (item.isClub) primaryBlue else Color(0xFFCBD5E1))
                                ) {
                                    RemoteImage(url = item.avatarUrl, contentDescription = item.name)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B)
                                        )
                                        if (item.isClub) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(primaryBlue.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            ) {
                                                Text("Topluluk", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
                                            }
                                        }
                                    }
                                    Text(
                                        text = item.username,
                                        fontSize = 11.sp,
                                        color = primaryBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = item.subtitle,
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Takip Ediliyor Butonu (Tıklanınca takipten çıkma desteği ve anında güncelleme)
                            Button(
                                onClick = {
                                    if (item.isClub && item.clubId != null) {
                                        dataManager.toggleClubFollow(item.clubId)
                                        followedClubIds = dataManager.getFollowedClubIds()
                                        Toast.makeText(context, "${item.name} takipten çıkarıldı", Toast.LENGTH_SHORT).show()
                                    } else if (!item.isClub && item.userId != null) {
                                        userManager.toggleFollowUser(item.userId)
                                        followedUserIds = userManager.getFollowedUserIds()
                                        Toast.makeText(context, "${item.name} takipten çıkarıldı", Toast.LENGTH_SHORT).show()
                                    } else {
                                        val matched = userManager.getUserByName(item.name)
                                        if (matched != null) {
                                            userManager.toggleFollowUser(matched.id)
                                            followedUserIds = userManager.getFollowedUserIds()
                                        }
                                        Toast.makeText(context, "${item.name} takipten çıkarıldı", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.height(34.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE2E8F0),
                                    contentColor = Color(0xFF334155)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Takipte",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
