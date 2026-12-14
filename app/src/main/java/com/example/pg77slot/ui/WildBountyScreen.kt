package com.example.pg77slot.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pg77slot.data.GameRepository
import com.example.pg77slot.utils.SoundEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*
import kotlin.random.Random

data class WildSymbol(
    val id: String,
    val name: String,
    val color: Color,
    val isGoldFramed: Boolean = false,
    val isWild: Boolean = false,
    val isScatter: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WildBountyScreen(onBackToLobby: () -> Unit) {
    val balance by GameRepository.balance.collectAsState()
    val formatCurrency = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    val betLevels = listOf(1000L, 2000L, 5000L, 10000L, 25000L, 50000L, 100000L)
    var betIndex by remember { mutableStateOf(1) }
    val currentBet = betLevels[betIndex]

    var isSpinning by remember { mutableStateOf(false) }
    var winAmount by remember { mutableStateOf(0L) }
    var multiplier by remember { mutableStateOf(1) }

    val symbols = listOf(
        WildSymbol("revolver", "Revolver", Color(0xFF94A3B8)),
        WildSymbol("outlaw", "Bandana Outlaw", Color(0xFFEF4444)),
        WildSymbol("flask", "Flask Rum", Color(0xFF22C55E)),
        WildSymbol("hat", "Sheriff Hat", Color(0xFFEAB308)),
        WildSymbol("A", "Ace", Color(0xFF3B82F6), isGoldFramed = true),
        WildSymbol("K", "King", Color(0xFFA855F7)),
        WildSymbol("wild", "Cowgirl Wild", Color(0xFFFFD700), isWild = true),
        WildSymbol("scatter", "Gold Bars Scatter", Color(0xFFFFD700), isScatter = true)
    )

    var gridState by remember {
        mutableStateOf(List(24) { symbols[Random.nextInt(symbols.size - 2)] })
    }

    val coroutineScope = rememberCoroutineScope()

    fun spin() {
        if (balance < currentBet) return
        GameRepository.updateBalance(-currentBet)
        isSpinning = true
        winAmount = 0L
        SoundEngine.playSpin()

        coroutineScope.launch {
            delay(400)
            val newGrid = List(24) {
                symbols[Random.nextInt(symbols.size)]
            }
            gridState = newGrid

            val matched = newGrid.count { it.isWild || it.isGoldFramed }
            if (matched >= 2) {
                multiplier = (multiplier * 2).coerceAtMost(1024)
                val baseWin = currentBet * matched * 2
                val totalWin = baseWin * multiplier
                winAmount = totalWin
                GameRepository.updateBalance(totalWin)
                GameRepository.addHistory("Wild Bounty Showdown", currentBet, totalWin)
                SoundEngine.playWin()
            } else {
                multiplier = 1
            }

            if (newGrid.any { it.isScatter }) {
                SoundEngine.playScatter()
            }

            isSpinning = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF4C0519), Color(0xFF1A0D06))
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
                IconButton(
                    onClick = {
                        SoundEngine.playClick()
                        onBackToLobby()
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color(0xFF831843), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Text(
                    text = "WILD BOUNTY SHOWDOWN",
                    color = Color(0xFFFACC15),
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF29150B)
                ) {
                    Text(
                        text = formatCurrency.format(balance).replace("Rp", "Rp "),
                        color = Color(0xFFFACC15),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Multiplier Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFB45309),
                    border = BorderStroke(1.dp, Color(0xFFFACC15))
                ) {
                    Text(
                        text = "TUMBLE MULTIPLIER: ${multiplier}x",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            // Grid 6x4
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxHeight(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1008)),
                    border = BorderStroke(2.dp, Color(0xFFD97706))
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(420.dp)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(gridState) { symbol ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(symbol.color.copy(alpha = 0.3f))
                                    .border(
                                        width = if (symbol.isGoldFramed) 2.5.dp else 1.dp,
                                        color = if (symbol.isGoldFramed) Color(0xFFFFD700) else symbol.color,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (symbol.isWild) Icons.Default.LocalFireDepartment else if (symbol.isScatter) Icons.Default.Star else Icons.Default.Extension,
                                        contentDescription = null,
                                        tint = symbol.color,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = symbol.name.take(4),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (winAmount > 0) {
                    Text(
                        text = "WIN: ${formatCurrency.format(winAmount)}",
                        color = Color(0xFF22C55E),
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = {
                                SoundEngine.playClick()
                                if (betIndex > 0) betIndex--
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF831843)),
                            modifier = Modifier.size(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White)
                        }
                        Text(
                            text = formatCurrency.format(currentBet).replace("Rp", "Rp "),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = {
                                SoundEngine.playClick()
                                if (betIndex < betLevels.size - 1) betIndex++
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF831843)),
                            modifier = Modifier.size(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        }
                    }

                    Button(
                        onClick = { spin() },
                        enabled = !isSpinning,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        shape = RoundedCornerShape(32.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .width(180.dp)
                    ) {
                        Text(
                            text = if (isSpinning) "PUTAR..." else "TEMBAK SPIN",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
