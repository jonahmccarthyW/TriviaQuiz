package com.timeless.triviaquiz.controller

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/** A join address and a QR code for it, so players can scan the host screen instead of typing. */
data class JoinLink(val url: String, val qr: String)

internal fun joinLinks(urls: List<String>): List<JoinLink> = urls.map { JoinLink(it, qrSvg(it)) }

/**
 * [text] as an inline SVG QR code. Built here rather than in the browser so there is no script to
 * vendor. The markup holds only numbers this function writes, never [text] itself, so the template
 * can insert it unescaped. The white background includes the 4-module quiet zone scanners need,
 * which matters on the host page's dark join card.
 */
internal fun qrSvg(text: String): String {
    val hints = mapOf(
        EncodeHintType.MARGIN to QUIET_ZONE,
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
    )
    // Width and height 0 give one matrix cell per module, quiet zone included.
    val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, hints)
    val size = matrix.width
    val modules = StringBuilder()
    for (y in 0 until matrix.height) {
        for (x in 0 until size) {
            if (matrix[x, y]) modules.append("M$x ${y}h1v1h-1z")
        }
    }
    return """<svg class="join-qr" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $size $size" """ +
        """shape-rendering="crispEdges" role="img" aria-label="QR code for the join address">""" +
        """<rect width="$size" height="$size" fill="#fff"/><path fill="#000" d="$modules"/></svg>"""
}

private const val QUIET_ZONE = 4
