package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.repository.AdminAdBannerDraft
import com.example.model.AdBanner
import com.example.model.BannerContactType
import com.example.model.BannerPlacement
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RadarCyanSecondary
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.StarGoldTertiary

@Composable
fun AdminAdBannersTabContent(
    banners: List<AdBanner>,
    onAddBanner: () -> Unit,
    onEditBanner: (AdBanner) -> Unit,
    onToggleActive: (String, Boolean) -> Unit,
    onSetFeatured: (String, Boolean) -> Unit,
    onUpdateOrder: (String, Int) -> Unit,
    onDeleteBanner: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAddBanner,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_banner_button")
            ) {
                Icon(Icons.Rounded.Campaign, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Nuevo Banner Publicitario")
            }
        }

        if (banners.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No hay banners publicitarios configurados. Sube de 1 a 3 imágenes por anunciante para mostrarlos en la parte inferior del mapa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(banners, key = { "adm_ad_${it.id}" }) { banner ->
                AdminAdBannerRowCard(
                    banner = banner,
                    onToggleActive = { active -> onToggleActive(banner.id, active) },
                    onSetFeatured = { featured -> onSetFeatured(banner.id, featured) },
                    onMoveUp = {
                        val nextOrder = (banner.displayOrder - 1).coerceAtLeast(1)
                        onUpdateOrder(banner.id, nextOrder)
                    },
                    onMoveDown = {
                        onUpdateOrder(banner.id, banner.displayOrder + 1)
                    },
                    onEdit = { onEditBanner(banner) },
                    onDelete = { onDeleteBanner(banner.id) }
                )
            }
        }
    }
}

@Composable
private fun AdminAdBannerRowCard(
    banner: AdBanner,
    onToggleActive: (Boolean) -> Unit,
    onSetFeatured: (Boolean) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (banner.isFeatured) StarGoldTertiary.copy(alpha = 0.75f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = banner.clientName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Orden #${banner.displayOrder} • ${banner.imageUris.size}/3 imágenes • ${banner.placements.joinToString(", ") { it.label }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RadarCyanSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (banner.isFeatured) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = StarGoldTertiary
                    ) {
                        Text(
                            text = "Principal",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2B1E00),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (banner.imageUris.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    banner.imageUris.take(3).forEachIndexed { idx, uri ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Imagen ${idx + 1} de ${banner.clientName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            val contactSummary = buildList {
                if (banner.contactWhatsApp.isNotBlank()) add("WA: ${banner.contactWhatsApp}")
                if (banner.contactPhone.isNotBlank()) add("Tel: ${banner.contactPhone}")
                if (banner.contactEmail.isNotBlank()) add(banner.contactEmail)
                if (banner.targetUrl.isNotBlank()) add(banner.targetUrl)
            }.joinToString(" • ")

            if (contactSummary.isNotBlank()) {
                Text(
                    text = contactSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (banner.isActive) "Activo" else "Inactivo",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (banner.isActive) EmeraldOnline else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = banner.isActive,
                        onCheckedChange = onToggleActive
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onMoveUp,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Subir orden"
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = "Bajar orden"
                        )
                    }
                    IconButton(
                        onClick = { onSetFeatured(!banner.isFeatured) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Seleccionar como principal",
                            tint = if (banner.isFeatured) StarGoldTertiary else MaterialTheme.colorScheme.outline
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar banner")
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Eliminar banner",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAdBannerEditorDialog(
    initialBanner: AdBanner?,
    defaultOrder: Int,
    onDismiss: () -> Unit,
    onSave: (AdminAdBannerDraft) -> Unit
) {
    val context = LocalContext.current

    var clientName by remember { mutableStateOf(initialBanner?.clientName.orEmpty()) }
    var contactWhatsApp by remember { mutableStateOf(initialBanner?.contactWhatsApp.orEmpty()) }
    var contactPhone by remember { mutableStateOf(initialBanner?.contactPhone.orEmpty()) }
    var contactEmail by remember { mutableStateOf(initialBanner?.contactEmail.orEmpty()) }
    var targetUrl by remember { mutableStateOf(initialBanner?.targetUrl.orEmpty()) }
    var displayOrderText by remember {
        mutableStateOf((initialBanner?.displayOrder ?: defaultOrder).toString())
    }
    var isActive by remember { mutableStateOf(initialBanner?.isActive ?: true) }
    var isFeatured by remember { mutableStateOf(initialBanner?.isFeatured ?: false) }

    val selectedPlacements = remember {
        mutableStateListOf<BannerPlacement>().apply {
            val existing = initialBanner?.placements.orEmpty()
            if (existing.isNotEmpty()) {
                addAll(existing)
            } else {
                add(BannerPlacement.MAP_BOTTOM)
            }
        }
    }

    val imageUris = remember {
        mutableStateListOf<String>().apply {
            initialBanner?.imageUris?.take(3)?.let { addAll(it) }
        }
    }
    var replacingIndex by remember { mutableIntStateOf(-1) }
    var showUrlInput by remember { mutableStateOf(false) }
    var manualImageUrl by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun persistUriSafely(uri: android.net.Uri): String {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Photo Picker may provide temporary read permission without persistable flags
        }
        return uri.toString()
    }

    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3)
    ) { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                val uriStr = persistUriSafely(uri)
                if (imageUris.size < 3 && !imageUris.contains(uriStr)) {
                    imageUris.add(uriStr)
                }
            }
            errorMsg = null
        }
    }

    val singleImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val uriStr = persistUriSafely(uri)
            if (replacingIndex in imageUris.indices) {
                imageUris[replacingIndex] = uriStr
            } else if (imageUris.size < 3 && !imageUris.contains(uriStr)) {
                imageUris.add(uriStr)
            }
            replacingIndex = -1
            errorMsg = null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialBanner == null) "Nuevo Banner Publicitario" else "Editar Banner Publicitario",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("Nombre del cliente / anunciante *") },
                    placeholder = { Text("Ej. Lubricantes Racing MX") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_banner_client_input")
                )

                Text(
                    text = "Datos de contacto o acción del anuncio",
                    style = MaterialTheme.typography.labelLarge
                )

                OutlinedTextField(
                    value = contactWhatsApp,
                    onValueChange = { contactWhatsApp = it },
                    label = { Text("WhatsApp del cliente") },
                    placeholder = { Text("Ej. 52 55 1234 5678") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("Teléfono") },
                    placeholder = { Text("Ej. 55 1234 5678") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = contactEmail,
                    onValueChange = { contactEmail = it },
                    label = { Text("Correo electrónico") },
                    placeholder = { Text("contacto@cliente.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = targetUrl,
                    onValueChange = { targetUrl = it },
                    label = { Text("URL de su página web *") },
                    placeholder = { Text("https://mi-negocio.com") },
                    supportingText = { Text("Al tocar el banner se abrirá este enlace en el navegador.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_banner_url_input")
                )

                Text(
                    text = "Ubicación del anuncio *",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BannerPlacement.entries.forEach { placement ->
                        val isSelected = selectedPlacements.contains(placement)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) {
                                    if (selectedPlacements.size > 1) {
                                        selectedPlacements.remove(placement)
                                    }
                                } else {
                                    selectedPlacements.add(placement)
                                }
                            },
                            label = { Text(placement.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalPurplePrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("admin_banner_placement_${placement.name.lowercase()}")
                        )
                    }
                }

                // 1 to 3 Images Section
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (imageUris.size in 1..3) EmeraldOnline.copy(alpha = 0.5f)
                        else StarGoldTertiary.copy(alpha = 0.6f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Imágenes del anuncio (${imageUris.size}/3) *",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = StarGoldTertiary
                            )
                            Text(
                                text = "Mín. 1 • Máx. 3",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (imageUris.size >= 3) {
                                        errorMsg = "Máximo 3 imágenes por banner. Quita o reemplaza una existente."
                                    } else {
                                        multiImagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_banner_pick_images_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Subir (1-3)", style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = { showUrlInput = !showUrlInput },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("admin_banner_toggle_url_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("URL", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (showUrlInput) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = manualImageUrl,
                                    onValueChange = { manualImageUrl = it },
                                    label = { Text("URL de imagen") },
                                    placeholder = { Text("https://...") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val clean = manualImageUrl.trim()
                                        when {
                                            imageUris.size >= 3 -> errorMsg = "Máximo 3 imágenes permitidas."
                                            !clean.startsWith("https://", true) && !clean.startsWith("http://", true) -> {
                                                errorMsg = "Ingresa una URL válida de imagen (https://...)."
                                            }
                                            else -> {
                                                if (!imageUris.contains(clean)) imageUris.add(clean)
                                                manualImageUrl = ""
                                                errorMsg = null
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Agregar URL")
                                }
                            }
                        }

                        if (imageUris.isEmpty()) {
                            Surface(
                                onClick = {
                                    replacingIndex = -1
                                    singleImagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = StarGoldTertiary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Toca para cargar al menos 1 imagen",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                imageUris.forEachIndexed { index, uri ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            AsyncImage(
                                                model = uri,
                                                contentDescription = "Vista previa imagen ${index + 1}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(56.dp, 42.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Imagen ${index + 1}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                TextButton(
                                                    onClick = {
                                                        replacingIndex = index
                                                        singleImagePicker.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    },
                                                    contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Text("Reemplazar", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                            IconButton(
                                                onClick = { imageUris.removeAt(index) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Quitar imagen",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = displayOrderText,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) displayOrderText = it },
                    label = { Text("Orden de aparición (1 = primero)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Banner activo en mapa", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mostrar primero (Principal)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        clientName.trim().length < 2 -> {
                            errorMsg = "El nombre del cliente / anunciante es obligatorio."
                        }
                        targetUrl.trim().isBlank() -> {
                            errorMsg = "Ingresa la URL del sitio web del anunciante."
                        }
                        selectedPlacements.isEmpty() -> {
                            errorMsg = "Selecciona al menos una ubicación para el banner."
                        }
                        imageUris.isEmpty() || imageUris.size > 3 -> {
                            errorMsg = "Debes cargar mínimo 1 y máximo 3 imágenes para el anuncio."
                        }
                        else -> {
                            onSave(
                                AdminAdBannerDraft(
                                    id = initialBanner?.id,
                                    clientName = clientName.trim(),
                                    contactPhone = contactPhone.trim(),
                                    contactWhatsApp = contactWhatsApp.trim(),
                                    contactEmail = contactEmail.trim(),
                                    targetUrl = targetUrl.trim(),
                                    primaryContactType = BannerContactType.WEB,
                                    placements = selectedPlacements.toList(),
                                    imageUris = imageUris.toList(),
                                    displayOrder = (displayOrderText.toIntOrNull() ?: 1).coerceIn(1, 999),
                                    isActive = isActive,
                                    isFeatured = isFeatured
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.testTag("admin_save_banner_button")
            ) {
                Text(if (initialBanner == null) "Publicar Banner" else "Guardar Banner")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
