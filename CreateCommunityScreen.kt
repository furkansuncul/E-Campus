package com.example.e_campus

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateNewCommunityScreen(
    onNavigateBack: () -> Unit,
    onCommunityCreated: (MockClub) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler {
        onNavigateBack()
    }

    val context = LocalContext.current
    val profileManager = remember { ProfileDataManager(context) }

    val warmCreamBg = Color(0xFFFFFBF7)
    val deepNavy = Color(0xFF2B2D6E)
    val backArrowBlue = Color(0xFF0F4C81)
    val chipUnselectedGrey = Color(0xFF8C8C8C)
    val inputGrey = Color(0xFFDCDCDC)

    val topics = remember {
        listOf(
            "Academic", "Social", "Club",
            "Solidarity", "Chat", "Sports",
            "Games", "Hobbies", "Art",
            "Cinema", "Popular Culture", "Second-Hand Shopping"
        )
    }

    val selectedTopics = remember { mutableStateListOf<String>() }
    var communityName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(warmCreamBg)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        // 1. Üst Başlık: Bağımsız Geri Ok Tuşu + Create New Community Başlığı
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = deepNavy,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Create New Community",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = deepNavy
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 2. Konu Seçimi Bölümü (En fazla 3 adet seçilebilir)
        Text(
            text = "What is your community about?",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = deepNavy
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Choose a topic that will help students explore their community.",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = deepNavy.copy(alpha = 0.9f),
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "En fazla 3 adet seçebilirsin (${selectedTopics.size}/3)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selectedTopics.size == 3) backArrowBlue else Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            topics.forEach { topic ->
                val isSelected = selectedTopics.contains(topic)
                val isLimitReached = selectedTopics.size >= 3 && !isSelected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isSelected -> deepNavy
                                isLimitReached -> chipUnselectedGrey.copy(alpha = 0.55f)
                                else -> chipUnselectedGrey
                            }
                        )
                        .clickable {
                            if (isSelected) {
                                selectedTopics.remove(topic)
                            } else if (selectedTopics.size < 3) {
                                selectedTopics.add(topic)
                            } else {
                                Toast.makeText(context, "En fazla 3 konu seçebilirsin", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = topic,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 3. Topluluk Adı ve Açıklama Bölümü
        Text(
            text = "Tell us about your community",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = deepNavy
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "The community name and description help people understand the community",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = deepNavy.copy(alpha = 0.9f),
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Community Name Kutusu
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(inputGrey)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (communityName.isEmpty()) {
                Text(
                    text = "Community Name",
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E8E)
                )
            }
            BasicTextField(
                value = communityName,
                onValueChange = { if (it.length <= 40) communityName = it },
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = deepNavy
                ),
                cursorBrush = SolidColor(deepNavy),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Description Kutusu
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 185.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(inputGrey)
                .padding(14.dp),
            contentAlignment = Alignment.TopStart
        ) {
            if (description.isEmpty()) {
                Text(
                    text = "Description",
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E8E)
                )
            }
            BasicTextField(
                value = description,
                onValueChange = { if (it.length <= 300) description = it },
                textStyle = TextStyle(
                    fontSize = 13.sp,
                    color = Color(0xFF1E293B),
                    lineHeight = 18.sp
                ),
                cursorBrush = SolidColor(deepNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 155.dp)
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // 4. Ortalanmış CREATE Butonu
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    val newClub = profileManager.createCommunity(
                        name = communityName,
                        description = description,
                        topics = selectedTopics.toList()
                    )
                    Toast.makeText(context, "${newClub.name} topluluğu oluşturuldu! 🎉", Toast.LENGTH_SHORT).show()
                    onCommunityCreated(newClub)
                },
                enabled = communityName.isNotBlank(),
                modifier = Modifier
                    .width(156.dp)
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = deepNavy,
                    disabledContainerColor = Color(0xFF94A3B8)
                )
            ) {
                Text(
                    text = "CREATE",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.8.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
