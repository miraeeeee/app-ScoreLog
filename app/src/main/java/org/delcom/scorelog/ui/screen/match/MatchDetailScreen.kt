package org.delcom.scorelog.ui.screen.match

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import org.delcom.scorelog.data.model.PlayerStat
import org.delcom.scorelog.data.model.PlayerStatRequest
import org.delcom.scorelog.ui.theme.DrawGray
import org.delcom.scorelog.ui.theme.LoseRed
import org.delcom.scorelog.ui.theme.WinGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    matchId: String,
    onEdit: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: MatchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAddStatDialog by remember { mutableStateOf(false) }
    var editingStat by remember { mutableStateOf<PlayerStat?>(null) }

    LaunchedEffect(matchId) { viewModel.loadMatchDetail(matchId) }

    // Delete match dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Pertandingan") },
            text = { Text("Yakin ingin menghapus pertandingan ini? Data tidak dapat dipulihkan.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteMatch(matchId) { onBack() }
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }

    // Add/Edit stat dialog
    if (showAddStatDialog || editingStat != null) {
        StatDialog(
            existing = editingStat,
            onDismiss = {
                showAddStatDialog = false
                editingStat = null
            },
            onSave = { req ->
                val stat = editingStat
                if (stat != null) {
                    viewModel.updateStat(stat.id, matchId, req)
                } else {
                    viewModel.createStat(matchId, req)
                }
                showAddStatDialog = false
                editingStat = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Pertandingan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { onEdit(matchId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = LoseRed)
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val match = uiState.selectedMatch ?: return@Scaffold

        val resultColor = when (match.result) {
            "W" -> WinGreen
            "L" -> LoseRed
            else -> DrawGray
        }
        val resultLabel = when (match.result) {
            "W" -> "MENANG"
            "L" -> "KALAH"
            else -> "SERI"
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Score Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = resultColor)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(resultLabel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "vs ${match.opponent}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "${match.ourScore}  —  ${match.opponentScore}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 42.sp
                        )
                        Text(
                            "Kita  vs  Lawan",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(match.matchDate, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }
            }

            // Notes
            if (!match.notes.isNullOrBlank()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📝 Catatan", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(match.notes, fontSize = 14.sp, color = Color.DarkGray)
                        }
                    }
                }
            }

            // Player Stats header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Statistik Pemain", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    TextButton(onClick = { showAddStatDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah")
                    }
                }
            }

            if (uiState.playerStats.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                        Text("Belum ada statistik pemain", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                items(uiState.playerStats) { stat ->
                    StatCard(
                        stat = stat,
                        onEdit = { editingStat = stat },
                        onDelete = { viewModel.deleteStat(stat.id, matchId) }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(stat: PlayerStat, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stat.playerName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBadge("🏀", "${stat.points} Pts")
                    StatBadge("🤝", "${stat.assists} Ast")
                    StatBadge("🚫", "${stat.fouls} Fls")
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = LoseRed, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun StatBadge(emoji: String, label: String) {
    Surface(color = Color(0xFFF0F4FF), shape = RoundedCornerShape(6.dp)) {
        Text(
            "$emoji $label",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun StatDialog(
    existing: PlayerStat?,
    onDismiss: () -> Unit,
    onSave: (PlayerStatRequest) -> Unit
) {
    var playerName by remember { mutableStateOf(existing?.playerName ?: "") }
    var points by remember { mutableStateOf(existing?.points?.toString() ?: "0") }
    var assists by remember { mutableStateOf(existing?.assists?.toString() ?: "0") }
    var fouls by remember { mutableStateOf(existing?.fouls?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing != null) "Edit Statistik" else "Tambah Statistik") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text("Nama Pemain") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = points,
                        onValueChange = { if (it.all { c -> c.isDigit() }) points = it },
                        label = { Text("Points") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = assists,
                        onValueChange = { if (it.all { c -> c.isDigit() }) assists = it },
                        label = { Text("Assists") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = fouls,
                        onValueChange = { if (it.all { c -> c.isDigit() }) fouls = it },
                        label = { Text("Fouls") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(PlayerStatRequest(
                        playerName = playerName,
                        points = points.toIntOrNull() ?: 0,
                        assists = assists.toIntOrNull() ?: 0,
                        fouls = fouls.toIntOrNull() ?: 0
                    ))
                },
                enabled = playerName.isNotBlank()
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
