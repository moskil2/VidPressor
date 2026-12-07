@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package compress.joshattic.us.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import compress.joshattic.us.R

// Google Sans Flex (2.4 MB) removed in 0.1.4: it was defined but no screen used it. File kept in C:/TEMP/VidPressor/nieuzywane/.

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_semibold, FontWeight.Bold),
)

val Typography = Typography(
    displayLarge   = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 57.sp, lineHeight = 64.sp),
    displayMedium  = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall   = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge  = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall  = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge     = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium    = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall     = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold,    fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge      = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal,  fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.3.sp),
    bodyMedium     = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal,  fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
    bodySmall      = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal,  fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp),
    labelLarge     = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium,  fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium    = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium,  fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelSmall     = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium,  fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
)

/** Text sizes of the hamburger menu, used on the settings screens. */
val MenuTypography = Typography.copy(
    titleLarge  = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 25.sp),
    titleMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, lineHeight = 20.sp),
    titleSmall  = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, lineHeight = 19.sp),
    bodyLarge   = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal,   fontSize = 14.sp,   lineHeight = 20.sp),
    bodyMedium  = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal,   fontSize = 12.5.sp, lineHeight = 18.sp),
    bodySmall   = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal,   fontSize = 11.5.sp, lineHeight = 16.sp),
    labelLarge  = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium,   fontSize = 13.sp,   lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium,   fontSize = 12.sp,   lineHeight = 16.sp),
    labelSmall  = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium,   fontSize = 11.sp,   lineHeight = 15.sp),
)
