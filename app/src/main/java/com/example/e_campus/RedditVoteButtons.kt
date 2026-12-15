package com.example.e_campus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Reddit Tarzı Upvote / Downvote Buton Bileşeni
 *
 * @param score Gönderinin / yorumun toplam net puanı (upvotes - downvotes). Negatif değer alabilir (örn: -100).
 * @param voteStatus Kullanıcının oy durumu: 1 (Upvoted), -1 (Downvoted), 0 (Oy yok)
 * @param onUpvote Upvote butonuna tıklandığında tetiklenir
 * @param onDownvote Downvote butonuna tıklandığında tetiklenir
 * @param isSmall Yorum ve alt yanıtlar için daha kompakt görünüm sağlar
 */
@Composable
fun RedditVoteButtons(
    score: Int,
    voteStatus: Int,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
    modifier: Modifier = Modifier,
    isSmall: Boolean = false
) {
    val upvoteColor = Color(0xFFFF4500)   // Reddit İkonik Turuncu-Kırmızı
    val downvoteColor = Color(0xFF7193FF) // Reddit İkonik Açık Mavi (Periwinkle)
    val neutralColor = Color(0xFF64748B)  // Nötr Gri

    val iconSize = if (isSmall) 14.dp else 18.dp
    val fontSize = if (isSmall) 11.sp else 12.sp
    val containerHeight = if (isSmall) 26.dp else 32.dp
    val paddingH = if (isSmall) 6.dp else 8.dp

    val scoreColor = when {
        voteStatus == 1 -> upvoteColor
        voteStatus == -1 -> downvoteColor
        score < 0 -> downvoteColor
        else -> Color(0xFF1E293B)
    }

    val borderColor = when (voteStatus) {
        1 -> upvoteColor.copy(alpha = 0.35f)
        -1 -> downvoteColor.copy(alpha = 0.35f)
        else -> Color(0xFFE2E8F0)
    }

    Row(
        modifier = modifier
            .height(containerHeight)
            .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(containerHeight / 2))
            .border(1.dp, borderColor, shape = RoundedCornerShape(containerHeight / 2))
            .padding(horizontal = paddingH),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // 1. UPVOTE BUTONU
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onUpvote() }
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowUpward,
                contentDescription = "Upvote",
                tint = if (voteStatus == 1) upvoteColor else neutralColor,
                modifier = Modifier.size(iconSize)
            )
        }

        Spacer(modifier = Modifier.width(if (isSmall) 4.dp else 6.dp))

        // 2. NET PUAN (Pozitif, 0 veya Negatif örn: -100)
        Text(
            text = "$score",
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = scoreColor
        )

        Spacer(modifier = Modifier.width(if (isSmall) 4.dp else 6.dp))

        // 3. DOWNVOTE BUTONU
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onDownvote() }
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowDownward,
                contentDescription = "Downvote",
                tint = if (voteStatus == -1) downvoteColor else neutralColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

