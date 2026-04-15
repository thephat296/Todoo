package com.vtp.todoo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import todoo.composeapp.generated.resources.Res
import todoo.composeapp.generated.resources.nunito_bold
import todoo.composeapp.generated.resources.nunito_medium
import todoo.composeapp.generated.resources.nunito_regular
import todoo.composeapp.generated.resources.nunito_semibold

@Composable
fun nunitoFamily() = FontFamily(
    Font(Res.font.nunito_regular, FontWeight.Normal),
    Font(Res.font.nunito_medium, FontWeight.Medium),
    Font(Res.font.nunito_semibold, FontWeight.SemiBold),
    Font(Res.font.nunito_bold, FontWeight.Bold),
)

@Composable
fun TodooTypography(): Typography {
    val nunito = nunitoFamily()
    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = nunito, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = nunito, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = nunito, fontWeight = FontWeight.SemiBold),
        headlineLarge = base.headlineLarge.copy(fontFamily = nunito, fontWeight = FontWeight.SemiBold),
        headlineMedium = base.headlineMedium.copy(fontFamily = nunito, fontWeight = FontWeight.SemiBold),
        headlineSmall = base.headlineSmall.copy(fontFamily = nunito, fontWeight = FontWeight.SemiBold),
        titleLarge = base.titleLarge.copy(fontFamily = nunito, fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontFamily = nunito, fontWeight = FontWeight.Medium),
        titleSmall = base.titleSmall.copy(fontFamily = nunito, fontWeight = FontWeight.Medium),
        bodyLarge = base.bodyLarge.copy(fontFamily = nunito, fontWeight = FontWeight.Normal),
        bodyMedium = base.bodyMedium.copy(fontFamily = nunito, fontWeight = FontWeight.Normal),
        bodySmall = base.bodySmall.copy(fontFamily = nunito, fontWeight = FontWeight.Normal),
        labelLarge = base.labelLarge.copy(fontFamily = nunito, fontWeight = FontWeight.Medium),
        labelMedium = base.labelMedium.copy(fontFamily = nunito, fontWeight = FontWeight.Medium),
        labelSmall = base.labelSmall.copy(fontFamily = nunito, fontWeight = FontWeight.Medium),
    )
}
