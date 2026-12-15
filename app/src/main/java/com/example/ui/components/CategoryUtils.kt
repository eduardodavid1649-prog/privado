package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CarRepair
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.ServiceCategory
import com.example.model.Technician
import com.example.ui.theme.StarGoldTertiary
import com.example.ui.theme.WorkshopLogoNeutralBg
import java.util.Locale

fun ServiceCategory.icon(): ImageVector = when (this) {
    ServiceCategory.AUXILIO_VIAL -> Icons.Rounded.CarRepair
    ServiceCategory.GRUAS -> Icons.Rounded.LocalShipping
    ServiceCategory.VULCANIZADORA -> Icons.Rounded.TireRepair
    ServiceCategory.BATERIAS -> Icons.Rounded.BatteryChargingFull
    ServiceCategory.CERRAJERIA -> Icons.Rounded.VpnKey
    ServiceCategory.GASOLINERAS -> Icons.Rounded.EvStation
    ServiceCategory.MECANICO -> Icons.Rounded.Build
    ServiceCategory.ELECTRICO -> Icons.Rounded.ElectricBolt
    ServiceCategory.RADIADORES -> Icons.Rounded.Thermostat
    ServiceCategory.TRANSMISIONES -> Icons.Rounded.SettingsSuggest
    ServiceCategory.ESCAPES -> Icons.Rounded.DirectionsCar
    ServiceCategory.AIRE_ACONDICIONADO -> Icons.Rounded.AcUnit
    ServiceCategory.HOJALATERIA -> Icons.Rounded.FormatPaint
    ServiceCategory.REFACCIONES -> Icons.Rounded.Inventory2
    ServiceCategory.DETALLADO -> Icons.Rounded.AutoAwesome
    ServiceCategory.SEGURIDAD_GPS -> Icons.Rounded.GpsFixed
    ServiceCategory.SEGUROS -> Icons.Rounded.Shield
    ServiceCategory.TRAMITES -> Icons.Rounded.Assignment
    ServiceCategory.ESTACIONAMIENTOS -> Icons.Rounded.LocalParking
}

@Composable
fun WorkshopLogoAvatar(
    technician: Technician,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val accent = technician.category.accentColor
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(12.dp),
        color = WorkshopLogoNeutralBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        if (technician.logoUri.isNotBlank()) {
            AsyncImage(
                model = technician.logoUri,
                contentDescription = "Logotipo de ${technician.workshopName}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WorkshopLogoNeutralBg),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = technician.category.icon(),
                        contentDescription = technician.category.displayName,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = technician.initials,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1F2937)
                    )
                }
            }
        }
    }
}

@Composable
fun StarServiceBadge(
    rating: Double,
    reviewCount: Int,
    isStarService: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isStarService) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (isStarService) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Calificación por estrellas",
                tint = StarGoldTertiary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = String.format(Locale.US, "%.1f", rating),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = "($reviewCount)",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.8f)
            )
            if (isStarService) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Servicio Estrella verificado",
                    tint = StarGoldTertiary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
fun InteractiveStarBar(
    selectedStars: Int,
    onSelectStars: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        (1..5).forEach { starIndex ->
            val filled = starIndex <= selectedStars
            val tint by animateColorAsState(
                targetValue = if (filled) StarGoldTertiary else MaterialTheme.colorScheme.outline,
                animationSpec = spring(),
                label = "star_tint"
            )
            IconButton(
                onClick = { onSelectStars(starIndex) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("star_rating_button_$starIndex")
            ) {
                Icon(
                    imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = "$starIndex estrellas",
                    tint = tint,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RateServiceDialog(
    technician: Technician,
    onDismiss: () -> Unit,
    onSubmit: (stars: Int, tags: List<String>, comment: String, finalPriceMxn: Int?) -> Unit
) {
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf(technician.baseCalloutPriceMxn.toString()) }
    val selectedTags = remember { mutableStateListOf("Puntualidad", "Precio justo") }

    val availableTags = listOf(
        "Puntualidad",
        "Precio justo",
        "Diagnóstico preciso",
        "Herramienta completa",
        "Trato profesional"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = StarGoldTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Calificar Servicio",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Text(
                    text = "${technician.workshopName} • ${technician.category.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    InteractiveStarBar(
                        selectedStars = stars,
                        onSelectStars = { stars = it }
                    )
                }

                Text(
                    text = "¿Qué destacó en la atención?",
                    style = MaterialTheme.typography.labelLarge
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableTags.forEach { tag ->
                        val isSelected = selectedTags.contains(tag)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedTags.remove(tag) else selectedTags.add(tag)
                            },
                            label = {
                                Text(text = tag, style = MaterialTheme.typography.labelMedium)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 6) {
                            priceText = input
                        }
                    },
                    label = { Text("Monto pagado (MXN, opcional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Reseña sobre el servicio") },
                    placeholder = { Text("Ej. Llegó rápido y explicó el problema con claridad.") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rating_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedPrice = priceText.toIntOrNull()
                    onSubmit(
                        stars,
                        selectedTags.toList(),
                        comment.ifBlank { "Excelente atención." },
                        parsedPrice
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("submit_star_rating_button")
            ) {
                Text("Enviar $stars ★")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
