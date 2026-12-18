package com.hvacpro.faultcodes.youtube.utils

object FormatUtils {
    fun formatDuration(iso: String?): String {
        if (iso == null) return ""
        val match = Regex("""P(?:(\d+)D)?(?:T(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?)?""")
            .matchEntire(iso) ?: return ""
        val (d, h, m, s) = match.destructured
        val total = (d.toLongOrNull() ?: 0) * 86400 +
                (h.toLongOrNull() ?: 0) * 3600 +
                (m.toLongOrNull() ?: 0) * 60 +
                (s.toLongOrNull() ?: 0)
        return android.text.format.DateUtils.formatElapsedTime(total)
    }
    fun formatPublishedAt(iso: String?): String {
        if (iso == null) return ""

        val parser = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
        parser.timeZone = java.util.TimeZone.getTimeZone("UTC") // API trả về giờ UTC

        val time = runCatching { parser.parse(iso.take(19))?.time }.getOrNull() ?: return ""
        val seconds = ((System.currentTimeMillis() - time) / 1000).coerceAtLeast(0)

        return when {
            seconds < 60 -> "Vừa xong"
            seconds < 3_600 -> "${seconds / 60} phút trước"
            seconds < 86_400 -> "${seconds / 3_600} giờ trước"
            seconds < 604_800 -> "${seconds / 86_400} ngày trước"
            seconds < 2_592_000 -> "${seconds / 604_800} tuần trước"
            seconds < 31_536_000 -> "${seconds / 2_592_000} tháng trước"
            else -> "${seconds / 31_536_000} năm trước"
        }
    }
    fun formatViewCount(viewCount: String?): String {
        val views = viewCount?.toLongOrNull() ?: return ""

        val (divisor, unit) = when {
            views >= 1_000_000_000 -> 1_000_000_000L to " T"
            views >= 1_000_000 -> 1_000_000L to " Tr"
            views >= 1_000 -> 1_000L to " N"
            else -> return "$views lượt xem"
        }

        // lấy 1 chữ số thập phân, cắt bớt chứ không làm tròn lên
        val tenths = views / (divisor / 10)
        val whole = tenths / 10
        val decimal = tenths % 10
        val number = if (decimal == 0L) "$whole" else "$whole,$decimal"

        return "$number$unit lượt xem"
    }
    fun formatCommentCount(count: String?): String {
        val value = count?.toLongOrNull()?.coerceAtLeast(0) ?: return "0"

        val (unit, suffix) = when {
            value < 1_000 -> return value.toString()
            value < 1_000_000 -> 1_000L to "K"
            value < 1_000_000_000 -> 1_000_000L to "M"
            else -> 1_000_000_000L to "B"
        }

        val whole = value / unit
        val decimal = (value % unit) / (unit / 10)
        return if (decimal == 0L) "$whole$suffix" else "$whole.$decimal$suffix"
    }
    fun formatLikeCount(count: String?): String {
        val value = count?.toLongOrNull()?.coerceAtLeast(0) ?: return "0 lượt thích"

        val (unit, suffix) = when {
            value < 1_000 -> return "$value lượt thích"
            value < 1_000_000 -> 1_000L to "K"
            value < 1_000_000_000 -> 1_000_000L to "M"
            else -> 1_000_000_000L to "B"
        }

        val whole = value / unit
        val decimal = (value % unit) / (unit / 10)
        val number = if (decimal == 0L) "$whole$suffix" else "$whole.$decimal$suffix"
        return "$number lượt thích"
    }
}