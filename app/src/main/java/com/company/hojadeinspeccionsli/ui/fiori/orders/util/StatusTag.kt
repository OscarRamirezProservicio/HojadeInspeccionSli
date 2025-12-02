package com.company.hojadeinspeccionsli.ui.fiori.orders.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import com.sap.cloud.mobile.fiori.compose.tag.model.FioriTagData

fun statusTag(text: String): FioriTagData {
    val pair: Pair<Color, Color> = when (text) {
        "CRTD", "REL" -> Color(0xFF0A7D33) to Color(0xFFE7F6EC) // verdes
        "TECO"        -> Color(0xFF8A6100) to Color(0xFFFFF5D6) // ámbar
        "CNF", "CCO"  -> Color(0xFF8B005D) to Color(0xFFFBE6F2) // magenta
        "CLSD"        -> Color(0xFF6B7280) to Color(0xFFF0F2F5) // gris
        else          -> Color(0xFF1F2937) to Color(0xFFEFF6FF) // default
    }
    return FioriTagData(text = AnnotatedString(text), color = pair)
}