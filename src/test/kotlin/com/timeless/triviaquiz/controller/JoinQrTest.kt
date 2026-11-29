package com.timeless.triviaquiz.controller

import com.google.zxing.BinaryBitmap
import com.google.zxing.LuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JoinQrTest {

    private val url = "http://192.168.1.20:8080/j/AB12"

    @Test
    fun `the svg scans back to the join address`() {
        assertEquals(url, decode(qrSvg(url)))
    }

    @Test
    fun `the svg never contains the address itself`() {
        // The templates insert it unescaped, so only numbers this code writes may appear.
        val svg = qrSvg("https://x.example/j/<script>")

        assertFalse(svg.contains("script"), svg)
        assertTrue(svg.startsWith("<svg class=\"join-qr\""), svg)
    }

    @Test
    fun `each address gets its own code`() {
        val links = joinLinks(listOf(url, "https://quiz.example.com/j/AB12"))

        assertEquals(listOf(url, "https://quiz.example.com/j/AB12"), links.map { it.url })
        assertEquals("https://quiz.example.com/j/AB12", decode(links[1].qr))
    }

    /** Redraws the SVG's unit squares as pixels, scaled up, and reads them with ZXing's decoder. */
    private fun decode(svg: String): String {
        val size = Regex("""viewBox="0 0 (\d+) \d+"""").find(svg)!!.groupValues[1].toInt()
        val dark = Regex("""M(\d+) (\d+)h1""").findAll(svg)
            .map { it.groupValues[1].toInt() to it.groupValues[2].toInt() }
            .toSet()
        val scale = 4
        val pixels = ByteArray(size * scale * size * scale) { i ->
            val x = (i % (size * scale)) / scale
            val y = (i / (size * scale)) / scale
            if ((x to y) in dark) 0 else 0xFF.toByte()
        }
        val source = object : LuminanceSource(size * scale, size * scale) {
            override fun getRow(y: Int, row: ByteArray?): ByteArray =
                pixels.copyOfRange(y * width, (y + 1) * width)
            override fun getMatrix(): ByteArray = pixels
        }
        return QRCodeReader().decode(BinaryBitmap(HybridBinarizer(source))).text
    }
}
