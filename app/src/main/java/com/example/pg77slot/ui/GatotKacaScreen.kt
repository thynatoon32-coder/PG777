package com.example.pg77slot.ui

import androidx.compose.animation.core.*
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

data class SlotSymbol(
    val id: String,
    val name: String,
    val color: Color,
    val isMultiplierOrb: Boolean = false,
    val orbMultiplier: Int = 0,
    val isScatter: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GatotKacaScreen(onBackToLobby: () -> Unit) {
    val balance by GameRepository.balance.collectAsState()
    val formatCurrency = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    val betLevels = listOf(1000L, 2000L, 5000L, 10000L, 25000L, 50000L, 100000L)
    var betIndex by remember { mutableStateOf(1) }
    val currentBet = betLevels[betIndex]

    var isSpinning by remember { mutableStateOf(false) }
    var winAmount by remember { mutableStateOf(0L) }
    var freeSpinsLeft by remember { mutableStateOf(0) }

    val allSymbols = listOf(
        SlotSymbol("gem_red", "Ruby Gem", Color(0xFFEF4444)),
        SlotSymbol("gem_purple", "Purple Gem", Color(0xFFA855F7)),
        SlotSymbol("gem_blue", "Blue Gem", Color(0xFF3B82F6)),
        SlotSymbol("gem_green", "Green Gem", Color(0xFF22C55E)),
        SlotSymbol("gem_yellow", "Gold Gem", Color(0xFFEAB308)),
        SlotSymbol("ring", "Mystic Ring", Color(0xFFF97316)),
        SlotSymbol("lion", "Gold Lion", Color(0xFFFACC15)),
        SlotSymbol("scatter", "Gatot Scatter", Color(0xFFFFD700), isScatter = true),
        SlotSymbol("orb_50", "Orb 50x", Color(0xFF06B6D4), isMultiplierOrb = true, orbMultiplier = 50),
        SlotSymbol("orb_500", "Orb 500x", Color(0xFFEC4899), isMultiplierOrb = true, orbMultiplier = 500),
        SlotSymbol("orb_1000", "Orb 1000x", Color(0xFFFFD700), isMultiplierOrb = true, orbMultiplier = 1000)
    )

    var gridState by remember {
        mutableStateOf(List(30) { allSymbols[Random.nextInt(allSymbols.size - 3)] })
    }

    val coroutineScope = rememberCoroutineScope()

    fun spin(isFreeSpin: Boolean = false) {
        if (!isFreeSpin && balance < currentBet) return
        if (!isFreeSpin) {
            GameRepository.updateBalance(-currentBet)
        }
        isSpinning = true
        winAmount = 0L
        SoundEngine.playSpin()

        coroutineScope.launch {
            delay(400)
            val newGrid = List(30) {
                if (Random.nextFloat() < 0.12f) {
                    allSymbols[Random.nextInt(7, allSymbols.size)]
                } else {
                    allSymbols[Random.nextInt(5)]
                }
            }
            gridState = newGrid

            val matchedCount = newGrid.count { !it.isMultiplierOrb && !it.isScatter }
            if (matchedCount >= 8) {
                val baseWin = currentBet * (matchedCount / 2)
                val orb = newGrid.find { it.isMultiplierOrb }
                val mult = orb?.orbMultiplier ?: (if (freeSpinsLeft > 0) 5 else 1)
                val totalWin = baseWin * mult
                winAmount = totalWin
                GameRepository.updateBalance(totalWin)
                GameRepository.addHistory("Gates of Gatot Kaca 1000", currentBet, totalWin)
                SoundEngine.playWin()
            }

            if (newGrid.any { it.isScatter }) {
                SoundEngine.playScatter()
            }

            if (isFreeSpin && freeSpinsLeft > 0) {
                freeSpinsLeft--
            }
            isSpinning = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1E1B4B), Color(0xFF09040F))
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
                        .background(Color(0xFF312E81), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Text(
                    text = "GATES OF GATOT KACA 1000",
                    color = Color(0xFFFACC15),
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1E293B)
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

            // Slot Grid 6x5
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxHeight(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.85f)),
                    border = BorderStroke(2.dp, Color(0xFFFACC15).copy(alpha = 0.6f))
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
                                    .background(symbol.color.copy(alpha = 0.25f))
                                    .border(1.5.dp, symbol.color, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (symbol.isMultiplierOrb) Icons.Default.FlashOn else if (symbol.isScatter) Icons.Default.Star else Icons.Default.Diamond,
                                        contentDescription = null,
                                        tint = symbol.color,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    if (symbol.isMultiplierOrb) {
                                        Text(
                                            text = "${symbol.orbMultiplier}x",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    }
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF312E81)),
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF312E81)),
                            modifier = Modifier.size(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        }
                    }

                    Button(
                        onClick = { spin(false) },
                        enabled = !isSpinning,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFACC15)),
                        shape = RoundedCornerShape(32.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .width(160.dp)
                    ) {
                        Text(
                            text = if (isSpinning) "PUTAR..." else "SPIN",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }

                    Button(
                        onClick = {
                            SoundEngine.playClick()
                            val cost = currentBet * 100
                            if (balance >= cost) {
                                GameRepository.updateBalance(-cost)
                                freeSpinsLeft += 15
                                spin(true)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "BELI FREE SPIN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(text = formatCurrency.format(currentBet * 100), color = Color(0xFFFACC15), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
