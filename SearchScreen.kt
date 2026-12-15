package com.example.e_campus

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_campus.ui.theme.ECampusTheme

import androidx.compose.material.icons.outlined.Image
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf

@Composable
fun SearchPageView(
    modifier: Modifier = Modifier,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    primaryBlue: Color = Color(0xFF0052CC),
    onClubClick: (MockClub) -> Unit = {},
    onUserClick: (UserProfileData) -> Unit = {},
    onPostClick: (MockFeedPost) -> Unit = {},
    onOpenAllCommunities: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val profileManager = remember { ProfileDataManager(context) }
    val allClubs = remember(PostInteractionManager.globalInteractionVersion) { profileManager.getAllClubs() }
    val userManager = remember { UserManager(context) }
    val allUsers = remember { userManager.getAllUsers() }
    val interactionManager = remember { PostInteractionManager(context) }
    val feedPosts = remember { interactionManager.getCombinedFeedPosts() }

    // Filtre Tabı Seçimi (0: Tümü, 1: Kişiler, 2: Topluluklar, 3: Gönderiler / Etiketler)
    var selectedFilterIndex by remember { mutableIntStateOf(0) }

    val trendingTags = listOf("#yazılım", "#fotoğraf", "#müzik", "#etkinlik", "#robotik", "#gastronomi", "#vize", "#mimarlık", "#compose")

    val allSearchablePosts = remember(feedPosts) {
        val list = mutableListOf<MockFeedPost>()
        list.addAll(feedPosts)

        // Takip edilmeyen keşfet gönderileri
        mockUnfollowedPosts.forEach { u ->
            list.add(
                MockFeedPost(
                    id = "unfollowed_${u.id}",
                    title = u.title,
                    description = "${u.description} ${u.authorTag}",
                    date = "3 gün önce",
                    imageUrl = u.imageUrl,
                    baseLikes = u.likes,
                    isClub = u.isClub,
                    club = if (u.isClub) mockClubs.find { it.name.contains(u.authorName.take(4), ignoreCase = true) } ?: mockClubs[0] else null,
                    user = if (!u.isClub) UserProfileData(
                        id = "unfollowed_user_${u.id}",
                        name = u.authorName,
                        username = u.authorTag.split("•").first().trim(),
                        department = u.authorTag.split("•").getOrElse(1) { "Yeditepe Üniversitesi" }.trim(),
                        bio = u.description,
                        avatarUrl = u.avatarUrl,
                        coverUrl = u.imageUrl
                    ) else null
                )
            )
        }

        // Kulüp gönderileri
        mockPosts.forEach { p ->
            list.add(
                MockFeedPost(
                    id = "mock_post_${p.id}",
                    title = p.title,
                    description = p.description,
                    date = p.date,
                    imageUrl = p.imageUrl,
                    baseLikes = p.likes,
                    isClub = true,
                    club = p.club
                )
            )
        }
        list
    }

    val q = searchQuery.trim()
    val cleanTag = q.removePrefix("#").trim()

    val matchingUsers = remember(q, cleanTag, allUsers) {
        if (q.isBlank()) emptyList()
        else allUsers.filter { u ->
            u.name.contains(q, ignoreCase = true) ||
            u.username.contains(cleanTag, ignoreCase = true) ||
            u.department.contains(q, ignoreCase = true)
        }
    }

    val matchingClubs = remember(q, cleanTag, allClubs) {
        if (q.isBlank()) emptyList()
        else allClubs.filter { c ->
            c.name.contains(q, ignoreCase = true) ||
            c.tag.contains(cleanTag, ignoreCase = true) ||
            c.bio.contains(q, ignoreCase = true)
        }
    }

    val matchingPosts = remember(q, cleanTag, allSearchablePosts) {
        if (q.isBlank()) emptyList()
        else allSearchablePosts.filter { p ->
            p.title.contains(cleanTag, ignoreCase = true) ||
            p.description.contains(cleanTag, ignoreCase = true) ||
            (p.club?.tag?.contains(cleanTag, ignoreCase = true) == true) ||
            (p.club?.name?.contains(cleanTag, ignoreCase = true) == true) ||
            (p.user?.name?.contains(cleanTag, ignoreCase = true) == true) ||
            (p.user?.username?.contains(cleanTag, ignoreCase = true) == true)
        }
    }

    val totalResultsCount = matchingUsers.size + matchingClubs.size + matchingPosts.size

    val cardBg = Color(0xFFEAEAEA)
    val iconTint = Color(0xFFB0B0B0)
    val rankedClubs = remember(allClubs) { allClubs.sortedByDescending { it.members } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        // Trend Etiketler (Hızlı Arama & Filtreleme)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(trendingTags) { tag ->
                val isSelected = searchQuery.equals(tag, ignoreCase = true) || searchQuery.equals(tag.removePrefix("#"), ignoreCase = true)
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) primaryBlue else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) primaryBlue else Color(0xFFE2E8F0),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            if (isSelected) onSearchQueryChange("")
                            else onSearchQueryChange(tag)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tag,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else Color(0xFF334155)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // EĞER ARAMA METNİ VARSA: ARAMA SONUÇLARI EKRANI
        if (searchQuery.isNotBlank()) {
            // Filtre Seçenekleri (Tümü, Kişiler, Topluluklar, Gönderiler)
            val filters = listOf(
                "Tümü ($totalResultsCount)",
                "Kişiler (${matchingUsers.size})",
                "Topluluklar (${matchingClubs.size})",
                "Gönderiler (${matchingPosts.size})"
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filters) { index, title ->
                    val isSelected = selectedFilterIndex == index
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) primaryBlue.copy(alpha = 0.12f) else Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) primaryBlue else Color(0xFFCBD5E1),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedFilterIndex = index }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) primaryBlue else Color(0xFF475569)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (totalResultsCount == 0) {
                // Hiçbir sonuç bulunamadıysa
                EmptySearchResultView(
                    query = searchQuery,
                    primaryBlue = primaryBlue,
                    onClearSearch = { onSearchQueryChange("") },
                    onTagClick = { tag -> onSearchQueryChange(tag) }
                )
            } else {
                // 1. KİŞİLER (Kullanıcılar)
                if ((selectedFilterIndex == 0 || selectedFilterIndex == 1) && matchingUsers.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "KİŞİLER (${matchingUsers.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B),
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        matchingUsers.forEach { user ->
                            SearchResultUserItem(
                                user = user,
                                primaryBlue = primaryBlue,
                                onClick = { onUserClick(user) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // 2. TOPLULUKLAR (Kulüpler)
                if ((selectedFilterIndex == 0 || selectedFilterIndex == 2) && matchingClubs.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOPLULUKLAR (${matchingClubs.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B),
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        matchingClubs.forEach { club ->
                            SearchResultClubItem(
                                club = club,
                                primaryBlue = primaryBlue,
                                onClick = { onClubClick(club) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // 3. ETİKETLER VE GÖNDERİLER
                if ((selectedFilterIndex == 0 || selectedFilterIndex == 3) && matchingPosts.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ETİKET VE GÖNDERİLER (${matchingPosts.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "\"$searchQuery\" etiketini içeren paylaşımlar",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        matchingPosts.forEach { post ->
                            SearchResultPostItem(
                                post = post,
                                primaryBlue = primaryBlue,
                                onPostClick = onPostClick,
                                onClubClick = onClubClick,
                                onUserClick = onUserClick
                            )
                        }
                    }
                }
            }
        } else {
            // EĞER ARAMA METNİ BOŞSA: STANDART KEŞFET AKIŞI
            // ---------------------------------------------------------
            // 1. POPULAR THIS WEEK POSTS (En çok beğeni ve yorum alanlar)
            // ---------------------------------------------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "POPULAR THIS WEEK\nPOSTS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222),
                        lineHeight = 14.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "🔥 En çok beğeni ve yorum alanlar",
                        fontSize = 10.sp,
                        color = primaryBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

        Spacer(modifier = Modifier.height(10.dp))

        // Yatay Popüler Kartlar Listesi (Görsel + Beğeni & Yorum Rozeti + Başlık)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(mockPopularPosts) { index, post ->
                Column(
                    modifier = Modifier
                        .width(130.dp)
                        .clickable { onClubClick(post.club) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .then(
                                if (index == 1) {
                                    Modifier.border(2.dp, Color(0xFF8B5CF6), RoundedCornerShape(8.dp))
                                } else Modifier
                            )
                            .background(cardBg, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        RemoteImage(url = post.imageUrl, contentDescription = post.title)

                        // Sol altta Beğeni ve Yorum rozeti
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                                    )
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val popScore = interactionManager.getPostScore("popular_${post.id}", post.likes)
                                    Icon(
                                        imageVector = Icons.Filled.ArrowUpward,
                                        contentDescription = "Upvote",
                                        tint = Color(0xFFFF8A65),
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "$popScore",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "${post.comments}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = post.title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = post.club.name,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ---------------------------------------------------------
        // 2. COMMUNITIES (Sıralamalı 10 Kulüp: 1 en üstte, altında 3-3-3)
        // ---------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "COMMUNITIES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222),
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "🏆 En yüksek katılımcılı topluluklar",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
            Text(
                text = "Tümünü Gör ➔",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue,
                modifier = Modifier.clickable { onOpenAllCommunities() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // A) En üstte 1. Sıradaki Kulüp (Büyük & Vurgulu)
        rankedClubs.firstOrNull()?.let { topClub ->
            RankedClubFirstItem(
                rank = 1,
                club = topClub,
                primaryBlue = primaryBlue,
                onClick = { onClubClick(topClub) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // B) Altında yan yana 3 Kulüp (2, 3, 4)
        val row1 = rankedClubs.drop(1).take(3)
        if (row1.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row1.forEachIndexed { i, club ->
                    RankedClubGridItem(
                        rank = i + 2,
                        club = club,
                        modifier = Modifier.weight(1f),
                        onClick = { onClubClick(club) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // C) Altında yan yana 3 Kulüp (5, 6, 7)
        val row2 = rankedClubs.drop(4).take(3)
        if (row2.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row2.forEachIndexed { i, club ->
                    RankedClubGridItem(
                        rank = i + 5,
                        club = club,
                        modifier = Modifier.weight(1f),
                        onClick = { onClubClick(club) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // D) Altında yan yana 3 Kulüp (8, 9, 10)
        val row3 = rankedClubs.drop(7).take(3)
        if (row3.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row3.forEachIndexed { i, club ->
                    RankedClubGridItem(
                        rank = i + 8,
                        club = club,
                        modifier = Modifier.weight(1f),
                        onClick = { onClubClick(club) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ---------------------------------------------------------
        // 3. MORE (Takip etmediğimiz diğer gönderiler)
        // ---------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "MORE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222),
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Keşfet • Kampüsten diğer paylaşımlar",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }

            // Sağ üstteki üç nokta göstergesi (○○○)
            ThreeDotsIndicator()
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Takip etmediğimiz insanların ve toplulukların gönderi ızgarası
        val unfollowed = mockUnfollowedPosts
        val p = { i: Int -> unfollowed.getOrNull(i % unfollowed.size) }

        // Blok 1: Büyük solda + Sağda 2 küçük
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            p(0)?.let { post ->
                UnfollowedPostCard(
                    post = post,
                    modifier = Modifier.weight(2f).fillMaxHeight(),
                    onClubClick = onClubClick,
                    onUserClick = onUserClick
                )
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                p(1)?.let { post ->
                    UnfollowedPostCard(
                        post = post,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        onClubClick = onClubClick,
                        onUserClick = onUserClick
                    )
                }
                p(2)?.let { post ->
                    UnfollowedPostCard(
                        post = post,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        onClubClick = onClubClick,
                        onUserClick = onUserClick
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Blok 2: 2 Eşit Kare
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            p(3)?.let { post ->
                UnfollowedPostCard(
                    post = post,
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                    onClubClick = onClubClick,
                    onUserClick = onUserClick
                )
            }
            p(4)?.let { post ->
                UnfollowedPostCard(
                    post = post,
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                    onClubClick = onClubClick,
                    onUserClick = onUserClick
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Blok 3: Solda 2 Küçük + Sağda Büyük
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                p(5)?.let { post ->
                    UnfollowedPostCard(
                        post = post,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        onClubClick = onClubClick,
                        onUserClick = onUserClick
                    )
                }
                p(6)?.let { post ->
                    UnfollowedPostCard(
                        post = post,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        onClubClick = onClubClick,
                        onUserClick = onUserClick
                    )
                }
            }
            p(7)?.let { post ->
                UnfollowedPostCard(
                    post = post,
                    modifier = Modifier.weight(2f).fillMaxHeight(),
                    onClubClick = onClubClick,
                    onUserClick = onUserClick
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Blok 4: Geniş Açıklamalı Keşif Kartı
        p(0)?.let { post ->
            UnfollowedWidePostBanner(
                post = post,
                primaryBlue = primaryBlue,
                onClubClick = onClubClick,
                onUserClick = onUserClick
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// -------------------------------------------------------------
// Arama Sonucu Öğeleri (Kişi, Kulüp, Gönderi/Etiket, Boş Durum)
// -------------------------------------------------------------
@Composable
fun SearchResultUserItem(
    user: UserProfileData,
    primaryBlue: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(Color(0xFFCBD5E1), CircleShape)
                .clip(CircleShape)
        ) {
            RemoteImage(url = user.avatarUrl, contentDescription = user.name)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                if (user.isRegisteredUser) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFECFDF5), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text("Öğrenci", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                    }
                }
            }
            Text(
                text = user.username,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = primaryBlue
            )
            Text(
                text = user.department,
                fontSize = 10.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .background(primaryBlue.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = "Profil",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryBlue
            )
        }
    }
}

@Composable
fun SearchResultClubItem(
    club: MockClub,
    primaryBlue: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
        ) {
            RemoteImage(url = club.imageUrl, contentDescription = club.name)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = club.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = club.tag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryBlue
                )
                Text(
                    text = " • ${club.members} üye",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
            Text(
                text = club.bio,
                fontSize = 10.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .background(primaryBlue.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = "İncele",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryBlue
            )
        }
    }
}

@Composable
fun SearchResultPostItem(
    post: MockFeedPost,
    primaryBlue: Color,
    onPostClick: (MockFeedPost) -> Unit,
    onClubClick: (MockClub) -> Unit,
    onUserClick: (UserProfileData) -> Unit
) {
    val authorName = if (post.isClub) post.club?.name ?: "Topluluk" else post.user?.name ?: "Öğrenci"
    val authorAvatar = if (post.isClub) post.club?.imageUrl ?: "" else post.user?.avatarUrl ?: ""
    val authorSubtitle = if (post.isClub) post.club?.tag ?: "#Topluluk" else post.user?.department ?: "Yeditepe Üniversitesi"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable { onPostClick(post) }
            .padding(14.dp)
    ) {
        // Yazar Başlığı
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable {
                if (post.isClub && post.club != null) onClubClick(post.club)
                else if (!post.isClub && post.user != null) onUserClick(post.user)
            }
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(Color(0xFFCBD5E1), CircleShape)
                    .clip(CircleShape)
            ) {
                RemoteImage(url = authorAvatar, contentDescription = authorName)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = authorName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    if (post.isClub) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Topluluk",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue,
                            textDecoration = TextDecoration.Underline
                        )
                    }
                }
                Text(
                    text = "$authorSubtitle • ${post.date}",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Gönderi Başlığı
        Text(
            text = post.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Açıklama
        Text(
            text = post.description,
            fontSize = 12.sp,
            color = Color(0xFF334155),
            lineHeight = 16.sp
        )

        // Resim varsa
        if (post.imageUrl.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
            ) {
                RemoteImage(url = post.imageUrl, contentDescription = post.title)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Alt Etkileşim Butonları (Reddit Tarzı Upvote/Downvote, Yorum, Detayı Gör)
        val searchItemContext = LocalContext.current
        val searchInteractionManager = remember { PostInteractionManager(searchItemContext) }
        val searchPostVote = searchInteractionManager.getPostVote(post.id)
        val searchPostScore = searchInteractionManager.getPostScore(post.id, post.baseLikes)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RedditVoteButtons(
                    score = searchPostScore,
                    voteStatus = searchPostVote,
                    onUpvote = { searchInteractionManager.setUpvotePost(post.id) },
                    onDownvote = { searchInteractionManager.setDownvotePost(post.id) },
                    isSmall = true
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Yorum",
                        tint = primaryBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Yorumları Gör",
                        fontSize = 11.sp,
                        color = primaryBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Gönderiyi Aç →",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
        }
    }
}

@Composable
fun EmptySearchResultView(
    query: String,
    primaryBlue: Color,
    onClearSearch: () -> Unit,
    onTagClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Color(0xFFF1F5F9), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Sonuç Bulunamadı",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "\"$query\" aramasıyla eşleşen herhangi bir kullanıcı, topluluk veya etiketli gönderi bulunamadı.",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Popüler etiketleri deneyebilirsiniz:",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF475569)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("#yazılım", "#fotoğraf", "#müzik", "#etkinlik").forEach { tag ->
                Box(
                    modifier = Modifier
                        .background(primaryBlue.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .clickable { onTagClick(tag) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = tag,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryBlue
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 1. Sıradaki Kulüp Öğesi (En Üstteki 1 Numaralı Kulüp)
// -------------------------------------------------------------
@Composable
fun RankedClubFirstItem(
    rank: Int,
    club: MockClub,
    primaryBlue: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
            .border(1.5.dp, primaryBlue.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 1) Rozeti
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(primaryBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$rank)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            ) {
                RemoteImage(url = club.imageUrl, contentDescription = club.name)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "$rank) ${club.name}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "${club.members} üye • ${club.tag}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        // Profiline Git Rozeti
        Box(
            modifier = Modifier
                .background(primaryBlue.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Profili Gör",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
        }
    }
}

// -------------------------------------------------------------
// 3'lü Yan Yana Sıralı Kulüp Öğesi (2), 3), 4) ... şeklinde)
// -------------------------------------------------------------
@Composable
fun RankedClubGridItem(
    rank: Int,
    club: MockClub,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$rank) ${club.name.substringBefore(" ")}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${club.members} üye",
                fontSize = 9.sp,
                color = Color(0xFF64748B),
                maxLines = 1
            )
        }
    }
}

// -------------------------------------------------------------
// Takip Etmediğimiz Gönderi Kartı (İçerik + Yazar + Beğeni)
// -------------------------------------------------------------
@Composable
fun UnfollowedPostCard(
    post: MockUnfollowedPost,
    modifier: Modifier = Modifier,
    onClubClick: (MockClub) -> Unit,
    onUserClick: (UserProfileData) -> Unit = {}
) {
    val context = LocalContext.current
    val userManager = remember { UserManager(context) }
    val interactionManager = remember { PostInteractionManager(context) }
    Box(
        modifier = modifier
            .background(Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                if (post.isClub) {
                    val c = mockClubs.find { it.name.contains(post.authorName.take(4), ignoreCase = true) } ?: mockClubs[0]
                    onClubClick(c)
                } else {
                    val u = userManager.getUserByName(post.authorName) ?: UserProfileData(
                        id = "user_${post.id}",
                        name = post.authorName,
                        username = post.authorTag.split("•").firstOrNull()?.trim() ?: "@${post.authorName.lowercase().replace(" ", ".")}",
                        department = post.authorTag.split("•").getOrNull(1)?.trim() ?: "Yeditepe Üniversitesi",
                        bio = "${post.authorName} • ${post.title}",
                        avatarUrl = post.avatarUrl,
                        coverUrl = post.imageUrl
                    )
                    onUserClick(u)
                }
            }
    ) {
        RemoteImage(url = post.imageUrl, contentDescription = post.title)

        // Karartma gradyanı
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent, Color.Black.copy(alpha = 0.75f))
                    )
                )
        )

        // Sol üst: Yazar adı
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
            ) {
                RemoteImage(url = post.avatarUrl, contentDescription = null)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = post.authorName,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Sol alt: Beğeni & Yorum
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val unfollowedScore = interactionManager.getPostScore("unfollowed_${post.id}", post.likes)
                Icon(
                    imageVector = Icons.Filled.ArrowUpward,
                    contentDescription = "Upvotes",
                    tint = Color(0xFFFF8A65),
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "$unfollowedScore",
                    fontSize = 9.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "${post.comments}",
                    fontSize = 9.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Geniş Keşif Bannerı
// -------------------------------------------------------------
@Composable
fun UnfollowedWidePostBanner(
    post: MockUnfollowedPost,
    primaryBlue: Color,
    onClubClick: (MockClub) -> Unit,
    onUserClick: (UserProfileData) -> Unit = {}
) {
    val context = LocalContext.current
    val userManager = remember { UserManager(context) }
    val interactionManager = remember { PostInteractionManager(context) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .clickable {
                if (post.isClub) {
                    val c = mockClubs.find { it.name.contains(post.authorName.take(4), ignoreCase = true) } ?: mockClubs[0]
                    onClubClick(c)
                } else {
                    val u = userManager.getUserByName(post.authorName) ?: UserProfileData(
                        id = "user_wide_${post.id}",
                        name = post.authorName,
                        username = post.authorTag.split("•").firstOrNull()?.trim() ?: "@${post.authorName.lowercase().replace(" ", ".")}",
                        department = post.authorTag.split("•").getOrNull(1)?.trim() ?: "Yeditepe Üniversitesi",
                        bio = "${post.authorName} • ${post.title}",
                        avatarUrl = post.avatarUrl,
                        coverUrl = post.imageUrl
                    )
                    onUserClick(u)
                }
            }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                ) {
                    RemoteImage(url = post.avatarUrl, contentDescription = null)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = post.authorName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(text = post.authorTag, fontSize = 10.sp, color = Color.Gray)
                }
            }

            Box(
                modifier = Modifier
                    .background(primaryBlue.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = "Keşfet", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            RemoteImage(url = post.imageUrl, contentDescription = post.title)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = post.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = post.description, fontSize = 11.sp, color = Color(0xFF475569), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

// Görsel / Fotoğraf İkonlu Kare Yer Tutucu (Placeholder)
@Composable
fun SquareImagePlaceholder(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp? = null,
    backgroundColor: Color = Color(0xFFEAEAEA),
    iconTint: Color = Color(0xFFB0B0B0),
    borderColor: Color? = null,
    borderWidth: androidx.compose.ui.unit.Dp = 1.dp,
    imageUrl: String? = null,
    onClick: () -> Unit = {}
) {
    val baseModifier = if (size != null) modifier.size(size) else modifier

    val styledModifier = if (borderColor != null) {
        baseModifier
            .border(borderWidth, borderColor, RoundedCornerShape(8.dp))
            .background(backgroundColor, RoundedCornerShape(8.dp))
    } else {
        baseModifier.background(backgroundColor, RoundedCornerShape(8.dp))
    }.clip(RoundedCornerShape(8.dp)).clickable { onClick() }

    Box(
        modifier = styledModifier,
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = "Görsel",
            tint = iconTint,
            modifier = Modifier.size(28.dp)
        )
        RemoteImage(url = imageUrl)
    }
}

// Topluluk Etiketi Bileşeni
@Composable
fun CommunityTagItem(
    text: String,
    onClick: () -> Unit
) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1E293B),
        modifier = Modifier.clickable { onClick() }
    )
}

// Üç Nokta Göstergesi (○○○)
@Composable
fun ThreeDotsIndicator() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .border(1.dp, Color(0xFF555555), CircleShape)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SearchPageViewPreview() {
    ECampusTheme {
        SearchPageView()
    }
}

