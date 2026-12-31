package io.github.nemynew.expressiveweather.ui.components

/**
 * 警報・注意報カードの表示種別
 *
 * - [SPECIAL_WARNING]: 特別警戒（赤色: 背景 #FFB4AB、文字 #690005）
 * - [WARNING]: 警戒（橙色: 背景 #FFDBC9、文字 #341100）
 * - [ADVISORY]: 注意（黄色: 背景 #FFCA00、文字 #624E00）
 */
enum class WeatherWarningType {
    /** 特別警戒 (赤色: 背景 #FFB4AB / 文字 #690005) */
    SPECIAL_WARNING,
    /** 警戒 (橙色: 背景 #FFDBC9 / 文字 #341100) */
    WARNING,
    /** 注意 (黄色: 背景 #FFCA00 / 文字 #624E00) */
    ADVISORY,

    // 後方互換用エイリアス
    @Deprecated("Use SPECIAL_WARNING instead", ReplaceWith("SPECIAL_WARNING"))
    FOREIGN_WARNING,
    @Deprecated("Use WARNING instead", ReplaceWith("WARNING"))
    DOMESTIC_WARNING
}
