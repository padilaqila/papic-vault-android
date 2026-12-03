package com.papic.vault.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.papic.vault.R
import com.papic.vault.core.model.CredentialCategory

data class BrandVisual(
    val code: String,
    val bgStart: Color,
    val bgEnd: Color,
    val fgColor: Color = Color.White,
    @DrawableRes val vectorRes: Int? = null,
    @DrawableRes val photoRes: Int? = null,
    val isGoogleG: Boolean = false
)

/**
 * 100% Offline Brand, Social Media, Indonesian Bank & Crypto Icon Resolver.
 * Uses bundled Android Vector Drawables (social media) & bundled network icons (crypto).
 */
object BrandIconResolver {

    fun resolve(title: String, subtitle: String = ""): BrandVisual? {
        val raw = "$title $subtitle".lowercase().trim()
        val words = raw.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }.toSet()

        return when {
            // Google & Email providers
            "gmail" in raw || "google" in raw ->
                BrandVisual("G", Color(0xFFFFFFFF), Color(0xFFF1F5F9), Color(0xFF1F2937), isGoogleG = true)
            "yahoo" in raw || "ymail" in raw ->
                BrandVisual("Y!", Color(0xFF6001D2), Color(0xFF420094))
            "icloud" in raw ->
                BrandVisual("iC", Color(0xFF38BDF8), Color(0xFF0284C7))
            "proton" in raw ->
                BrandVisual("PM", Color(0xFF6D4AFF), Color(0xFF4C28E0))
            "linkedin" in raw ->
                BrandVisual("in", Color(0xFF0A66C2), Color(0xFF004182))
            "threads" in raw ->
                BrandVisual("@", Color(0xFF18181B), Color(0xFF09090B))

            // Social Media & Popular Apps (Real bundled Vector Drawables!)
            "instagram" in raw || "insta" in raw || "ig" in words ->
                BrandVisual("IG", Color(0xFFF58529), Color(0xFF8134AF), vectorRes = R.drawable.ic_brand_instagram)
            "whatsapp" in raw || "wa" in words ->
                BrandVisual("WA", Color(0xFF25D366), Color(0xFF128C7E), vectorRes = R.drawable.ic_brand_whatsapp)
            "facebook" in raw || "fb" in words || "meta" in words ->
                BrandVisual("f", Color(0xFF1877F2), Color(0xFF0D5DC0), vectorRes = R.drawable.ic_brand_facebook)
            "twitter" in raw || "twt" in words || "x" in words || title.trim().equals("x", true) ->
                BrandVisual("X", Color(0xFF18181B), Color(0xFF09090B), vectorRes = R.drawable.ic_brand_x)
            "tiktok" in raw || "tt" in words ->
                BrandVisual("TT", Color(0xFF111827), Color(0xFF000000), vectorRes = R.drawable.ic_brand_tiktok)
            "youtube" in raw || "yt" in words ->
                BrandVisual("YT", Color(0xFFFF0000), Color(0xFFCC0000), vectorRes = R.drawable.ic_brand_youtube)
            "github" in raw || "gh" in words ->
                BrandVisual("GH", Color(0xFF24292F), Color(0xFF0D1117), vectorRes = R.drawable.ic_brand_github)
            "telegram" in raw || "tele" in words || "tg" in words ->
                BrandVisual("TG", Color(0xFF29B6F6), Color(0xFF0288D1), vectorRes = R.drawable.ic_brand_telegram)
            "spotify" in raw ->
                BrandVisual("SP", Color(0xFF1DB954), Color(0xFF158A3E), vectorRes = R.drawable.ic_brand_spotify)
            "discord" in raw || "dc" in words ->
                BrandVisual("DC", Color(0xFF5865F2), Color(0xFF404EED), vectorRes = R.drawable.ic_brand_discord)
            "microsoft" in raw || "outlook" in raw || "hotmail" in raw || "office" in raw ->
                BrandVisual("MS", Color(0xFFFFFFFF), Color(0xFFE2E8F0), vectorRes = R.drawable.ic_brand_microsoft)
            "netflix" in raw ->
                BrandVisual("N", Color(0xFFE50914), Color(0xFFB20710))
            "shopee" in raw ->
                BrandVisual("S", Color(0xFFEE4D2D), Color(0xFFD0371A))
            "tokopedia" in raw || "tokped" in raw ->
                BrandVisual("TP", Color(0xFF03AC0E), Color(0xFF02840A))

            // Crypto Networks (Real bundled icons from assets!)
            "bitcoin" in raw || "btc" in words ->
                BrandVisual("BTC", Color(0xFFF7931A), Color(0xFFD97706), photoRes = R.drawable.ic_crypto_bitcoin)
            "ethereum" in raw || "eth" in words ->
                BrandVisual("ETH", Color(0xFF627EEA), Color(0xFF455CC7), photoRes = R.drawable.ic_crypto_ethereum)
            "solana" in raw || "sol" in words || "phantom" in raw ->
                BrandVisual("SOL", Color(0xFF9945FF), Color(0xFF14F195), photoRes = R.drawable.ic_crypto_solana)
            "binance" in raw || "bsc" in words || "bnb" in words ->
                BrandVisual("BNB", Color(0xFFF3BA2F), Color(0xFFD49A14), photoRes = R.drawable.ic_crypto_bsc)
            "polygon" in raw || "matic" in words ->
                BrandVisual("POL", Color(0xFF8247E5), Color(0xFF5E2BB8), photoRes = R.drawable.ic_crypto_polygon)
            "tron" in raw || "trx" in words ->
                BrandVisual("TRX", Color(0xFFEF0027), Color(0xFFB8001D), photoRes = R.drawable.ic_crypto_tron)
            "arbitrum" in raw || "arb" in words ->
                BrandVisual("ARB", Color(0xFF28A0F0), Color(0xFF1B4ADD), photoRes = R.drawable.ic_crypto_arb)
            "optimism" in raw || "op" in words ->
                BrandVisual("OP", Color(0xFFFF0420), Color(0xFFCC0018), photoRes = R.drawable.ic_crypto_op)
            "base" in words ->
                BrandVisual("BASE", Color(0xFF0052FF), Color(0xFF0039B3), photoRes = R.drawable.ic_crypto_base)
            "avalanche" in raw || "avax" in words ->
                BrandVisual("AVAX", Color(0xFFE84142), Color(0xFFB82B2C), photoRes = R.drawable.ic_crypto_avalanche)

            // Indonesian Popular Banks & E-Wallets
            "bca" in raw -> BrandVisual("BCA", Color(0xFF00529C), Color(0xFF003B73))
            "bri" in raw || "brimo" in raw -> BrandVisual("BRI", Color(0xFF00529C), Color(0xFF0B3D91))
            "mandiri" in raw || "livin" in raw -> BrandVisual("MDR", Color(0xFF003D79), Color(0xFF0A244D), Color(0xFFFFC107))
            "bni" in raw || "wondr" in raw -> BrandVisual("BNI", Color(0xFF006677), Color(0xFF004854), Color(0xFFFF7A00))
            "bsi" in raw || "syariah" in raw -> BrandVisual("BSI", Color(0xFF00A39D), Color(0xFF007A75))
            "jago" in raw -> BrandVisual("JAGO", Color(0xFFF59E0B), Color(0xFFD97706), Color(0xFF0B111B))
            "seabank" in raw -> BrandVisual("SEA", Color(0xFFFF5722), Color(0xFFE64A19))
            "dana" in raw -> BrandVisual("DANA", Color(0xFF118EEA), Color(0xFF0C6CB5))
            "gopay" in raw || "gojek" in raw -> BrandVisual("GP", Color(0xFF00AED6), Color(0xFF0088A8))
            "ovo" in raw -> BrandVisual("OVO", Color(0xFF4C3494), Color(0xFF35216E))
            "blu" in words -> BrandVisual("blu", Color(0xFF00A8E8), Color(0xFF007EA7))
            "cimb" in raw || "octo" in raw -> BrandVisual("CIMB", Color(0xFFBA0C2F), Color(0xFF8A0923))

            else -> null
        }
    }
}

@Composable
fun BrandAvatarTile(
    title: String,
    subtitle: String = "",
    category: CredentialCategory,
    size: Dp = 42.dp
) {
    val brand = BrandIconResolver.resolve(title, subtitle)
    if (brand != null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(PapicRadius.Sm)
                .background(Brush.linearGradient(listOf(brand.bgStart, brand.bgEnd)))
        ) {
            when {
                brand.photoRes != null -> {
                    Image(
                        painter = painterResource(id = brand.photoRes),
                        contentDescription = brand.code,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                brand.vectorRes != null -> {
                    Image(
                        painter = painterResource(id = brand.vectorRes),
                        contentDescription = brand.code,
                        modifier = Modifier.size(size * 0.56f)
                    )
                }

                brand.isGoogleG -> {
                    Canvas(modifier = Modifier.size(size * 0.56f)) {
                        val stroke = Stroke(width = this.size.width * 0.21f, cap = StrokeCap.Butt)
                        val inset = this.size.width * 0.12f
                        val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
                        val topLeft = Offset(inset, inset)
                        drawArc(Color(0xFFEA4335), -145f, 100f, false, topLeft, arcSize, style = stroke)
                        drawArc(Color(0xFFFBBC05), 135f, 80f, false, topLeft, arcSize, style = stroke)
                        drawArc(Color(0xFF34A853), 45f, 95f, false, topLeft, arcSize, style = stroke)
                        drawArc(Color(0xFF4285F4), -10f, 60f, false, topLeft, arcSize, style = stroke)
                        drawLine(
                            color = Color(0xFF4285F4),
                            start = Offset(this.size.width * 0.52f, this.size.height * 0.5f),
                            end = Offset(this.size.width * 0.90f, this.size.height * 0.5f),
                            strokeWidth = this.size.width * 0.20f
                        )
                    }
                }

                else -> {
                    Text(
                        text = brand.code,
                        color = brand.fgColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = when {
                            brand.code.length >= 4 -> 10.sp
                            brand.code.length == 3 -> 11.sp
                            else -> 14.sp
                        },
                        letterSpacing = (-0.3).sp
                    )
                }
            }
        }
    } else {
        val icon = when (category) {
            CredentialCategory.EMAIL -> Icons.Rounded.Email
            CredentialCategory.SOCIAL_MEDIA -> Icons.Rounded.AlternateEmail
            CredentialCategory.LOGIN -> Icons.Rounded.Key
            CredentialCategory.CARD -> Icons.Rounded.CreditCard
            CredentialCategory.BANK -> Icons.Rounded.AccountBalance
            CredentialCategory.IDENTITY -> Icons.Rounded.Badge
            CredentialCategory.CRYPTO -> Icons.Rounded.AccountBalanceWallet
            CredentialCategory.PERSONAL_INFO -> Icons.Rounded.Person
            CredentialCategory.CUSTOM -> Icons.Rounded.Tune
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(PapicRadius.Sm)
                .background(PapicColors.SurfaceCardStrong)
        ) {
            Icon(icon, contentDescription = null, tint = PapicColors.AccentSecondary, modifier = Modifier.size(size * 0.50f))
        }
    }
}
