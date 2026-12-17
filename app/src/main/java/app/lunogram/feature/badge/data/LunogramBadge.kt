package app.lunogram.feature.badge.data

import app.lunogram.BuildConfig

/**
 * Метка Lunogram в bio: невидимые символы в самом конце, после них баннер (6 символов)
 * и версия клиента (6 символов). Обычные клиенты Telegram их не показывают.
 */
object LunogramBadge {
    const val MARKER = "⁠⁢⁠"
    /** Старые метки «золото» и «создатель». Узнаём их как обычную метку Lunogram и при записи заменяем. */
    private const val GOLD_MARKER = "⁠⁣⁠"
    private const val CREATOR_MARKER = "⁠⁤⁠"
    const val BIO_LIMIT = 70

    private const val VERSION_LENGTH = 6

    /** Баннер «не выбран»: поле узора = 15, декодер возвращает null. */
    val NO_BANNER: String = LunogramBanner(pattern = 15).encode()

    /** Хвост с баннером или без него. Вид значка больше не выбирается. */
    fun payload(banner: LunogramBanner?): String =
        (banner ?: LunogramBanner(pattern = 15)).encode()

    /** Версия текущего клиента (major.minor.patch, каждое 0..15) невидимыми символами. */
    fun versionPayload(): String {
        val p = BuildConfig.VERSION_NAME.split(".").map { it.toIntOrNull() ?: 0 }
        val bits = (p.getOrElse(0) { 0 }.coerceIn(0, 15)) or
                (p.getOrElse(1) { 0 }.coerceIn(0, 15) shl 4) or
                (p.getOrElse(2) { 0 }.coerceIn(0, 15) shl 8)
        return buildString { for (i in 0 until VERSION_LENGTH) append(LunogramBanner.ALPHABET[(bits shr (2 * i)) and 3]) }
    }

    private fun hasVersionAt(text: String, start: Int): Boolean {
        if (start < 0 || start + VERSION_LENGTH > text.length) return false
        for (i in start until start + VERSION_LENGTH) if (LunogramBanner.ALPHABET.indexOf(text[i]) < 0) return false
        return true
    }

    /** Допустимые хвосты: пусто, только баннер, либо баннер + версия. */
    private fun tailValid(bio: String, payloadStart: Int): Boolean {
        val rest = bio.length - payloadStart
        val b = LunogramBanner.PAYLOAD_LENGTH
        return when (rest) {
            0 -> true
            b -> LunogramBanner.hasPayloadAt(bio, payloadStart)
            b + VERSION_LENGTH -> LunogramBanner.hasPayloadAt(bio, payloadStart) && hasVersionAt(bio, payloadStart + b)
            else -> false
        }
    }

    private fun markerIndex(bio: String): Int {
        val i = maxOf(bio.lastIndexOf(MARKER), bio.lastIndexOf(GOLD_MARKER), bio.lastIndexOf(CREATOR_MARKER))
        if (i < 0) return -1
        return if (tailValid(bio, i + MARKER.length)) i else -1
    }

    fun hasMarker(bio: String): Boolean = markerIndex(bio) >= 0

    /** Хвост bio: метка + баннер (+ версия), либо пустая строка. */
    fun tail(bio: String): String {
        val i = markerIndex(bio)
        return if (i < 0) "" else bio.substring(i)
    }

    /** Bio без метки, баннера и версии. */
    fun strip(bio: String): String {
        val i = markerIndex(bio)
        return if (i < 0) bio else bio.substring(0, i)
    }

    fun bannerOf(bio: String): LunogramBanner? {
        val i = markerIndex(bio)
        if (i < 0) return null
        return LunogramBanner.decode(bio, i + MARKER.length)
    }

    /** Версия клиента собеседника ("0.9.2") или null, если метка старая и версии в ней нет. */
    fun versionOf(bio: String): String? {
        val i = markerIndex(bio)
        if (i < 0) return null
        val start = i + MARKER.length + LunogramBanner.PAYLOAD_LENGTH
        if (bio.length - start != VERSION_LENGTH || !hasVersionAt(bio, start)) return null
        var bits = 0
        for (k in 0 until VERSION_LENGTH) bits = bits or (LunogramBanner.ALPHABET.indexOf(bio[start + k]) shl (2 * k))
        return "${bits and 15}.${(bits shr 4) and 15}.${(bits shr 8) and 15}"
    }
}