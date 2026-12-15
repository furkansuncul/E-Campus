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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Subject
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_campus.ui.theme.ECampusTheme

@Composable
fun SettingsScreen(
    userName: String,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    onOpenMenu: () -> Unit = {},
    onProfileUpdated: (String) -> Unit = {},
    onOpenCommunities: () -> Unit = {},
    initialManagedClub: MockClub? = null,
    modifier: Modifier = Modifier,
    primaryBlue: Color = Color(0xFF0052CC)
) {
    val context = LocalContext.current
    val profileManager = remember { ProfileDataManager(context) }

    val warmCreamBg = Color(0xFFFFFBF7)
    val navNavy = Color(0xFF0F4C81)
    val greyCardBg = Color(0xFFDCDCDC)
    val inactiveTabGrey = Color(0xFF8E8E8E)

    var settingsSearchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // Kişisel: 0 Edit Profile, 1 Privacy and Security
    var selectedCommunityTab by remember { mutableIntStateOf(3) } // Topluluk: 0 Members, 1 Privacy&Security, 2 Post Types, 3 Edit Community
    var showChangePassword by remember { mutableStateOf(false) }

    // Hesap veya Yöneticisi Olunan Topluluk Seçimi (null = Kişisel Hesap)
    var selectedManagedClub by remember(initialManagedClub) { mutableStateOf(initialManagedClub) }
    var showAccountSwitcher by remember { mutableStateOf(false) }

    // Üst dikdörtgen sağ üst kalem ile düzenleme modu
    var isEditingHeaderCard by remember { mutableStateOf(false) }

    val refreshKey = PostInteractionManager.globalInteractionVersion
    val managedCommunities = remember(refreshKey) {
        profileManager.getManagedCommunities()
    }
    val moderatedCommunities = remember(refreshKey) {
        profileManager.getModeratedCommunities()
    }

    LaunchedEffect(managedCommunities, moderatedCommunities, selectedManagedClub) {
        if (selectedManagedClub != null && !profileManager.canManageCommunity(selectedManagedClub!!.id)) {
            selectedManagedClub = null
        }
    }

    val isSelectedClubAdmin = selectedManagedClub?.let { profileManager.isCurrentUserAdmin(it.id) } ?: false
    val currentName = remember(userName, refreshKey) { profileManager.getUserName(userName.ifBlank { "Furkan Suncul" }) }
    val currentHandle = remember(refreshKey) { profileManager.getUserHandle() }
    val currentBio = remember(refreshKey) { profileManager.getUserBio() }
    val currentAvatarUrl = remember(refreshKey) { profileManager.getAvatarUrl() }

    val effectiveClubName = remember(selectedManagedClub, refreshKey) {
        selectedManagedClub?.let { profileManager.getClubName(it) } ?: ""
    }
    val effectiveClubBio = remember(selectedManagedClub, refreshKey) {
        selectedManagedClub?.let { profileManager.getClubBio(it) } ?: ""
    }

    // Üst kart içi düzenleme alanları
    var headerEditHandle by remember(currentHandle, selectedManagedClub) { mutableStateOf(currentHandle) }
    var headerEditTitle by remember(currentName, effectiveClubName, selectedManagedClub) {
        mutableStateOf(if (selectedManagedClub != null) effectiveClubName else currentName)
    }
    var headerEditBio by remember(currentBio, effectiveClubBio, selectedManagedClub) {
        mutableStateOf(if (selectedManagedClub != null) effectiveClubBio else currentBio)
    }

    val handleBack: () -> Unit = {
        if (isEditingHeaderCard) {
            isEditingHeaderCard = false
        } else if (showChangePassword) {
            showChangePassword = false
        } else if (selectedManagedClub != null) {
            selectedManagedClub = null
        } else {
            onNavigateBack()
        }
    }

    BackHandler {
        handleBack()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(warmCreamBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // -------------------------------------------------------------
        // 1. Üst Bar: Bağımsız Geri Ok Tuşu + Hamburger Menü + Arama Çubuğu
        // -------------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = handleBack,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = navNavy,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = "Menü",
                    tint = navNavy,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .background(greyCardBg, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (settingsSearchQuery.isEmpty()) {
                        Text(
                            text = "Ayarlarda ara...",
                            fontSize = 13.sp,
                            color = Color(0xFF7A7A7A)
                        )
                    }
                    BasicTextField(
                        value = settingsSearchQuery,
                        onValueChange = { settingsSearchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = navNavy, fontWeight = FontWeight.Medium),
                        cursorBrush = SolidColor(navNavy),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Ara",
                    tint = navNavy,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // -------------------------------------------------------------
        // 2. Seçilebilir Hesap / Yönetilen Topluluk Kartı
        //    - Sağ üst köşede kalem ikonu (basınca kart içi düzenlenir)
        //    - Sağ alt köşede gerçek profil / topluluk fotoğrafı
        // -------------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(greyCardBg)
                    .then(
                        if (isEditingHeaderCard || selectedTab == 0) {
                            Modifier.border(2.dp, Color(0xFF007AFF), RoundedCornerShape(12.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable(enabled = !isEditingHeaderCard) { showAccountSwitcher = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 36.dp) // Sağ üst kalem için boşluk
                ) {
                    if (isEditingHeaderCard) {
                        // DÜZENLEME MODU: Üst dikdörtgenin içi doğrudan düzenlenir
                        if (selectedManagedClub == null) {
                            Text(
                                text = "Kullanıcı Adı",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = navNavy
                            )
                            BasicTextField(
                                value = headerEditHandle,
                                onValueChange = { headerEditHandle = it },
                                singleLine = true,
                                textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = navNavy),
                                cursorBrush = SolidColor(navNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Text(
                            text = if (selectedManagedClub != null) "Topluluk Adı" else "Ad Soyad",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = navNavy
                        )
                        BasicTextField(
                            value = headerEditTitle,
                            onValueChange = { headerEditTitle = it },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = navNavy),
                            cursorBrush = SolidColor(navNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Açıklama",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = navNavy
                        )
                        BasicTextField(
                            value = headerEditBio,
                            onValueChange = { headerEditBio = it },
                            maxLines = 3,
                            textStyle = TextStyle(fontSize = 11.sp, color = Color(0xFF334155)),
                            cursorBrush = SolidColor(navNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    } else {
                        // NORMAL GÖRÜNÜM
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (selectedManagedClub != null) {
                                    "@${selectedManagedClub!!.tag.removePrefix("#")}"
                                } else {
                                    currentHandle
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = navNavy
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Hesap Seç",
                                tint = navNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (selectedManagedClub != null) effectiveClubName else currentName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = navNavy
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF16A34A))
                            )
                            if (selectedManagedClub != null) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSelectedClubAdmin) "Yönetici" else "Moderatör",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = navNavy,
                                    textDecoration = TextDecoration.Underline
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = if (selectedManagedClub != null) {
                                "Since 09.2023 • ${selectedManagedClub!!.members} Üye"
                            } else {
                                "Since 09.2023"
                            },
                            fontSize = 11.sp,
                            color = Color(0xFF6B7280)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = if (selectedManagedClub != null) effectiveClubBio else currentBio,
                            fontSize = 11.sp,
                            color = Color(0xFF6B7280),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 44.dp)
                        )
                    }
                }

                // SAĞ ÜST KÖŞEDE KALEM / KAYDET İKONU
                IconButton(
                    onClick = {
                        if (isEditingHeaderCard) {
                            if (selectedManagedClub != null) {
                                profileManager.updateClubInfo(
                                    clubId = selectedManagedClub!!.id,
                                    name = headerEditTitle,
                                    bio = headerEditBio
                                )
                                Toast.makeText(context, "Topluluk bilgileri güncellendi!", Toast.LENGTH_SHORT).show()
                            } else {
                                val updatedName = headerEditTitle.trim().ifBlank { currentName }
                                profileManager.updateProfile(
                                    name = updatedName,
                                    bio = headerEditBio.trim(),
                                    username = headerEditHandle.trim()
                                )
                                onProfileUpdated(updatedName)
                                Toast.makeText(context, "Profil kartı güncellendi!", Toast.LENGTH_SHORT).show()
                            }
                            isEditingHeaderCard = false
                        } else {
                            headerEditHandle = currentHandle
                            headerEditTitle = if (selectedManagedClub != null) effectiveClubName else currentName
                            headerEditBio = if (selectedManagedClub != null) effectiveClubBio else currentBio
                            isEditingHeaderCard = true
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(30.dp)
                ) {
                    Icon(
                        imageVector = if (isEditingHeaderCard) Icons.Filled.CheckCircle else Icons.Outlined.Edit,
                        contentDescription = if (isEditingHeaderCard) "Kaydet" else "Kartı Düzenle",
                        tint = navNavy,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // SAĞ ALT KÖŞEDE GERÇEK PROFİL / TOPLULUK FOTOĞRAFI (Pembe daire yerine!)
            val headerAvatarUrl = if (selectedManagedClub != null) selectedManagedClub!!.imageUrl else currentAvatarUrl
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, Color.White, CircleShape)
                    .clickable { showAccountSwitcher = true },
                contentAlignment = Alignment.Center
            ) {
                RemoteImage(
                    url = headerAvatarUrl,
                    contentDescription = if (selectedManagedClub != null) effectiveClubName else currentName,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            // Açılır Hesap / Yönetici Topluluk Seçim Menüsü
            DropdownMenu(
                expanded = showAccountSwitcher,
                onDismissRequest = { showAccountSwitcher = false },
                modifier = Modifier.background(Color.White)
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "KİŞİSEL HESAP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                    },
                    onClick = {},
                    enabled = false
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                            ) {
                                RemoteImage(url = currentAvatarUrl, contentDescription = currentName)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = currentName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = navNavy
                                )
                                Text(
                                    text = currentHandle,
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    },
                    onClick = {
                        selectedManagedClub = null
                        isEditingHeaderCard = false
                        showAccountSwitcher = false
                    }
                )

                HorizontalDivider(color = Color(0xFFE2E8F0))

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "YÖNETİCİSİ OLDUĞUN TOPLULUKLAR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                    },
                    onClick = {},
                    enabled = false
                )

                if (managedCommunities.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Yöneticisi olduğun topluluk yok",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        },
                        onClick = {},
                        enabled = false
                    )
                } else {
                    managedCommunities.forEach { club ->
                        val clubDisplayName = profileManager.getClubName(club)
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                    ) {
                                        RemoteImage(url = club.imageUrl, contentDescription = clubDisplayName)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "$clubDisplayName (Yönetici)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = navNavy
                                        )
                                        Text(
                                            text = "@${club.tag.removePrefix("#")} • ${club.members} Üye",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            },
                            onClick = {
                                selectedManagedClub = club
                                isEditingHeaderCard = false
                                showAccountSwitcher = false
                                showChangePassword = false
                            }
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "MODERATÖRÜ OLDUĞUN TOPLULUKLAR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                    },
                    onClick = {},
                    enabled = false
                )

                if (moderatedCommunities.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Moderatörü olduğun topluluk yok",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        },
                        onClick = {},
                        enabled = false
                    )
                } else {
                    moderatedCommunities.forEach { club ->
                        val clubDisplayName = profileManager.getClubName(club)
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                    ) {
                                        RemoteImage(url = club.imageUrl, contentDescription = clubDisplayName)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "$clubDisplayName (Moderatör)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = navNavy
                                        )
                                        Text(
                                            text = "@${club.tag.removePrefix("#")} • ${club.members} Üye",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            },
                            onClick = {
                                selectedManagedClub = club
                                isEditingHeaderCard = false
                                showAccountSwitcher = false
                                showChangePassword = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // -------------------------------------------------------------
        // 3. İçerik: Topluluk Ayarları (4 Sekme) veya Kişisel Hesap Ayarları
        // -------------------------------------------------------------
        if (selectedManagedClub != null) {
            val activeClub = selectedManagedClub!!

            // 2x2 Sekme Izgarası: Members | Privacy and Security / Post Types | Edit Community
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsModePill(
                        title = "Members",
                        icon = Icons.Outlined.Groups,
                        isSelected = selectedCommunityTab == 0,
                        activeColor = navNavy,
                        inactiveColor = inactiveTabGrey,
                        modifier = Modifier.weight(0.85f),
                        onClick = { selectedCommunityTab = 0 }
                    )
                    SettingsModePill(
                        title = "Privacy and Security",
                        icon = Icons.Outlined.Visibility,
                        isSelected = selectedCommunityTab == 1,
                        activeColor = navNavy,
                        inactiveColor = inactiveTabGrey,
                        modifier = Modifier.weight(1.25f),
                        onClick = { selectedCommunityTab = 1 }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsModePill(
                        title = "Post Types",
                        icon = Icons.Outlined.Article,
                        isSelected = selectedCommunityTab == 2,
                        activeColor = navNavy,
                        inactiveColor = inactiveTabGrey,
                        modifier = Modifier.weight(0.95f),
                        onClick = { selectedCommunityTab = 2 }
                    )
                    SettingsModePill(
                        title = "Edit Community",
                        icon = Icons.Outlined.Edit,
                        isSelected = selectedCommunityTab == 3,
                        activeColor = navNavy,
                        inactiveColor = inactiveTabGrey,
                        modifier = Modifier.weight(1.15f),
                        onClick = { selectedCommunityTab = 3 }
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            when (selectedCommunityTab) {
                0 -> CommunityMembersTabContent(
                    club = activeClub,
                    clubDisplayName = effectiveClubName,
                    isCurrentUserAdmin = isSelectedClubAdmin,
                    profileManager = profileManager,
                    navNavy = navNavy,
                    onTransferAdmin = { newAdminIdentifier, displayHandle ->
                        profileManager.transferCommunityAdmin(activeClub.id, newAdminIdentifier)
                        selectedManagedClub = null
                        Toast.makeText(
                            context,
                            "$effectiveClubName yöneticiliği $displayHandle kişisine devredildi!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
                1 -> CommunitySecurityTabContent(navNavy = navNavy, greyCardBg = greyCardBg)
                2 -> CommunityPostTypesTabContent(navNavy = navNavy, greyCardBg = greyCardBg)
                3 -> CommunityEditProfileTabContent(
                    club = activeClub,
                    initialName = effectiveClubName,
                    initialBio = effectiveClubBio,
                    navNavy = navNavy,
                    greyCardBg = greyCardBg,
                    onSave = { newName, newBio ->
                        profileManager.updateClubInfo(activeClub.id, newName, newBio)
                        headerEditTitle = newName
                        headerEditBio = newBio
                        Toast.makeText(context, "$newName topluluk ayarları kaydedildi!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        } else {
            // İki Sekme Butonu: Edit Profile ✎ | Privacy and Security 👁
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsModePill(
                    title = "Edit Profile",
                    icon = Icons.Outlined.Edit,
                    isSelected = selectedTab == 0,
                    activeColor = navNavy,
                    inactiveColor = inactiveTabGrey,
                    modifier = Modifier.weight(0.9f),
                    onClick = {
                        selectedTab = 0
                        showChangePassword = false
                    }
                )
                SettingsModePill(
                    title = "Privacy and Security",
                    icon = Icons.Outlined.Visibility,
                    isSelected = selectedTab == 1,
                    activeColor = navNavy,
                    inactiveColor = inactiveTabGrey,
                    modifier = Modifier.weight(1.25f),
                    onClick = {
                        selectedTab = 1
                        showChangePassword = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            when (selectedTab) {
                0 -> {
                    SettingsEditProfileContent(
                        initialFullName = currentName,
                        initialHandle = currentHandle,
                        navNavy = navNavy,
                        greyCardBg = greyCardBg,
                        onSave = { newFullName, newHandle ->
                            profileManager.updateProfile(name = newFullName, username = newHandle)
                            onProfileUpdated(newFullName)
                            Toast.makeText(context, "Profil bilgileri güncellendi!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                1 -> {
                    if (showChangePassword) {
                        SettingsChangePasswordContent(
                            navNavy = navNavy,
                            greyCardBg = greyCardBg,
                            onPasswordChanged = { showChangePassword = false }
                        )
                    } else {
                        SettingsSecurityContent(
                            navNavy = navNavy,
                            greyCardBg = greyCardBg,
                            onChangePasswordClick = { showChangePassword = true }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // -------------------------------------------------------------
        // 4. Alt Bağlantılar & Kırmızı Log Out (Kişisel Ayarlarda)
        // -------------------------------------------------------------
        if (selectedManagedClub == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text(
                    text = "User Regulations",
                    fontSize = 11.sp,
                    color = Color(0xFF8E8E8E),
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {
                        Toast.makeText(context, "User Regulations", Toast.LENGTH_SHORT).show()
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Privacy and Cookies",
                    fontSize = 11.sp,
                    color = Color(0xFF8E8E8E),
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {
                        Toast.makeText(context, "Privacy and Cookies", Toast.LENGTH_SHORT).show()
                    }
                )

                if (!showChangePassword) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Log Out",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB91C1C),
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clickable { onLogout() }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsModePill(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) activeColor else inactiveColor)
            .clickable { onClick() }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(15.dp)
        )
    }
}

// =====================================================================
// KİŞİSEL EKRAN 1: EDIT PROFILE
// =====================================================================
@Composable
private fun SettingsEditProfileContent(
    initialFullName: String,
    initialHandle: String,
    navNavy: Color,
    greyCardBg: Color,
    onSave: (String, String) -> Unit
) {
    val parts = initialFullName.trim().split(" ", limit = 2)
    var name by remember(initialFullName) { mutableStateOf(parts.getOrElse(0) { "" }) }
    var surname by remember(initialFullName) { mutableStateOf(parts.getOrElse(1) { "" }) }
    var userNameField by remember(initialHandle) { mutableStateOf(initialHandle.removePrefix("@")) }
    var phone by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SettingsIconTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = "Name",
            icon = Icons.Outlined.Person,
            showCheckmark = name.isNotBlank(),
            navNavy = navNavy,
            bgColor = greyCardBg
        )
        SettingsIconTextField(
            value = surname,
            onValueChange = { surname = it },
            placeholder = "Surname",
            icon = Icons.Outlined.Person,
            showCheckmark = surname.isNotBlank(),
            navNavy = navNavy,
            bgColor = greyCardBg
        )
        SettingsIconTextField(
            value = userNameField,
            onValueChange = { userNameField = it },
            placeholder = "User Name",
            icon = Icons.Outlined.Person,
            showCheckmark = false,
            navNavy = navNavy,
            bgColor = greyCardBg
        )
        SettingsIconTextField(
            value = phone,
            onValueChange = { phone = it },
            placeholder = "+90 --- --- -- --",
            icon = Icons.Outlined.Phone,
            showCheckmark = true,
            navNavy = navNavy,
            bgColor = greyCardBg
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                val combined = listOf(name.trim(), surname.trim()).filter { it.isNotBlank() }.joinToString(" ")
                onSave(combined.ifBlank { initialFullName }, userNameField.trim().ifBlank { initialHandle })
            },
            modifier = Modifier
                .width(120.dp)
                .height(44.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = navNavy)
        ) {
            Text(
                text = "ENTER",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun SettingsIconTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    showCheckmark: Boolean = false,
    isPassword: Boolean = false,
    navNavy: Color,
    bgColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(bgColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = navNavy,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 12.sp,
                    color = Color(0xFF9CA3AF)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = TextStyle(fontSize = 13.sp, color = navNavy, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(navNavy),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (showCheckmark) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Onaylı",
                tint = navNavy,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// =====================================================================
// KİŞİSEL EKRAN 2: PRIVACY AND SECURITY
// =====================================================================
@Composable
private fun SettingsSecurityContent(
    navNavy: Color,
    greyCardBg: Color,
    onChangePasswordClick: () -> Unit
) {
    var onlineStatus by remember { mutableStateOf(true) }
    var twoStepVerification by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsSwitchCardRow(
            icon = Icons.Outlined.Language,
            title = "Online Status",
            subtitle = "People Can See You're Online",
            checked = onlineStatus,
            onCheckedChange = { onlineStatus = it },
            navNavy = navNavy,
            greyCardBg = greyCardBg
        )

        SettingsSwitchCardRow(
            icon = Icons.Outlined.Person,
            title = "Two-Step Verification",
            subtitle = "Send a Code While Signing In",
            checked = twoStepVerification,
            onCheckedChange = { twoStepVerification = it },
            navNavy = navNavy,
            greyCardBg = greyCardBg
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(greyCardBg)
                .clickable { onChangePasswordClick() }
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = navNavy,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Change Password",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = navNavy
                    )
                    Text(
                        text = "****** ********",
                        fontSize = 11.sp,
                        color = navNavy
                    )
                }
            }
            Icon(
                imageVector = Icons.Outlined.MoreHoriz,
                contentDescription = "Düzenle",
                tint = navNavy,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// =====================================================================
// KİŞİSEL EKRAN 3: CHANGE PASSWORD
// =====================================================================
@Composable
private fun SettingsChangePasswordContent(
    navNavy: Color,
    greyCardBg: Color,
    onPasswordChanged: () -> Unit
) {
    val context = LocalContext.current
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Use a strong password to keep your account secure. It must be at least 8 characters long and include letters, numbers, and special characters.",
            fontSize = 11.sp,
            color = navNavy,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))

        SettingsIconTextField(
            value = currentPassword,
            onValueChange = { currentPassword = it },
            placeholder = "Current Password",
            icon = Icons.Outlined.Lock,
            isPassword = true,
            navNavy = navNavy,
            bgColor = greyCardBg
        )
        SettingsIconTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            placeholder = "New Password",
            icon = Icons.Outlined.Lock,
            isPassword = true,
            navNavy = navNavy,
            bgColor = greyCardBg
        )
        SettingsIconTextField(
            value = confirmNewPassword,
            onValueChange = { confirmNewPassword = it },
            placeholder = "Confirm New Password",
            icon = Icons.Outlined.Lock,
            isPassword = true,
            navNavy = navNavy,
            bgColor = greyCardBg
        )

        Text(
            text = "Forgot Your Password?",
            fontSize = 11.sp,
            color = navNavy,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable {
                Toast.makeText(context, "Şifre sıfırlama bağlantısı e-posta adresinize gönderildi", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                if (newPassword.length < 8) {
                    Toast.makeText(context, "Yeni şifre en az 8 karakter olmalıdır", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (newPassword != confirmNewPassword) {
                    Toast.makeText(context, "Şifreler eşleşmiyor!", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                Toast.makeText(context, "Şifreniz başarıyla değiştirildi!", Toast.LENGTH_SHORT).show()
                onPasswordChanged()
            },
            modifier = Modifier
                .width(120.dp)
                .height(44.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = navNavy)
        ) {
            Text(
                text = "ENTER",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 0.5.sp
            )
        }
    }
}

// =====================================================================
// TOPLULUK EKRANI 1: EDIT COMMUNITY (Görsel 1)
// =====================================================================
@Composable
private fun CommunityEditProfileTabContent(
    club: MockClub,
    initialName: String,
    initialBio: String,
    navNavy: Color,
    greyCardBg: Color,
    onSave: (String, String) -> Unit
) {
    var communityName by remember(club.id, initialName) { mutableStateOf(initialName) }
    var communityDescription by remember(club.id, initialBio) { mutableStateOf(initialBio) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Change Community Name Kutusu
        SettingsIconTextField(
            value = communityName,
            onValueChange = { communityName = it },
            placeholder = "Change Community Name",
            icon = Icons.Outlined.Groups,
            showCheckmark = false,
            navNavy = navNavy,
            bgColor = greyCardBg
        )

        // Change Description Büyük Gri Kutu
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .background(greyCardBg, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = navNavy,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Change Description",
                    fontSize = 12.sp,
                    color = Color(0xFF8E8E8E),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            BasicTextField(
                value = communityDescription,
                onValueChange = { communityDescription = it },
                textStyle = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF4B5563),
                    lineHeight = 17.sp
                ),
                cursorBrush = SolidColor(navNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 70.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                onSave(
                    communityName.trim().ifBlank { initialName },
                    communityDescription.trim().ifBlank { initialBio }
                )
            },
            modifier = Modifier
                .width(120.dp)
                .height(44.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = navNavy)
        ) {
            Text(
                text = "ENTER",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 0.5.sp
            )
        }
    }
}

// =====================================================================
// TOPLULUK EKRANI 2: PRIVACY AND SECURITY (Görsel 2)
// =====================================================================
@Composable
private fun CommunitySecurityTabContent(
    navNavy: Color,
    greyCardBg: Color
) {
    var communityNotifications by remember { mutableStateOf(true) }
    var automaticBan by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsSwitchCardRow(
            icon = Icons.Outlined.Language,
            title = "Community Notifications",
            subtitle = "Get updates on new posts",
            checked = communityNotifications,
            onCheckedChange = { communityNotifications = it },
            navNavy = navNavy,
            greyCardBg = greyCardBg
        )

        SettingsSwitchCardRow(
            icon = Icons.Outlined.Block,
            title = "Automatic Ban",
            subtitle = "Automatically block spam",
            checked = automaticBan,
            onCheckedChange = { automaticBan = it },
            navNavy = navNavy,
            greyCardBg = greyCardBg
        )
    }
}

// =====================================================================
// TOPLULUK EKRANI 3: MEMBERS (Görsel 3: Moderators & Members)
// =====================================================================
@Composable
private fun CommunityMembersTabContent(
    club: MockClub,
    clubDisplayName: String,
    isCurrentUserAdmin: Boolean,
    profileManager: ProfileDataManager,
    navNavy: Color,
    onTransferAdmin: (identifier: String, displayHandle: String) -> Unit
) {
    val context = LocalContext.current
    val version = PostInteractionManager.globalInteractionVersion
    val members = remember(club.id, version) {
        profileManager.getClubMemberProfiles(club.id)
    }

    var pendingTransferMember by remember { mutableStateOf<PersistedClubMember?>(null) }

    val moderators = members.filter { it.isAdmin || it.isModerator }
    val regularMembers = members.filter { !it.isAdmin && !it.isModerator }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Moderators",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = navNavy
        )

        moderators.forEach { mod ->
            CommunityMemberRow(
                member = mod,
                isCurrentUserAdmin = isCurrentUserAdmin,
                navNavy = navNavy,
                onToggleModerator = {
                    profileManager.setClubModerator(club.id, mod.identifier, isModerator = false)
                    Toast.makeText(context, "${mod.handle} normal üyeye düşürüldü", Toast.LENGTH_SHORT).show()
                },
                onTransferAdmin = {
                    pendingTransferMember = mod
                },
                onRemoveMember = {
                    profileManager.removeClubMember(club.id, mod.identifier)
                    Toast.makeText(context, "${mod.handle} topluluktan çıkarıldı", Toast.LENGTH_SHORT).show()
                }
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = Color(0xFFD1D5DB), thickness = 1.dp)
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Members",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = navNavy
        )

        if (regularMembers.isEmpty()) {
            Text(
                text = "Henüz normal üye bulunmuyor",
                fontSize = 12.sp,
                color = Color.Gray
            )
        } else {
            regularMembers.forEach { member ->
                CommunityMemberRow(
                    member = member,
                    isCurrentUserAdmin = isCurrentUserAdmin,
                    navNavy = navNavy,
                    onToggleModerator = {
                        profileManager.setClubModerator(club.id, member.identifier, isModerator = true)
                        Toast.makeText(context, "${member.handle} moderatör yapıldı", Toast.LENGTH_SHORT).show()
                    },
                    onTransferAdmin = {
                        pendingTransferMember = member
                    },
                    onRemoveMember = {
                        profileManager.removeClubMember(club.id, member.identifier)
                        Toast.makeText(context, "${member.handle} topluluktan çıkarıldı", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    pendingTransferMember?.let { targetMember ->
        AlertDialog(
            onDismissRequest = { pendingTransferMember = null },
            title = {
                Text(
                    text = "Yöneticiliği Devret",
                    fontWeight = FontWeight.Bold,
                    color = navNavy
                )
            },
            text = {
                Text(
                    text = "$clubDisplayName topluluğunun yöneticiliğini ${targetMember.handle} kişisine devretmek istediğinden emin misin? Devrettikten sonra bu topluluğun yönetici yetkileri devredilir."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingTransferMember = null
                        onTransferAdmin(targetMember.identifier, targetMember.handle)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = navNavy)
                ) {
                    Text("Devret", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingTransferMember = null }) {
                    Text("Vazgeç", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
private fun CommunityMemberRow(
    member: PersistedClubMember,
    isCurrentUserAdmin: Boolean,
    navNavy: Color,
    onToggleModerator: () -> Unit,
    onTransferAdmin: () -> Unit,
    onRemoveMember: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val showMenu = !member.isAdmin && !member.isCurrentUser && (isCurrentUserAdmin || !member.isModerator)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE2E8F0))
            ) {
                RemoteImage(url = member.avatarUrl, contentDescription = member.handle)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = member.handle,
                fontSize = 13.sp,
                fontWeight = if (member.isAdmin) FontWeight.Bold else FontWeight.Medium,
                color = navNavy
            )
            if (member.isAdmin) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .background(navNavy.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (member.isCurrentUser) "Yönetici (Sen)" else "Yönetici",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = navNavy
                    )
                }
            } else if (member.isModerator) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Moderatör",
                    tint = navNavy,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (showMenu) {
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreHoriz,
                        contentDescription = "Üye Seçenekleri",
                        tint = navNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    if (isCurrentUserAdmin) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Yöneticiliği Devret",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = navNavy
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onTransferAdmin()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (member.isModerator) "Moderatörlükten Çıkar" else "Moderatör Yap",
                                    fontSize = 12.sp,
                                    color = navNavy
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleModerator()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Topluluktan Çıkar",
                                fontSize = 12.sp,
                                color = Color(0xFFDC2626)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRemoveMember()
                        }
                    )
                }
            }
        }
    }
}

// =====================================================================
// TOPLULUK EKRANI 4: POST TYPES (Görsel 4)
// =====================================================================
@Composable
private fun CommunityPostTypesTabContent(
    navNavy: Color,
    greyCardBg: Color
) {
    var allowText by remember { mutableStateOf(true) }
    var allowLinks by remember { mutableStateOf(true) }
    var allowImage by remember { mutableStateOf(true) }
    var allowVideo by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SettingsSwitchCardRow(
            icon = Icons.Outlined.Subject,
            title = "Text",
            subtitle = "Allow posts that are primarily text",
            checked = allowText,
            onCheckedChange = { allowText = it },
            navNavy = navNavy,
            greyCardBg = greyCardBg
        )

        SettingsSwitchCardRow(
            icon = Icons.Outlined.Link,
            title = "Links",
            subtitle = "Allow posts that contain links",
            checked = allowLinks,
            onCheckedChange = { allowLinks = it },
            navNavy = navNavy,
            greyCardBg = greyCardBg
        )

        SettingsSwitchCardRow(
            icon = Icons.Outlined.Image,
            title = "Image",
            subtitle = "Allow image posts",
            checked = allowImage,
            onCheckedChange = { allowImage = it },
            navNavy = navNavy,
            greyCardBg = greyCardBg
        )

        SettingsSwitchCardRow(
            icon = Icons.Outlined.PlayCircle,
            title = "Video",
            subtitle = "Allow posts with videos",
            checked = allowVideo,
            onCheckedChange = { allowVideo = it },
            navNavy = navNavy,
            greyCardBg = greyCardBg
        )
    }
}

@Composable
private fun SettingsSwitchCardRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    navNavy: Color,
    greyCardBg: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .background(greyCardBg, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = navNavy,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = navNavy
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = navNavy
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = navNavy,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCBD5E1)
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    ECampusTheme {
        SettingsScreen(
            userName = "Furkan Suncul",
            onNavigateBack = {},
            onLogout = {}
        )
    }
}
