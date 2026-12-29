package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.AiDifficulty
import com.example.game.FogChessUiState
import com.example.game.GameConfig
import com.example.game.GameMode
import com.example.game.GameOutcome
import com.example.game.SideChoice
import com.example.game.TimeControl
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MistTeal
import com.example.ui.theme.MutedMistText
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface

@Composable
fun LobbyScreen(
    state: FogChessUiState,
    onUpdateConfig: ((GameConfig) -> GameConfig) -> Unit,
    onStartGame: () -> Unit,
    onResumeGame: () -> Unit,
    onShowHowToPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_fog_chess)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianNight),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Atmospheric full-bleed hero artwork header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10.5f),
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_fog_chess,
                    contentDescription = "Chessboard emerging from lantern-lit fog",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Soft gradient vignette melting into the obsidian canvas
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to ObsidianNight.copy(alpha = 0.55f),
                                0.45f to Color.Transparent,
                                0.78f to ObsidianNight.copy(alpha = 0.78f),
                                1.0f to ObsidianNight,
                            )
                        )
                )
                // Title anchored cleanly at the bottom edge of the hero
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        color = MistTeal.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MistTeal.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = MistTeal,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "DARK VARIANT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistTeal,
                                letterSpacing = 1.6.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "FOG CHESS",
                        style = MaterialTheme.typography.displayLarge,
                        color = IvoryText,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedMistText,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Resume banner when a game is active
                AnimatedVisibility(
                    visible = state.hasActiveGame && state.outcome is GameOutcome.Ongoing,
                    enter = fadeIn() + slideInVertically(),
                ) {
                    Surface(
                        onClick = onResumeGame,
                        color = SlateElevated,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("resume_match_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(BrassGold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.resume_match),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText,
                                )
                                Text(
                                    text = "Move ${state.snapshot.fullMoveNumber} • ${state.snapshot.sideToMove.displayName} to play",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedMistText,
                                )
                            }
                            Text(
                                text = "RESUME",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Match Setup Card
                Surface(
                    color = DeepSlate,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, SlateBorder.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Mode Selector
                        SectionLabel("OPPONENT")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SegmentPill(
                                label = stringResource(R.string.mode_ai),
                                icon = Icons.Default.Psychology,
                                selected = state.config.mode == GameMode.VS_AI,
                                onClick = { onUpdateConfig { it.copy(mode = GameMode.VS_AI) } },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_ai_button"),
                            )
                            SegmentPill(
                                label = stringResource(R.string.mode_pass_play),
                                icon = Icons.Default.Group,
                                selected = state.config.mode == GameMode.PASS_AND_PLAY,
                                onClick = { onUpdateConfig { it.copy(mode = GameMode.PASS_AND_PLAY) } },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_pass_play_button"),
                            )
                        }

                        // Difficulty (only for vs AI)
                        if (state.config.mode == GameMode.VS_AI) {
                            SectionLabel("AI INTELLIGENCE")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AiDifficulty.entries.forEach { diff ->
                                    val selected = state.config.difficulty == diff
                                    Surface(
                                        onClick = { onUpdateConfig { it.copy(difficulty = diff) } },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) BrassGold.copy(alpha = 0.16f) else SlateSurface,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) BrassGold else SlateBorder.copy(alpha = 0.5f),
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 56.dp)
                                            .testTag("diff_${diff.name.lowercase()}"),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                text = diff.label,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (selected) BrassGoldBright else IvoryText,
                                                maxLines = 1,
                                            )
                                            Text(
                                                text = when (diff) {
                                                    AiDifficulty.SCOUT -> "Novice"
                                                    AiDifficulty.TACTICIAN -> "Club"
                                                    AiDifficulty.MASTER -> "Sharp"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedMistText,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }

                            // Side Choice
                            SectionLabel("PLAY AS")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SideChoice.entries.forEach { choice ->
                                    val selected = state.config.sideChoice == choice
                                    Surface(
                                        onClick = { onUpdateConfig { it.copy(sideChoice = choice) } },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) MistTeal.copy(alpha = 0.18f) else SlateSurface,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) MistTeal else SlateBorder.copy(alpha = 0.5f),
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("side_${choice.name.lowercase()}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            val dotColor = when (choice) {
                                                SideChoice.WHITE -> IvoryText
                                                SideChoice.BLACK -> ObsidianNight
                                                SideChoice.RANDOM -> BrassGold
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
                                                    .border(1.dp, SlateBorder, CircleShape)
                                            )
                                            Spacer(Modifier.width(7.dp))
                                            Text(
                                                text = choice.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) IvoryText else MutedMistText,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Surface(
                                color = MistTeal.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MistTeal.copy(alpha = 0.28f)),
                            ) {
                                Text(
                                    text = "A privacy mist curtain shields the board between turns so both players can share one device safely.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedMistText,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        // Time Control
                        SectionLabel("TIME CONTROL")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TimeControl.entries.forEach { tc ->
                                SegmentPill(
                                    label = tc.label,
                                    icon = Icons.Default.Schedule,
                                    selected = state.config.timeControl == tc,
                                    onClick = { onUpdateConfig { it.copy(timeControl = tc) } },
                                    compact = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("clock_${tc.name.lowercase()}"),
                                )
                            }
                        }

                        HorizontalDivider(color = SlateBorder.copy(alpha = 0.45f))

                        // Rule Toggles
                        RuleSwitchRow(
                            icon = Icons.Default.AutoAwesome,
                            title = stringResource(R.string.strict_rules_label),
                            subtitle = "No check warnings — capture the King to win",
                            checked = state.config.strictDarkRules,
                            onCheckedChange = { enabled ->
                                onUpdateConfig { it.copy(strictDarkRules = enabled) }
                            },
                            testTag = "toggle_dark_rules",
                        )

                        RuleSwitchRow(
                            icon = Icons.Default.Visibility,
                            title = stringResource(R.string.memory_ghosts_label),
                            subtitle = "Show faint silhouettes where enemies vanished",
                            checked = state.config.memoryGhosts,
                            onCheckedChange = { enabled ->
                                onUpdateConfig { it.copy(memoryGhosts = enabled) }
                            },
                            testTag = "toggle_memory_ghosts",
                        )
                    }
                }

                // Primary CTA
                Button(
                    onClick = onStartGame,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = ObsidianNight,
                    ),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("start_game_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.start_game),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                    )
                }

                // Rules button
                OutlinedButton(
                    onClick = onShowHowToPlay,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("how_to_play_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = null,
                        tint = MutedMistText,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.how_to_play),
                        color = MutedMistText,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MutedMistText,
        letterSpacing = 1.4.sp,
    )
}

@Composable
private fun SegmentPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = if (selected) BrassGold.copy(alpha = 0.16f) else SlateSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) BrassGold else SlateBorder.copy(alpha = 0.55f),
        ),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (!compact) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) BrassGold else MutedMistText,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) BrassGoldBright else IvoryText,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RuleSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MistTeal else MutedMistText,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedMistText,
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianNight,
                checkedTrackColor = MistTeal,
                uncheckedThumbColor = MutedMistText,
                uncheckedTrackColor = SlateSurface,
                uncheckedBorderColor = SlateBorder,
            ),
        )
    }
}
