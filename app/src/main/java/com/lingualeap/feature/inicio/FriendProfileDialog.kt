package com.lingualeap.feature.inicio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualeap.data.model.League
import com.lingualeap.data.model.User
import java.text.SimpleDateFormat
import java.util.*
import com.lingualeap.R
import com.lingualeap.ui.theme.*

@Composable
fun FriendProfileDialog(
    user: User,
    onDismiss: () -> Unit
) {
    val league = League.entries.firstOrNull { it.name == user.currentLeague } ?: League.BRONZE
    val leagueEmoji = when(league) {
        League.BRONZE -> "🥉"
        League.SILVER -> "🥈"
        League.GOLD -> "🥇"
        League.DIAMOND -> "💎"
        League.CHAMPION -> "🏆"
    }
    val memberSinceDate = if (user.memberSince > 0) {
        try {
            SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date(user.memberSince))
        } catch (_: Exception) { "—" }
    } else "—"

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceBg)
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF94A3B8))), CircleShape)
                        .border(3.dp, league.color(), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user.avatarInitials, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }

                Spacer(Modifier.height(12.dp))

                Text(user.name, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)

                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$leagueEmoji ", fontSize = 16.sp)
                    Text(league.displayName, color = league.color(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(20.dp))

                // Stats grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem(stringResource(R.string.friend_stat_total_xp), "${user.totalXp}", Icons.Rounded.Star, SunYellow)
                    StatItem(stringResource(R.string.friend_stat_weekly), "${user.weeklyXp}", Icons.Rounded.TrendingUp, NeonCyan)
                    StatItem(stringResource(R.string.friend_stat_streak), "🔥 ${user.streakDays}", Icons.Rounded.LocalFireDepartment, CoralOrange)
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem(stringResource(R.string.friend_stat_lessons), "${user.completedLessons.size}", Icons.Rounded.MenuBook, AccentBlue)
                    StatItem(stringResource(R.string.friend_stat_member), memberSinceDate, Icons.Rounded.CalendarMonth, TextSecondary)
                    StatItem(stringResource(R.string.friend_stat_friends), "${user.friendsIds.size}", Icons.Rounded.People, Color(0xFF10B981))
                }

                Spacer(Modifier.height(24.dp))

                // Badges section
                if (user.unlockedBadges.isNotEmpty()) {
                    Text(
                        stringResource(R.string.friend_section_badges),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        user.unlockedBadges.take(5).forEach { badge ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SunYellow.copy(alpha = 0.15f), CircleShape)
                                    .border(1.dp, SunYellow.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🏅", fontSize = 18.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.friend_button_close), color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

private fun League.color(): Color = Color(this.colorHex)
