package com.example.pg77slot.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pg77slot.data.GameRepository
import com.example.pg77slot.utils.SoundEngine

@Composable
fun SettingsModal(onDismiss: () -> Unit) {
    val username by GameRepository.username.collectAsState()
    var inputName by remember { mutableStateOf(username) }

    val sfx by SoundEngine.sfxEnabled.collectAsState()
    val bgm by SoundEngine.bgmEnabled.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .width(420.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PENGATURAN & AUDIO",
                        color = Color(0xFFFACC15),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Nama Pengguna / Username", color = Color(0xFF94A3B8), fontSize = 12.sp)
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFACC15),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                }

                // Audio Toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFFFACC15))
                        Text(text = "Sound Effects (SFX)", color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = sfx,
                        onCheckedChange = { SoundEngine.toggleSfx(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFFACC15))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFFFACC15))
                        Text(text = "Background Music (BGM)", color = Color.White, fontSize = 14.sp)
                    }
                    Switch(
                        checked = bgm,
                        onCheckedChange = { SoundEngine.toggleBgm(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFFACC15))
                    )
                }

                Button(
                    onClick = {
                        if (inputName.isNotBlank()) {
                            GameRepository.setUsername(inputName.trim())
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFACC15)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Simpan Perubahan", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        GameRepository.setBalance(1250000L)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Reset Saldo Virtual (Rp 1.250.000)", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
