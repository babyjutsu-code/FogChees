package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.game.FogChessUiState
import com.example.game.GameMode
import com.example.game.GameOutcome
import com.example.game.MoveRecord
import com.example.game.Piece
import com.example.game.PieceColor
import com.example.game.PieceType
import com.example.ui.components.ChessPieceIcon
import com.example.ui.theme.AmbushCrimson
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MistTeal
import com.example.ui.theme.MutedMistText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface

@Composable
fun PrivacyCurtainOverlay(
    nextSide: PieceColor,
    lastMoveCapture: Boolean,
    onReveal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_curtain_mist)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight)
            .testTag("privacy_curtain"),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = R.drawable.img_curtain_mist,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(ObsidianNight.copy(alpha = 0.25f), ObsidianNight.copy(alpha = 0.82f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(SlateElevated.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center,
            ) {
                ChessPieceIcon(
                    piece = Piece(nextSide, PieceType.KING),
                    modifier = Modifier.size(48.dp),
                )
            }
            Text(
                text = "PASS TO ${nextSide.displayName.uppercase()}",
                style = MaterialTheme.typography.displaySmall,
                color = IvoryText,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (lastMoveCapture) {
                    "A piece fell inside the fog. Hand the device over before revealing the next circle of sight."
                } else {
                    "The mist hides your opponent's layout. Hand the device over before tapping below."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MutedMistText,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onReveal,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = ObsidianNight,
                ),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .testTag("reveal_curtain_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.reveal_board),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
fun PromotionDialog(
    color: PieceColor,
    onSelect: (PieceType) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = DeepSlate,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f)),
            modifier = Modifier.testTag("promotion_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.promote_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryText,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PieceType.promotionOptions.forEach { type ->
                        Surface(
                            onClick = { onSelect(type) },
                            color = SlateSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("promote_${type.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ChessPieceIcon(
                                    piece = Piece(color, type),
                                    modifier = Modifier.size(48.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResignConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSlate,
        titleContentColor = IvoryText,
        textContentColor = MutedMistText,
        title = {
            Text(
                text = stringResource(R.string.confirm_resign_title),
                style = MaterialTheme.typography.headlineMedium,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.confirm_resign_body),
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmbushCrimson,
                    contentColor = IvoryText,
                ),
                modifier = Modifier.testTag("confirm_resign_button"),
            ) {
                Text(stringResource(R.string.resign))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = MutedMistText)
            }
        },
    )
}

@Composable
fun OutcomeDialog(
    state: FogChessUiState,
    onReviewReveal: () -> Unit,
    onPlayAgain: () -> Unit,
    onLobby: () -> Unit,
    onDismiss: () -> Unit,
) {
    val outcome = state.outcome
    val isVictory = outcome is GameOutcome.Victory
    val playerWon = outcome is GameOutcome.Victory &&
        (state.config.mode == GameMode.PASS_AND_PLAY || outcome.winner == state.playerSide)

    val title = when (outcome) {
        is GameOutcome.Victory -> {
            if (state.config.mode == GameMode.PASS_AND_PLAY) {
                "${outcome.winner.displayName} Wins"
            } else if (playerWon) {
                "Victory"
            } else {
                "Defeat"
            }
        }
        is GameOutcome.Draw -> "Draw"
        GameOutcome.Ongoing -> return
    }

    val subtitle = when (outcome) {
        is GameOutcome.Victory -> outcome.reason
        is GameOutcome.Draw -> outcome.reason
        GameOutcome.Ongoing -> ""
    }

    val accent = when {
        outcome is GameOutcome.Draw -> MistTeal
        playerWon -> BrassGold
        else -> AmbushCrimson
    }

    val icon = when {
        outcome is GameOutcome.Draw -> Icons.Default.Handshake
        playerWon -> Icons.Default.EmojiEvents
        else -> Icons.Default.Warning
    }

    val peakSight = if (state.effectiveViewer == PieceColor.WHITE) {
        state.peakVisibleWhite
    } else {
        state.peakVisibleBlack
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = DeepSlate,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.6f)),
            modifier = Modifier.testTag("outcome_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(34.dp),
                    )
                }

                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.displaySmall,
                    color = IvoryText,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedMistText,
                    textAlign = TextAlign.Center,
                )

                // Match fog stats row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SlateSurface)
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatCell("MOVES", "${state.snapshot.fullMoveNumber}")
                    StatCell("PEAK SIGHT", "$peakSight/64")
                    StatCell("AMBUSHED", "${state.ambushCount}")
                }

                if (isVictory || outcome is GameOutcome.Draw) {
                    Button(
                        onClick = onReviewReveal,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MistTeal,
                            contentColor = ObsidianNight,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("review_replay_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Lift Fog & Review",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }

                Button(
                    onClick = onPlayAgain,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = ObsidianNight,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("play_again_button"),
                ) {
                    Text(
                        text = stringResource(R.string.play_again),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }

                OutlinedButton(
                    onClick = onLobby,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("outcome_lobby_button"),
                ) {
                    Text(
                        text = stringResource(R.string.back_to_lobby),
                        color = MutedMistText,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontFamily = JetBrainsMonoFontFamily,
            color = BrassGoldBright,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedMistText,
            fontSize = 10.sp,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToPlaySheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DeepSlate,
        contentColor = IvoryText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Rules of the Fog",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryText,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MutedMistText)
                }
            }

            RuleCard(
                icon = Icons.Default.VisibilityOff,
                tint = MistTeal,
                title = "Limited Line of Sight",
                body = "You only see squares occupied by your pieces and squares they can legally move to. Pawns see straight ahead and diagonally only when an enemy waits there.",
            )
            RuleCard(
                icon = Icons.Default.LocalPolice,
                tint = BrassGold,
                title = "Capture the King",
                body = "Under Dark Rules, there are no check warnings and you may move into danger unknowingly. The match ends immediately when either King is captured.",
            )
            RuleCard(
                icon = Icons.Default.Explore,
                tint = BrassGoldBright,
                title = "Recon & Ambushes",
                body = "Knights, bishops, and queens sweep back the mist across long rays. Hidden enemy moves appear as ??? in your Recon Log unless they capture your piece.",
            )
            RuleCard(
                icon = Icons.Default.History,
                tint = MistTeal,
                title = "Post-Game Fog Reveal",
                body = "Once the match concludes, tap Lift Fog & Review to expose the entire battlefield and scrub through every trap and bluff.",
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = ObsidianNight,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
            ) {
                Text(
                    text = stringResource(R.string.got_it),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun RuleCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    body: String,
) {
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateBorder.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MutedMistText)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoveLogBottomSheet(
    history: List<MoveRecord>,
    viewer: PieceColor,
    revealAll: Boolean,
    activeReplayPly: Int?,
    onSelectPly: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepSlate,
        contentColor = IvoryText,
    ) {
        ReconLogPanel(
            history = history,
            viewer = viewer,
            revealAll = revealAll,
            activeReplayPly = activeReplayPly,
            onSelectPly = onSelectPly,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        )
    }
}

@Composable
fun ReconLogPanel(
    history: List<MoveRecord>,
    viewer: PieceColor,
    revealAll: Boolean,
    activeReplayPly: Int?,
    onSelectPly: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val grouped = history.chunked(2)
    val listState = rememberLazyListState()
    LaunchedEffect(history.size) {
        if (grouped.isNotEmpty()) {
            listState.animateScrollToItem(grouped.lastIndex)
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = MistTeal,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.move_log_title),
                style = MaterialTheme.typography.titleLarge,
                color = IvoryText,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (revealAll) "FULL REVEAL" else "FOG MASKED",
                style = MaterialTheme.typography.labelSmall,
                color = if (revealAll) BrassGold else MistTeal,
            )
        }

        if (grouped.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No moves logged yet. Advance a piece to push back the mist.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedMistText,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(grouped, key = { it.first().moveNumber }) { pair ->
                    val whiteRec = pair.getOrNull(0)
                    val blackRec = pair.getOrNull(1)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SlateSurface)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${whiteRec?.moveNumber ?: ""}.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedMistText,
                            modifier = Modifier.width(34.dp),
                        )
                        if (whiteRec != null) {
                            MoveChip(
                                text = whiteRec.displayNotationFor(viewer, revealAll),
                                isSelected = activeReplayPly == whiteRec.plyIndex,
                                isHidden = !revealAll && whiteRec.side != viewer &&
                                    whiteRec.displayNotationFor(viewer, revealAll).startsWith("?"),
                                onClick = { if (activeReplayPly != null) onSelectPly(whiteRec.plyIndex) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        if (blackRec != null) {
                            MoveChip(
                                text = blackRec.displayNotationFor(viewer, revealAll),
                                isSelected = activeReplayPly == blackRec.plyIndex,
                                isHidden = !revealAll && blackRec.side != viewer &&
                                    blackRec.displayNotationFor(viewer, revealAll).startsWith("?"),
                                onClick = { if (activeReplayPly != null) onSelectPly(blackRec.plyIndex) },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoveChip(
    text: String,
    isSelected: Boolean,
    isHidden: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = when {
            isSelected -> BrassGold.copy(alpha = 0.24f)
            text.startsWith("Ambush") -> AmbushCrimson.copy(alpha = 0.2f)
            else -> Color.Transparent
        },
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = when {
                isSelected -> BrassGoldBright
                text.startsWith("Ambush") -> AmbushCrimson
                isHidden -> MutedMistText.copy(alpha = 0.65f)
                else -> IvoryText
            },
            maxLines = 1,
        )
    }
}
