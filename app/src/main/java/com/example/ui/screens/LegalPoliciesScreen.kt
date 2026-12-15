package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RadarCyanSecondary
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.StarGoldTertiary

@Composable
fun LegalPoliciesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("policies_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver"
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Gavel,
                    contentDescription = null,
                    tint = StarGoldTertiary
                )
                Text(
                    text = "Políticas y Aviso Legal",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Info,
                    accent = RoyalPurplePrimary,
                    title = "1. Naturaleza de Directorio Informativo",
                    body = "La aplicación \"Auto S.O.S\" funciona exclusivamente como un directorio informativo y medio digital de enlace y ubicación entre conductores y talleres, grúas o proveedores automotrices independientes."
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Shield,
                    accent = StarGoldTertiary,
                    title = "2. Deslinde de Responsabilidad",
                    body = "Auto S.O.S, sus desarrolladores y sus administradores NO prestan servicios mecánicos ni de auxilio vial de manera directa y NO se hacen responsables por la calidad del servicio, diagnósticos, reparaciones, refacciones suministradas, tiempos de llegada, disponibilidad real, tarifas o cotizaciones acordadas, daños materiales o personales ni por la atención recibida por parte de los talleres o proveedores listados."
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Handshake,
                    accent = RadarCyanSecondary,
                    title = "3. Contratación y Responsabilidad Exclusiva",
                    body = "Cualquier cotización, negociación, contratación, pago, facturación, garantía y ejecución del servicio es responsabilidad exclusiva y directa entre el usuario (conductor) y el proveedor o taller seleccionado."
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.LocationOn,
                    accent = RoyalPurplePrimary,
                    title = "4. Ubicación GPS, Contacto y Calificaciones",
                    body = "La ubicación GPS se utiliza únicamente para calcular cercanía aproximada y mostrar proveedores en el mapa. El contacto telefónico o por WhatsApp se realiza de forma directa bajo decisión del usuario, y las calificaciones con estrellas solo se habilitan tras confirmar que se utilizó el servicio."
                )
            }
        }
    }
}

@Composable
private fun PolicySectionCard(
    icon: ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    title: String,
    body: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
