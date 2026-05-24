package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BarType
import com.example.data.ChantScore
import com.example.data.Neume
import com.example.data.NeumeType
import com.example.ui.theme.CarbonInk
import com.example.ui.theme.GoldVellum
import com.example.ui.theme.RubricRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChantEditorScreen(
    viewModel: ChantViewModel,
    chant: ChantScore,
    neumesList: List<Neume>,
    selectedNeumeId: String?,
    playingNeumeId: String?,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    // Header information states
    var titleState by remember(chant.id) { mutableStateOf(chant.title) }
    var modeState by remember(chant.id) { mutableStateOf(chant.mode) }
    var showClefConfig by remember { mutableStateOf(false) }

    val selectedNeume = neumesList.find { it.id == selectedNeumeId }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = chant.title,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = chant.mode,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = RubricRed
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateToList() },
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a la lista"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showClefConfig = !showClefConfig },
                        modifier = Modifier.testTag("clef_config_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configurar Clave",
                            tint = if (showClefConfig) RubricRed else MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = { viewModel.playCurrentChant() },
                        modifier = Modifier.testTag("play_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Parar" else "Reproducir",
                            tint = if (isPlaying) RubricRed else GoldVellum
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Clef/Staff Configuration Panel (Expandable)
            if (showClefConfig) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                        .testTag("clef_config_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ajustar Canto (Metadatos y Clave)",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = RubricRed,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Meta input
                        OutlinedTextField(
                            value = titleState,
                            onValueChange = {
                                titleString ->
                                titleState = titleString
                                viewModel.updateChantHeader(titleString, modeState)
                            },
                            label = { Text("Título del Canto") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .testTag("title_edit_input"),
                            textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Serif)
                        )

                        OutlinedTextField(
                            value = modeState,
                            onValueChange = {
                                modeString ->
                                modeState = modeString
                                viewModel.updateChantHeader(titleState, modeString)
                            },
                            label = { Text("Modo eclesiástico") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("mode_edit_input"),
                            textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Serif)
                        )

                        // Clef Select
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Tipo de Clave",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.updateClef("C", chant.clefLine) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (chant.clefType == "C") RubricRed else MaterialTheme.colorScheme.background,
                                            contentColor = if (chant.clefType == "C") Color.White else MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.height(34.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                    ) {
                                        Text("Clave Do", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.updateClef("F", chant.clefLine) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (chant.clefType == "F") RubricRed else MaterialTheme.colorScheme.background,
                                            contentColor = if (chant.clefType == "F") Color.White else MaterialTheme.colorScheme.onBackground
                                        ),
                                        modifier = Modifier.height(34.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                    ) {
                                        Text("Clave Fa", fontSize = 11.sp)
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = "Línea de Clave (1a-4a)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    (1..4).forEach { lineNum ->
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (chant.clefLine == lineNum) GoldVellum else MaterialTheme.colorScheme.background
                                                )
                                                .clickable { viewModel.updateClef(chant.clefType, lineNum) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lineNum.toString(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (chant.clefLine == lineNum) CarbonInk else MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Flow score container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Determine responsive neumes per staff line row
                val config = LocalConfiguration.current
                val screenWidthDp = config.screenWidthDp
                // Subtract 32dp for padding and 40dp for Clef cell, then fit 64dp neume cells
                val neumeCellWidth = 64
                val neumesPerRow = ((screenWidthDp - 32 - 40) / neumeCellWidth).coerceAtLeast(3)

                val chunkedRows = neumesList.chunked(neumesPerRow)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(chunkedRows) { rowNeumes ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Transparent),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Left-most cell of each row: The Clef marker column
                            ClefStaffColumn(
                                clefType = chant.clefType,
                                clefLine = chant.clefLine
                            )

                            // Followed by actual note cells
                            rowNeumes.forEach { neume ->
                                val isSelected = neume.id == selectedNeumeId
                                val isPlayingNow = neume.id == playingNeumeId
                                
                                NeumeStaffCell(
                                    neume = neume,
                                    isSelected = isSelected,
                                    isPlaying = isPlayingNow,
                                    onClick = { viewModel.selectNeume(neume.id) }
                                )
                            }
                        }
                    }
                }
            }

            // SCRIPTORIUM KEYBOARD PANEL
            KeyboardControlPanel(
                viewModel = viewModel,
                selectedNeume = selectedNeume
            )
        }
    }
}

/**
 * Left-most column component that draws the 4 staff lines and places the red Clef on the designated line.
 */
@Composable
fun ClefStaffColumn(
    clefType: String,
    clefLine: Int
) {
    Canvas(
        modifier = Modifier
            .width(40.dp)
            .height(100.dp)
    ) {
        val spacing = 11.dp.toPx()
        val centerY = size.height * 0.45f
        
        // 1. Draw continuous staff lines
        val lineYOffsets = listOf(
            centerY + 1.5f * spacing, // Line 1
            centerY + 0.5f * spacing, // Line 2
            centerY - 0.5f * spacing, // Line 3
            centerY - 1.5f * spacing  // Line 4
        )
        lineYOffsets.forEach { y ->
            drawLine(
                color = CarbonInk.copy(alpha = 0.35f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 3f
            )
        }

        // 2. Compute designated Clef Line coordinates
        val clefIndex = (clefLine - 1) * 2
        val clefY = centerY - (clefIndex.toFloat() - 3.0f) * 0.5f * spacing

        // 3. Draw Red medieval clefs
        val cw = spacing * 0.72f
        if (clefType == "C") {
            // C clef (Do): High-low vertical blocks enclosing the clefLine
            drawRect(
                color = RubricRed,
                topLeft = Offset(8.dp.toPx(), clefY - cw * 0.5f),
                size = Size(cw * 0.45f, cw)
            )
            drawRect(
                color = RubricRed,
                topLeft = Offset(8.dp.toPx() + cw * 0.45f + 1.5.dp.toPx(), clefY - cw * 0.82f),
                size = Size(cw * 0.22f, cw * 1.64f)
            )
        } else {
            // F clef (Fa): Left column bar with two rightward blocks
            drawRect(
                color = RubricRed,
                topLeft = Offset(8.dp.toPx(), clefY - cw * 0.9f),
                size = Size(cw * 0.35f, cw * 1.65f)
            )
            drawRect(
                color = RubricRed,
                topLeft = Offset(8.dp.toPx() + cw * 0.35f + 1.5.dp.toPx(), clefY - cw * 0.65f),
                size = Size(cw * 0.45f, cw * 0.32f)
            )
            drawRect(
                color = RubricRed,
                topLeft = Offset(8.dp.toPx() + cw * 0.35f + 1.5.dp.toPx(), clefY + cw * 0.18f),
                size = Size(cw * 0.45f, cw * 0.32f)
            )
        }
    }
}

/**
 * Renders an individual note-cell. Continuous staff lines are drawn on its background,
 * and the specific medieval neumes geometry is mapped & engraved in real time inside its limits,
 * accompanied by lyric texts.
 */
@Composable
fun NeumeStaffCell(
    neume: Neume,
    isSelected: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(64.dp)
            .height(115.dp)
            .clickable { onClick() }
            .testTag("neume_cell_${neume.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val spacing = 11.dp.toPx()
            val centerY = size.height * 0.45f
            val pxWidth = size.width
            val midX = pxWidth / 2f
            
            // 1. Draw continuous staff lines
            val lineYOffsets = listOf(
                centerY + 1.5f * spacing, // Line 1
                centerY + 0.5f * spacing, // Line 2
                centerY - 0.5f * spacing, // Line 3
                centerY - 1.5f * spacing  // Line 4
            )
            lineYOffsets.forEach { y ->
                drawLine(
                    color = CarbonInk.copy(alpha = 0.35f),
                    start = Offset(0f, y),
                    end = Offset(pxWidth, y),
                    strokeWidth = 3f
                )
            }

            // 2. Helper to get Y offset from staff index
            fun getY(idx: Int): Float = centerY - (idx.toFloat() - 3.0f) * 0.5f * spacing

            // 3. Highlight boundary halo if selected
            if (isSelected) {
                drawRoundRect(
                    color = GoldVellum.copy(alpha = 0.2f),
                    topLeft = Offset(2.dp.toPx(), 4.dp.toPx()),
                    size = Size(pxWidth - 4.dp.toPx(), size.height - 8.dp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(width = 4f)
                )
                // Small target dot at top
                drawCircle(
                    color = GoldVellum,
                    radius = 3.dp.toPx(),
                    center = Offset(midX, 4.dp.toPx())
                )
            }

            // Determine active drawing ink color based on status
            val inkColor = when {
                isPlaying -> RubricRed
                isSelected -> CarbonInk
                else -> CarbonInk.copy(alpha = 0.8f)
            }

            // Note square size
            val nw = spacing * 0.86f // basic punctum square dimensions

            // Draw pitch ledger lines if note climbs too high or drops too low
            neume.pitches.forEach { pitchIdx ->
                if (pitchIdx <= -2) {
                    // bottom ledger line
                    val ly = getY(-2)
                    drawLine(
                        color = inkColor.copy(alpha = 0.5f),
                        start = Offset(midX - nw * 1.1f, ly),
                        end = Offset(midX + nw * 1.1f, ly),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
                if (pitchIdx >= 8) {
                    // top ledger line
                    val ly = getY(8)
                    drawLine(
                        color = inkColor.copy(alpha = 0.5f),
                        start = Offset(midX - nw * 1.1f, ly),
                        end = Offset(midX + nw * 1.1f, ly),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
            }

            // Draw Neume Body Engravings
            when (neume.type) {
                NeumeType.BAR -> {
                    // Rests based on scale
                    when (neume.barType) {
                        BarType.MINIMA -> {
                            // Upper-line short stroke
                            drawLine(
                                color = inkColor,
                                start = Offset(midX, getY(6)),
                                end = Offset(midX, getY(5)),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                        BarType.MINOR -> {
                            // Crosses the middle lines (2 to 3)
                            drawLine(
                                color = inkColor,
                                start = Offset(midX, getY(4)),
                                end = Offset(midX, getY(2)),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                        BarType.MAJOR -> {
                            // Full cross (1 to 4)
                            drawLine(
                                color = inkColor,
                                start = Offset(midX, getY(6)),
                                end = Offset(midX, getY(0)),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                        BarType.DOUBLE -> {
                            // Double parallel full cross
                            drawLine(
                                color = inkColor,
                                start = Offset(midX - 2.5.dp.toPx(), getY(6)),
                                end = Offset(midX - 2.5.dp.toPx(), getY(0)),
                                strokeWidth = 1.5.dp.toPx()
                            )
                            drawLine(
                                color = inkColor,
                                start = Offset(midX + 2.5.dp.toPx(), getY(6)),
                                end = Offset(midX + 2.5.dp.toPx(), getY(0)),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                        else -> {}
                    }
                }

                NeumeType.FLAT -> {
                    // Draw a medieval C-flat sign (rounded b-character) at designated position
                    val pY = if (neume.pitches.isNotEmpty()) getY(neume.pitches[0]) else getY(3)
                    // b stem
                    drawLine(
                        color = inkColor,
                        start = Offset(midX - 4.dp.toPx(), pY - nw),
                        end = Offset(midX - 4.dp.toPx(), pY + nw * 0.4f),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    // b loop bowl
                    drawArc(
                        color = inkColor,
                        startAngle = -90f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = Offset(midX - 4.dp.toPx(), pY - nw * 0.15f),
                        size = Size(nw * 0.8f, nw * 0.8f),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }

                NeumeType.VIRGA -> {
                    // Punctum with a right stem
                    if (neume.pitches.isNotEmpty()) {
                        val py = getY(neume.pitches[0])
                        // Fill square
                        drawRect(
                            color = inkColor,
                            topLeft = Offset(midX - nw * 0.5f, py - nw * 0.5f),
                            size = Size(nw, nw)
                        )
                        // Descending stem at right edge
                        drawLine(
                            color = inkColor,
                            start = Offset(midX + nw * 0.5f, py),
                            end = Offset(midX + nw * 0.5f, py + nw * 1.8f),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }

                NeumeType.PODATUS -> {
                    // Two notes, bottom-to-top connected vertically
                    if (neume.pitches.size >= 2) {
                        val py1 = getY(neume.pitches[0]) // bottom note (usually index 0)
                        val py2 = getY(neume.pitches[1]) // top note
                        
                        // Bottom square
                        drawRect(
                            color = inkColor,
                            topLeft = Offset(midX - nw * 0.5f, py1 - nw * 0.5f),
                            size = Size(nw, nw)
                        )
                        // Top square
                        drawRect(
                            color = inkColor,
                            topLeft = Offset(midX - nw * 0.5f, py2 - nw * 0.5f),
                            size = Size(nw, nw)
                        )
                        // Connecting right-side stem (from bottom to top note)
                        drawLine(
                            color = inkColor,
                            start = Offset(midX + nw * 0.5f, py1),
                            end = Offset(midX + nw * 0.5f, py2),
                            strokeWidth = 1.8.dp.toPx()
                        )
                    }
                }

                NeumeType.CLIVIS -> {
                    // Two notes, high-to-low linked on the left
                    if (neume.pitches.size >= 2) {
                        val py1 = getY(neume.pitches[0]) // top note (usually index 0)
                        val py2 = getY(neume.pitches[1]) // bottom note
                        
                        // Left-shifted top square
                        drawRect(
                            color = inkColor,
                            topLeft = Offset(midX - nw * 0.9f, py1 - nw * 0.5f),
                            size = Size(nw * 0.9f, nw)
                        )
                        // Right-shifted bottom square
                        drawRect(
                            color = inkColor,
                            topLeft = Offset(midX + nw * 0.1f, py2 - nw * 0.5f),
                            size = Size(nw * 0.9f, nw)
                        )
                        // Connecting descend stem on left edge of first pitch
                        drawLine(
                            color = inkColor,
                            start = Offset(midX - nw * 0.9f, py1 - nw * 0.5f),
                            end = Offset(midX - nw * 0.9f, py2 + nw * 0.5f),
                            strokeWidth = 1.8.dp.toPx()
                        )
                    }
                }

                NeumeType.TORCULUS -> {
                    // Three notes: low, high, low
                    if (neume.pitches.size >= 3) {
                        val py1 = getY(neume.pitches[0])
                        val py2 = getY(neume.pitches[1])
                        val py3 = getY(neume.pitches[2])

                        val x1 = midX - nw * 0.8f
                        val x2 = midX
                        val x3 = midX + nw * 0.8f

                        // Note 1
                        drawRect(color = inkColor, topLeft = Offset(x1 - nw/2, py1 - nw/2), size = Size(nw, nw))
                        // Note 2
                        drawRect(color = inkColor, topLeft = Offset(x2 - nw/2, py2 - nw/2), size = Size(nw, nw))
                        // Note 3
                        drawRect(color = inkColor, topLeft = Offset(x3 - nw/2, py3 - nw/2), size = Size(nw, nw))

                        // Connect 1-to-2
                        drawLine(color = inkColor, start = Offset(x1, py1), end = Offset(x2, py2), strokeWidth = 1.2.dp.toPx())
                        // Connect 2-to-3
                        drawLine(color = inkColor, start = Offset(x2, py2), end = Offset(x3, py3), strokeWidth = 1.2.dp.toPx())
                    }
                }

                NeumeType.INCLINATUM -> {
                    // Rotated solid diamond note
                    if (neume.pitches.isNotEmpty()) {
                        val py = getY(neume.pitches[0])
                        val diamondPath = Path().apply {
                            moveTo(midX, py - nw * 0.65f)
                            lineTo(midX + nw * 0.65f, py)
                            lineTo(midX, py + nw * 0.65f)
                            lineTo(midX - nw * 0.65f, py)
                            close()
                        }
                        drawPath(path = diamondPath, color = inkColor)
                    }
                }

                NeumeType.QUILISMA -> {
                    // Jagged wavy voice tremolo note
                    if (neume.pitches.isNotEmpty()) {
                        val py = getY(neume.pitches[0])
                        
                        // Draw a custom gorgeous wavy note path!
                        val wavPath = Path().apply {
                            moveTo(midX - nw * 0.5f, py - nw * 0.4f)
                            // Wave peaks
                            quadraticTo(midX - nw * 0.25f, py - nw * 0.85f, midX, py - nw * 0.4f)
                            quadraticTo(midX + nw * 0.25f, py - nw * 0.85f, midX + nw * 0.5f, py - nw * 0.4f)
                            // Right limit
                            lineTo(midX + nw * 0.5f, py + nw * 0.4f)
                            // Wave troughs
                            quadraticTo(midX + nw * 0.25f, py + nw * 0.15f, midX, py + nw * 0.4f)
                            quadraticTo(midX - nw * 0.25f, py + nw * 0.15f, midX - nw * 0.5f, py + nw * 0.4f)
                            close()
                        }
                        drawPath(path = wavPath, color = inkColor)
                    }
                }

                else -> { // PUNCTUM (Standard square)
                    if (neume.pitches.isNotEmpty()) {
                        val py = getY(neume.pitches[0])
                        drawRect(
                            color = inkColor,
                            topLeft = Offset(midX - nw * 0.5f, py - nw * 0.5f),
                            size = Size(nw, nw)
                        )
                    }
                }
            }

            // Draw EPISÈMES (Manuscript expressive markers)
            if (neume.type != NeumeType.BAR) {
                // Horizontal Episema (a black horizontal bar above the note expressing a hold)
                if (neume.hasEpisemaHorizontal && neume.pitches.isNotEmpty()) {
                    val maxPitch = neume.pitches.maxOrNull() ?: 3
                    val ly = getY(maxPitch) - nw * 0.85f
                    drawLine(
                        color = inkColor,
                        start = Offset(midX - nw * 0.65f, ly),
                        end = Offset(midX + nw * 0.65f, ly),
                        strokeWidth = 1.6.dp.toPx()
                    )
                }

                // Vertical Episema (a tiny rhythmic vertical tick mark below the note)
                if (neume.hasEpisemaVertical && neume.pitches.isNotEmpty()) {
                    val minPitch = neume.pitches.minOrNull() ?: 3
                    val ly = getY(minPitch) + nw * 0.72f
                    drawLine(
                        color = inkColor,
                        start = Offset(midX, ly),
                        end = Offset(midX, ly + nw * 0.45f),
                        strokeWidth = 1.3.dp.toPx()
                    )
                }
            }
        }

        // 4. Syllable lyric centered closely below the staff line cell
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val textToDisplay = if (neume.type == NeumeType.BAR) "" 
                                else if (neume.lyric.isNotBlank()) neume.lyric 
                                else "—"
            
            Text(
                text = textToDisplay,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp,
                color = when {
                    isPlaying -> RubricRed
                    isSelected -> GoldVellum
                    else -> CarbonInk.copy(alpha = 0.55f)
                },
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

/**
 * Bottom control dashboard housing editing buttons, note-types, arrows for transposition, and lyric field.
 */
@Composable
fun KeyboardControlPanel(
    viewModel: ChantViewModel,
    selectedNeume: Neume?
) {
    Surface(
        tonalElevation = 1.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scriptorium_keyboard_panel")
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedNeume == null) {
                // If nothing selected, guide the user
                Text(
                    text = "Selecciona un neuma de la partitura para editarlo.",
                    fontFamily = FontFamily.Serif,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )
            } else {
                // Row 1: Word Syllable editor & Pitch Transposition layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Lyric text input
                    OutlinedTextField(
                        value = selectedNeume.lyric,
                        onValueChange = { viewModel.updateSelectedLyric(it) },
                        label = { Text("Lírica (Sílaba)", fontSize = 11.sp) },
                        placeholder = { Text("ej. Ave", fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lyric_input_field"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Serif, fontSize = 13.sp)
                    )

                    // Transpose controls (Up and Down arrows)
                    Row(
                        modifier = Modifier.background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.modifySelectedNeumePitch(-1) },
                            enabled = selectedNeume.type != NeumeType.BAR,
                            modifier = Modifier.testTag("pitch_down_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Bajar Tono",
                                tint = RubricRed
                            )
                        }
                        
                        Text(
                            text = "Tono",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        IconButton(
                            onClick = { viewModel.modifySelectedNeumePitch(1) },
                            enabled = selectedNeume.type != NeumeType.BAR,
                            modifier = Modifier.testTag("pitch_up_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Subir Tono",
                                tint = RubricRed
                            )
                        }
                    }
                }

                // Row 2: Neume Typology palette scroll
                Text(
                    text = "Tipo de Neuma Medieval",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    letterSpacing = 0.5.sp
                )

                // Render horizontal typing keys for medieval symbols
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Left-scrolling container or grid of symbols. Since there are around 8, we can place them in a beautiful scrollable row or a neat flow row!
                    // Let's make an easily scrollable row of choices:
                    val notationKeys = listOf(
                        Pair(NeumeType.PUNCTUM, "Puncto (◼)"),
                        Pair(NeumeType.VIRGA, "Virga (𝆹𝅥)"),
                        Pair(NeumeType.PODATUS, "Podatus (𝆺𝅥)"),
                        Pair(NeumeType.CLIVIS, "Clivis (𝆹𝅥𝅮)"),
                        Pair(NeumeType.TORCULUS, "Torcul (𝆺𝅥𝅮)"),
                        Pair(NeumeType.QUILISMA, "Quilisma (𝆹𝅥𝅯)"),
                        Pair(NeumeType.INCLINATUM, "Rombo (🔸)"),
                        Pair(NeumeType.FLAT, "Bemol (♭)"),
                        Pair(NeumeType.BAR, "Barra (𝄀)")
                    )

                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(notationKeys) { (type, label) ->
                            val active = selectedNeume.type == type
                            FilterChip(
                                selected = active,
                                onClick = { viewModel.changeSelectedNeumeType(type) },
                                label = { Text(label, fontSize = 11.sp, fontFamily = FontFamily.Serif) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RubricRed,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("chip_neume_type_${type.name}")
                            )
                        }
                    }
                }

                // Bar options (Shown only if selectedNeume is a BAR)
                if (selectedNeume.type == NeumeType.BAR) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tamaño de pausa:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = RubricRed
                        )
                        val barTypes = listOf(
                            Pair(BarType.MINIMA, "Mínima"),
                            Pair(BarType.MINOR, "Menor"),
                            Pair(BarType.MAJOR, "Mayor"),
                            Pair(BarType.DOUBLE, "Doble")
                        )
                        barTypes.forEach { (bType, name) ->
                            val chipSelected = selectedNeume.barType == bType
                            FilterChip(
                                selected = chipSelected,
                                onClick = { viewModel.changeSelectedBarType(bType) },
                                label = { Text(name, fontSize = 10.sp, fontFamily = FontFamily.Serif) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldVellum,
                                    selectedLabelColor = CarbonInk
                                )
                            )
                        }
                    }
                }

                // Row 3: Expressive markings (Episemas) for singer accents & structural commands (Add/Delete/Shift)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Episema sliders/toggles
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.updateSelectedNeumeFlags(horizEpisema = !selectedNeume.hasEpisemaHorizontal) },
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    if (selectedNeume.hasEpisemaHorizontal) RubricRed.copy(alpha = 0.12f)
                                    else MaterialTheme.colorScheme.background,
                                    RoundedCornerShape(6.dp)
                                )
                                .testTag("btn_episema_horiz"),
                            enabled = selectedNeume.type != NeumeType.BAR
                        ) {
                            Text("—", fontWeight = FontWeight.Black, fontSize = 14.sp, color = RubricRed, textAlign = TextAlign.Center)
                        }

                        IconButton(
                            onClick = { viewModel.updateSelectedNeumeFlags(vertEpisema = !selectedNeume.hasEpisemaVertical) },
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    if (selectedNeume.hasEpisemaVertical) RubricRed.copy(alpha = 0.12f)
                                    else MaterialTheme.colorScheme.background,
                                    RoundedCornerShape(6.dp)
                                )
                                .testTag("btn_episema_vert"),
                            enabled = selectedNeume.type != NeumeType.BAR
                        ) {
                            Text("│", fontWeight = FontWeight.Black, fontSize = 10.sp, color = RubricRed, textAlign = TextAlign.Center)
                        }
                        
                        Text(
                            text = "Matices",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }

                    // Order shifting and note appending / deleting
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Order Left
                        IconButton(
                            onClick = { viewModel.moveNeumeOrder(false) },
                            modifier = Modifier
                                .size(34.dp)
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                                .testTag("shift_left_btn")
                        ) {
                            Icon(imageVector = Icons.Default.KeyboardArrowLeft, contentDescription = "Mover a la izquierda", tint = CarbonInk, modifier = Modifier.size(18.dp))
                        }
                        // Order Right
                        IconButton(
                            onClick = { viewModel.moveNeumeOrder(true) },
                            modifier = Modifier
                                .size(34.dp)
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                                .testTag("shift_right_btn")
                        ) {
                            Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Mover a la derecha", tint = CarbonInk, modifier = Modifier.size(18.dp))
                        }

                        // Add note to staff
                        Button(
                            onClick = { viewModel.insertNeumeAfterSelected(NeumeType.PUNCTUM) },
                            colors = ButtonDefaults.buttonColors(containerColor = RubricRed),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("insert_punctum_after_btn"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Añadir", fontSize = 11.sp, color = Color.White, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                        }

                        // Delete note from staff
                        IconButton(
                            onClick = { viewModel.deleteSelectedNeume() },
                            modifier = Modifier
                                .size(34.dp)
                                .background(RubricRed.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                .testTag("delete_neume_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar neuma", tint = RubricRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
