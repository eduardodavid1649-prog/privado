package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ServiceReviewEntity
import com.example.model.GeoUtils
import com.example.model.LocationState
import com.example.model.Technician
import com.example.ui.components.AdBannerCarousel
import com.example.ui.components.StarServiceBadge
import com.example.ui.components.WorkshopLogoAvatar
import com.example.ui.components.dialWorkshopPhone
import com.example.ui.components.openAdBannerWebUrl
import com.example.ui.components.openWorkshopWhatsApp
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RadarCyanSecondary
import com.example.ui.theme.StarGoldTertiary
import com.example.viewmodel.SosMainUiState

@Composable
fun FavoritesScreen(
    uiState: SosMainUiState,
    onToggleFavorite: (Technician) -> Unit,
    onContactStarted: (Technician) -> Unit,
    onOpenCouponsForTech: (Technician) -> Unit,
    onOpenRating: (Technician) -> Unit,
    onSelectOnMap: (Technician) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Mis Favoritos",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Talleres guardados para acceso rápido por WhatsApp o llamada",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.favoriteTechnicians.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = StarGoldTertiary,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = "Aún no tienes talleres en Favoritos",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Toca el ícono de corazón en la ficha de cualquier proveedor del mapa para guardarlo aquí.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.favoriteTechnicians, key = { "fav_${it.id}" }) { tech ->
                    FavoriteProviderCard(
                        technician = tech,
                        driverLocation = uiState.location,
                        onToggleFavorite = { onToggleFavorite(tech) },
                        onContactStarted = { onContactStarted(tech) },
                        onOpenCoupons = { onOpenCouponsForTech(tech) },
                        onOpenRating = { onOpenRating(tech) },
                        onShowOnMap = { onSelectOnMap(tech) }
                    )
                }
            }

            if (uiState.favoritesBanners.isNotEmpty()) {
                item {
                    AdBannerCarousel(
                        banners = uiState.favoritesBanners,
                        height = 80.dp,
                        onOpenBannerUrl = { banner -> openAdBannerWebUrl(context, banner) },
                        cornerRadius = 14.dp,
                        testTag = "favorites_ad_carousel",
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            if (uiState.starTechnicians.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Recomendados Estrella ★",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(uiState.starTechnicians.take(5), key = { "rec_${it.id}" }) { tech ->
                    FavoriteProviderCard(
                        technician = tech,
                        driverLocation = uiState.location,
                        onToggleFavorite = { onToggleFavorite(tech) },
                        onContactStarted = { onContactStarted(tech) },
                        onOpenCoupons = { onOpenCouponsForTech(tech) },
                        onOpenRating = { onOpenRating(tech) },
                        onShowOnMap = { onSelectOnMap(tech) }
                    )
                }
            }

            if (uiState.reviews.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Calificaciones Recientes",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(uiState.reviews, key = { "rev_${it.id}" }) { review ->
                    FavoriteReviewCard(review = review)
                }
            }
        }
    }
}

@Composable
private fun FavoriteProviderCard(
    technician: Technician,
    driverLocation: LocationState,
    onToggleFavorite: () -> Unit,
    onContactStarted: () -> Unit,
    onOpenCoupons: () -> Unit,
    onOpenRating: () -> Unit,
    onShowOnMap: () -> Unit
) {
    val context = LocalContext.current

    Card(
        onClick = onShowOnMap,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkshopLogoAvatar(technician = technician, size = 48.dp)
                    Column {
                        Text(
                            text = technician.workshopName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${technician.category.shortName} • ${GeoUtils.formatDistance(technician.distanceKm)} (${technician.etaMinutes} min)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Desde $${technician.baseCalloutPriceMxn} MXN • ${technician.priceIncludesLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarGoldTertiary
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (technician.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (technician.isFavorite) StarGoldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StarServiceBadge(
                        rating = technician.effectiveRating,
                        reviewCount = technician.effectiveReviewCount,
                        isStarService = technician.isStarService
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onContactStarted()
                        openWorkshopWhatsApp(
                            context = context,
                            rawWhatsApp = technician.whatsappNumber.ifBlank { technician.phoneNumber },
                            workshopName = technician.workshopName,
                            serviceName = technician.category.displayName,
                            driverLat = driverLocation.latitude,
                            driverLng = driverLocation.longitude
                        )
                    },
                    enabled = technician.whatsappNumber.isNotBlank() || technician.phoneNumber.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldOnline,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp")
                }

                OutlinedButton(
                    onClick = {
                        onContactStarted()
                        dialWorkshopPhone(
                            context = context,
                            rawPhone = technician.phoneNumber.ifBlank { technician.whatsappNumber }
                        )
                    },
                    enabled = technician.phoneNumber.isNotBlank() || technician.whatsappNumber.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RadarCyanSecondary.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = RadarCyanSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Llamar")
                }
            }

            if (technician.activeCoupons.isNotEmpty() || technician.hasUsedService) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (technician.activeCoupons.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onOpenCoupons,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StarGoldTertiary.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = StarGoldTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cupones (${technician.activeCoupons.size})", color = StarGoldTertiary)
                        }
                    }
                    if (technician.hasUsedService) {
                        OutlinedButton(
                            onClick = onOpenRating,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("fav_rate_button_${technician.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StarGoldTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Calificar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteReviewCard(review: ServiceReviewEntity) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${review.technicianName} • ${review.categoryName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(review.stars.coerceIn(1, 5)) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = StarGoldTertiary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            if (review.comment.isNotBlank()) {
                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
