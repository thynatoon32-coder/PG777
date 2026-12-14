package com.example.pg77slot.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pg77slot.data.GameRepository
import java.text.NumberFormat
import java.util.Locale

data class CatalogGame(
    val id: String,
    val title: String,
    val provider: String,
    val badge: String,
    val category: String,
    val colorStart: Color,
    val colorEnd: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LobbyScreen(
    onSelectGame: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val balance by GameRepository.balance.collectAsState()
    val username by GameRepository.username.collectAsState()

    val formatCurrency = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
        }
    }

    var selectedCategory by remember { mutableStateOf("populer") }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "populer" to "Populer",
        "new" to "New",
        "favorit" to "Favorit",
        "kasino" to "Kasino",
        "slots" to "Slots",
        "bandar" to "Bandar & Poker"
    )

    val games = listOf(
        CatalogGame("gatotkaca", "Gates of Gatot Kaca 1000", "Pragmatic Play", "TOP", "populer", Color(0xFF713F12), Color(0xFF451A03)),
        CatalogGame("wildbounty", "Wild Bounty Showdown", "PG Soft", "HOT", "populer", Color(0xFF831843), Color(0xFF500724)),
        CatalogGame("mahjong", "Mahjong Ways 2", "PG Soft", "HOT", "slots", Color(0xFF14532D), Color(0xFF052E16)),
        CatalogGame("aztec", "Aztec Gems", "Pragmatic Play", "HOT", "kasino", Color(0xFF1E3A8A), Color(0xFF172554)),
        CatalogGame("sweet", "Sweet Bonanza 1000", "Pragmatic Play", "TOP", "slots", Color(0xFF831843), Color(0xFF4C0519)),
        CatalogGame("starlight", "Starlight Princess 1000", "Pragmatic Play", "TOP", "new", Color(0xFF581C87), Color(0xFF3B0764))
    )

    val filteredGames = games.filter {
        if (selectedCategory == "populer" || selectedCategory == "slots") true
        else if (selectedCategory == "new") it.category == "new"
        else if (selectedCategory == "favorit") true
        else if (selectedCategory == "kasino") it.provider == "Pragmatic Play"
        else true
    }

    var selectedGameId by remember { mutableStateOf("gatotkaca") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF32A8DF), Color(0xFF8CD6F8), Color(0xFFF4E2B8), Color(0xFFDEB878))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Profile Capsule
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF0F294A).copy(alpha = 0.9f),
                        border = BorderStroke(2.dp, Color(0xFFFACC15))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFACC15)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF451A03), modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(text = username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = "ID: 12345678", color = Color(0xFFBAE6FD), fontSize = 10.sp)
                            }
                        }
                    }

                    // Balance Capsule
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF0F294A).copy(alpha = 0.9f),
                        border = BorderStroke(2.dp, Color(0xFFFACC15))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEAB308)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "$", color = Color(0xFF451A03), fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                            Text(
                                text = formatCurrency.format(balance).replace("Rp", "Rp "),
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            IconButton(
                                onClick = {
                                    GameRepository.updateBalance(250000L)
                                    toastMessage = "+Rp 250.000 Koin Virtual ditambahkan!"
                                },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = "Top Up", tint = Color(0xFF4ADE80))
                            }
                        }
                    }
                }

                // Top Right Icons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopIconButton(icon = Icons.Default.Receipt, label = "Transaksi", onClick = onOpenHistory)
                    TopIconButton(icon = Icons.Default.Settings, label = "Profil", onClick = onOpenProfile)
                    TopIconButton(icon = Icons.Default.ExitToApp, label = "Keluar", onClick = onLogout)
                }
            }

            // Category Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories.size) { index ->
                    val (catId, catLabel) = categories[index]
                    val isActive = selectedCategory == catId
                    Button(
                        onClick = { selectedCategory = catId },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) Color(0xFFFDE047) else Color(0xFF2563EB)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.5f.dp, if (isActive) Color.White else Color(0xFF93C5FD)),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = catLabel,
                            color = if (isActive) Color(0xFF1E1B4B) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Game Catalog Grid (5 Columns on Landscape)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredGames) { game ->
                        val isSelected = selectedGameId == game.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clickable {
                                    selectedGameId = game.id
                                    if (game.id == "gatotkaca" || game.id == "wildbounty") {
                                        onSelectGame(game.id)
                                    } else {
                                        toastMessage = "Membuka ${game.title}..."
                                    }
                                }
                                .border(
                                    width = if (isSelected) 3.dp else 2.dp,
                                    color = if (isSelected) Color(0xFF38BDF8) else Color(0xFFFDE047),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(game.colorStart, game.colorEnd)
                                        )
                                    )
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFFEF4444)
                                    ) {
                                        Text(
                                            text = game.badge,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Casino,
                                        contentDescription = null,
                                        tint = Color(0xFFFDE047),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = game.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = game.provider,
                                        color = Color(0xFFFDE047),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Dock
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = Color(0xFF1D4ED8),
                border = BorderStroke(2.dp, Color(0xFF60A5FA)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { toastMessage = "Live Chat Customer Service aktif 24 jam" },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDE047)),
                            shape = RoundedCornerShape(24.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF1E1B4B), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Live Chat", color = Color(0xFF1E1B4B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                GameRepository.updateBalance(500000L)
                                toastMessage = "Bonus Promosi +Rp 500.000 diklaim!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Promosi", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    // Start Game Button
                    Button(
                        onClick = {
                            if (selectedGameId == "gatotkaca" || selectedGameId == "wildbounty") {
                                onSelectGame(selectedGameId)
                            } else {
                                onSelectGame("gatotkaca")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(2.dp, Color(0xFFFEF9C3)),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF1E1B4B), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(text = "MULAI", color = Color(0xFF1E1B4B), fontWeight = FontWeight.Black, fontSize = 12.sp)
                            Text(text = "GAME", color = Color(0xFF1E1B4B), fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Toast Popup
        if (toastMessage != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 60.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(2.dp, Color(0xFFFACC15))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(18.dp))
                    Text(text = toastMessage!!, color = Color(0xFFFEF08A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            LaunchedEffect(toastMessage) {
                kotlinx.coroutines.delay(2200)
                toastMessage = null
            }
        }
    }
}

@Composable
fun TopIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF1E293B).copy(alpha = 0.85f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(18.dp))
            Text(text = label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}
