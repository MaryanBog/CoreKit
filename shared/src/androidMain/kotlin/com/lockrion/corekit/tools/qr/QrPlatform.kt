package com.lockrion.corekit.tools.qr

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

actual fun encodeQr(text: String): List<List<Boolean>>? = runCatching {
    val bits = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 1, 1, mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 4))
    List(bits.height) { y -> List(bits.width) { x -> bits[x,y] } }
}.getOrNull()

@Composable
actual fun QrScanActions(russian: Boolean, onResult: (String) -> Unit, onError: (String) -> Unit) {
    val context = LocalContext.current
    val scanner = rememberLauncherForActivityResult(ScanContract()) { result -> result.contents?.let(onResult) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val result = runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 2048) sample *= 2
                val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) } ?: error("Image unavailable")
                try {
                    val pixels = IntArray(bitmap.width * bitmap.height)
                    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                    MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(RGBLuminanceSource(bitmap.width, bitmap.height, pixels))), mapOf(DecodeHintType.TRY_HARDER to true)).text
                } finally { bitmap.recycle() }
            }
            result.onSuccess(onResult).onFailure { onError(if (russian) "Код не найден или изображение недоступно" else "Code not found or image unavailable") }
        }
    }
    Button(modifier = Modifier.fillMaxWidth().height(52.dp), onClick = { scanner.launch(ScanOptions().setPrompt(if (russian) "Наведите камеру на код" else "Point camera at code").setBeepEnabled(false).setOrientationLocked(false)) }) { Text(if (russian) "Открыть камеру" else "Open camera") }
    OutlinedButton(modifier = Modifier.fillMaxWidth().height(48.dp), onClick = { gallery.launch("image/*") }) { Text(if (russian) "Импорт изображения" else "Import image") }
}

@Composable
actual fun QrExportActions(text: String, russian: Boolean, onError: (String) -> Unit) {
    val context = LocalContext.current
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) runCatching {
            val bits = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 1024, 1024, mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 4))
            val bitmap = Bitmap.createBitmap(bits.width, bits.height, Bitmap.Config.ARGB_8888)
            try {
                val pixels = IntArray(bits.width * bits.height) { i -> if (bits[i % bits.width, i / bits.width]) android.graphics.Color.BLACK else android.graphics.Color.WHITE }
                bitmap.setPixels(pixels, 0, bits.width, 0, 0, bits.width, bits.height)
                context.contentResolver.openOutputStream(uri)?.use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) } ?: error("Output unavailable")
            } finally { bitmap.recycle() }
        }.onFailure { onError(if (russian) "Не удалось сохранить QR" else "Could not save QR") }
    }
    Button(onClick = { save.launch("CoreKit-QR.png") }) { Text(if (russian) "Сохранить PNG" else "Save PNG") }
}
