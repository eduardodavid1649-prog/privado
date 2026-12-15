package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.model.AdBanner
import java.util.Locale

fun dialWorkshopPhone(context: Context, rawPhone: String) {
    val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
    if (cleaned.isEmpty()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No hay una app de teléfono disponible.", Toast.LENGTH_SHORT).show()
    }
}

fun buildWorkshopWhatsAppMessage(
    workshopName: String,
    serviceName: String? = null,
    driverLat: Double? = null,
    driverLng: Double? = null
): String {
    val serviceSegment = serviceName?.takeIf { it.isNotBlank() }?.let {
        " para solicitar el servicio de $it"
    }.orEmpty()
    val locationSegment = if (driverLat != null && driverLng != null) {
        val latStr = String.format(Locale.US, "%.6f", driverLat)
        val lngStr = String.format(Locale.US, "%.6f", driverLng)
        " Mi ubicación actual: https://maps.google.com/?q=$latStr,$lngStr"
    } else {
        ""
    }
    return "Hola $workshopName, te contacto desde Auto S.O.S$serviceSegment.$locationSegment"
}

fun openWorkshopWhatsApp(
    context: Context,
    rawWhatsApp: String,
    workshopName: String,
    serviceName: String? = null,
    driverLat: Double? = null,
    driverLng: Double? = null
) {
    val digits = rawWhatsApp.filter(Char::isDigit)
    if (digits.isEmpty()) return
    val message = buildWorkshopWhatsAppMessage(
        workshopName = workshopName,
        serviceName = serviceName,
        driverLat = driverLat,
        driverLng = driverLng
    )
    val greeting = Uri.encode(message)
    val intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://wa.me/$digits?text=$greeting")
    )
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No se encontró WhatsApp ni un navegador disponible.", Toast.LENGTH_SHORT).show()
    }
}

fun openAdBannerWebUrl(context: Context, banner: AdBanner) {
    val raw = banner.targetUrl.trim()
    val normalized = when {
        raw.isEmpty() -> ""
        raw.lowercase().startsWith("https://") || raw.lowercase().startsWith("http://") -> raw
        !raw.contains("://") -> "https://$raw"
        else -> ""
    }
    if (normalized.isEmpty()) {
        Toast.makeText(
            context,
            "${banner.clientName} • Este anuncio no tiene un enlace web válido.",
            Toast.LENGTH_SHORT
        ).show()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No hay un navegador disponible.", Toast.LENGTH_SHORT).show()
    }
}
