package org.delcom.scorelog.ui.screen.match

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import org.delcom.scorelog.data.model.MatchRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchFormScreen(
    matchId: String? = null,
    onSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: MatchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditMode = matchId != null

    var opponent by remember { mutableStateOf("") }
    var matchDate by remember { mutableStateOf("") }
    var ourScore by remember { mutableStateOf("") }
    var opponentScore by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // FIX: tambah flag agar form hanya diisi sekali saat edit mode
    var isFormFilled by remember { mutableStateOf(false) }

    LaunchedEffect(matchId) {
        if (isEditMode) viewModel.loadMatchDetail(matchId!!)
    }

    LaunchedEffect(uiState.selectedMatch) {
        if (isEditMode && !isFormFilled) {
            uiState.selectedMatch?.let { match ->
                opponent = match.opponent
                matchDate = match.matchDate
                ourScore = match.ourScore.toString()
                opponentScore = match.opponentScore.toString()
                notes = match.notes ?: ""
                isFormFilled = true // FIX: tandai sudah diisi agar tidak overwrite input user
            }
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.resetSuccess()
            onSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) "Edit Pertandingan" else "Tambah Pertandingan",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text("Informasi Pertandingan", fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = opponent,
                onValueChange = { opponent = it },
                label = { Text("Nama Lawan") },
                placeholder = { Text("Contoh: Team Rajawali") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = matchDate,
                onValueChange = { matchDate = it },
                label = { Text("Tanggal Pertandingan") },
                placeholder = { Text("Format: YYYY-MM-DD (contoh: 2026-03-20)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text("Skor", fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = ourScore,
                    onValueChange = { if (it.all { c -> c.isDigit() }) ourScore = it },
                    label = { Text("Skor Kita") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = opponentScore,
                    onValueChange = { if (it.all { c -> c.isDigit() }) opponentScore = it },
                    label = { Text("Skor Lawan") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            if (ourScore.isNotEmpty() && opponentScore.isNotEmpty()) {
                val our = ourScore.toIntOrNull() ?: 0
                val opp = opponentScore.toIntOrNull() ?: 0
                val (label, color) = when {
                    our > opp -> Pair("✅ MENANG", androidx.compose.ui.graphics.Color(0xFF4CAF50))
                    our < opp -> Pair("❌ KALAH", androidx.compose.ui.graphics.Color(0xFFF44336))
                    else -> Pair("🤝 SERI", androidx.compose.ui.graphics.Color(0xFF9E9E9E))
                }
                Surface(
                    color = color.copy(alpha = 0.1f),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "Hasil otomatis: $label",
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (opsional)") },
                placeholder = { Text("Contoh: Pertandingan seru di babak 4") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            uiState.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            val isFormValid = opponent.isNotBlank() && matchDate.isNotBlank() &&
                    ourScore.isNotBlank() && opponentScore.isNotBlank()

            Button(
                onClick = {
                    // FIX: guard tambahan di onClick
                    if (!uiState.isLoading && isFormValid) {
                        val request = MatchRequest(
                            opponent = opponent,
                            matchDate = matchDate,
                            ourScore = ourScore.toInt(),
                            opponentScore = opponentScore.toInt(),
                            notes = notes.ifBlank { null }
                        )
                        if (isEditMode) viewModel.updateMatch(matchId!!, request)
                        else viewModel.createMatch(request)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !uiState.isLoading && isFormValid
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEditMode) "Simpan Perubahan" else "Simpan Pertandingan", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}