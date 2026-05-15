package com.example.gokulahealth.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gokulahealth.ui.theme.*
import com.example.gokulahealth.viewmodel.CattleViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CattleDetailScreen(
    cattleId: Int,
    onNavigateBack: () -> Unit,
    onMilkDiary: (Int, String) -> Unit,
    onVaccinations: (Int, String) -> Unit,
    onYieldGraph: (Int, String) -> Unit,
    onAiChat: (Int, String) -> Unit,
    viewModel: CattleViewModel = viewModel()
) {
    val allCattle by viewModel.allCattle.collectAsState()
    val cattle = allCattle.find { it.id == cattleId }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        cattle?.name ?: "Cattle Detail",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LeafGreen
                )
            )
        }
    ) { paddingValues ->
        if (cattle == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = Green40) }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Cream99)
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Hero section with gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(LeafGreen, Green40, Cream99),
                                endY = 400f
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Photo
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Amber90, Green90)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cattle.photoPath != null) {
                                AsyncImage(
                                    model = File(cattle.photoPath),
                                    contentDescription = cattle.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text("🐄", fontSize = 52.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = cattle.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${cattle.breed} · ${cattle.gender}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldAccent.copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = "🏷️ ${cattle.earTagId}",
                                modifier = Modifier.padding(
                                    horizontal = 16.dp,
                                    vertical = 6.dp
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Info card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "📋 Cattle Information",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = LeafGreen
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoRow(label = "🐂 Breed", value = cattle.breed)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = WarmGray90
                        )
                        InfoRow(label = "⚥ Gender", value = cattle.gender)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = WarmGray90
                        )
                        InfoRow(
                            label = "🎂 Date of Birth",
                            value = dateFormatter.format(Date(cattle.dateOfBirth))
                        )
                        if (cattle.purchasePrice > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = WarmGray90
                            )
                            InfoRow(
                                label = "💰 Purchase Price",
                                value = "₹${cattle.purchasePrice.toInt()}"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions section
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = WarmGray10,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Action grid
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionCard(
                            emoji = "🥛",
                            title = "Milk Diary",
                            subtitle = "Log daily yield",
                            gradientColors = listOf(
                                Color(0xFFE3F2FD),
                                Color(0xFFBBDEFB)
                            ),
                            accentColor = SkyBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { onMilkDiary(cattle.id, cattle.name) }
                        )
                        ActionCard(
                            emoji = "💉",
                            title = "Vaccinations",
                            subtitle = "Schedule & track",
                            gradientColors = listOf(Terra90, Color(0xFFFFCDD2)),
                            accentColor = Terra40,
                            modifier = Modifier.weight(1f),
                            onClick = { onVaccinations(cattle.id, cattle.name) }
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionCard(
                            emoji = "📈",
                            title = "Yield Graph",
                            subtitle = "30-day trend",
                            gradientColors = listOf(Green90, Color(0xFFC8E6C9)),
                            accentColor = LeafGreen,
                            modifier = Modifier.weight(1f),
                            onClick = { onYieldGraph(cattle.id, cattle.name) }
                        )
                        ActionCard(
                            emoji = "🤖",
                            title = "AI Vet Chat",
                            subtitle = "Ask anything",
                            gradientColors = listOf(Amber90, Color(0xFFFFE0B2)),
                            accentColor = Amber40,
                            modifier = Modifier.weight(1f),
                            onClick = { onAiChat(cattle.id, cattle.name) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = WarmGray10
        )
    }
}

@Composable
fun ActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    gradientColors: List<Color>,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(gradientColors))
                .padding(16.dp)
        ) {
            Column {
                Text(emoji, fontSize = 32.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = WarmGray10
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}