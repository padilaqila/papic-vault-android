package com.papic.vault.core.designsystem

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream

/**
 * Generates crisp offline QRIS QR Code bitmaps, saves them to Android Gallery,
 * and exports a shareable PNG card for direct scanning in DANA / GoPay / OVO / M-Banking.
 */
object QrCodeHelper {
    const val PAPIC_QRIS_PAYLOAD =
        "00020101021126570011ID.DANA.WWW011893600915309224588002090922458800303UMI51440014ID.CO.QRIS.WWW0215ID10200562001210303UMI5204899953033605802ID5908PAPIC ID6013Kab. Kuningan61054555663047222"

    fun generateQrBitmap(content: String, sizePx: Int = 640): Bitmap? = runCatching {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val pixels = IntArray(sizePx * sizePx)
        for (y in 0 until sizePx) {
            val offset = y * sizePx
            for (x in 0 until sizePx) {
                pixels[offset + x] = if (matrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        }
    }.getOrNull()

    /**
     * Generates a clean, scannable QRIS card PNG ready to save to Gallery or share to payment apps.
     */
    fun generateQrisPosterBitmap(): Bitmap? {
        val qr = generateQrBitmap(PAPIC_QRIS_PAYLOAD, 680) ?: return null
        val w = 880
        val h = 1080
        val poster = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(poster)
        canvas.drawColor(Color.WHITE)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(24f, 24f, w - 24f, h - 24f), 36f, 36f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B111B")
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("QRIS · PAPIC ID", w / 2f, 110f, titlePaint)
        canvas.drawText("Kab. Kuningan · Donasi PAPIC Vault", w / 2f, 158f, subPaint)

        val qrLeft = (w - qr.width) / 2f
        canvas.drawBitmap(qr, qrLeft, 200f, null)

        canvas.drawText("Scan dengan DANA, GoPay, OVO, ShopeePay, atau M-Banking", w / 2f, 965f, footerPaint)
        canvas.drawText("Terima kasih atas dukungan Anda!", w / 2f, 1012f, subPaint)
        qr.recycle()
        return poster
    }

    /**
     * Saves the QRIS poster PNG directly to Android Gallery (Pictures/PAPIC Vault) without needing storage permission on Android 10+.
     */
    fun saveQrisToGallery(context: Context): Result<String> = runCatching {
        val poster = generateQrisPosterBitmap() ?: throw IllegalStateException("Gagal membuat gambar QRIS.")
        val fileName = "QRIS-PAPIC-ID.png"
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PAPIC Vault")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Gagal membuat entri Galeri.")
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    poster.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: throw IllegalStateException("Gagal menulis gambar QRIS.")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                "Gambar QRIS tersimpan di Galeri (Pictures/PAPIC Vault)."
            } else {
                val outFile = exportQrisToShareFile(context).getOrThrow()
                "Gambar QRIS siap dibagikan (${outFile.name})."
            }
        } finally {
            poster.recycle()
        }
    }

    fun exportQrisToShareFile(context: Context): Result<File> = runCatching {
        val poster = generateQrisPosterBitmap() ?: throw IllegalStateException("Gagal membuat gambar QRIS.")
        val dir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val file = File(dir, "QRIS-PAPIC-ID.png")
        try {
            FileOutputStream(file).use { out ->
                poster.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            file
        } finally {
            poster.recycle()
        }
    }
}
