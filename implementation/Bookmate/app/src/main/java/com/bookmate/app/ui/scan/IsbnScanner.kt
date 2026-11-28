package com.bookmate.app.ui.scan

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/**
 * Opens the Google code scanner (ML Kit, provided by Google Play services) for an ISBN barcode.
 * A book barcode is an EAN-13 code. No camera permission is needed.
 * [onScanned] gets the code text. [onFailed] is called when the scanner cannot start or gives no text.
 * Closing the scanner without a code calls nothing.
 */
fun startIsbnScan(context: Context, onScanned: (String) -> Unit, onFailed: () -> Unit) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_EAN_13)
        .build()
    GmsBarcodeScanning.getClient(context, options).startScan()
        .addOnSuccessListener { barcode ->
            val value = barcode.rawValue
            if (value != null) onScanned(value) else onFailed()
        }
        .addOnFailureListener { onFailed() }
}