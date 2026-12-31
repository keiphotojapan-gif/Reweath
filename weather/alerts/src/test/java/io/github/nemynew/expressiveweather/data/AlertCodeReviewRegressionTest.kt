package io.github.nemynew.expressiveweather.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * フルコードレビューで修正した Critical / High 不具合の再発防止回帰テスト群
 */
class AlertCodeReviewRegressionTest {

    private var savedDefaultTimeZone: TimeZone? = null

    @Before
    fun setUp() {
        savedDefaultTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"))
    }

    @After
    fun tearDown() {
        savedDefaultTimeZone?.let { TimeZone.setDefault(it) }
    }

    // -------------------------------------------------------------------------
    // 1. JmaAlertRepository: 非雨系特別警報・浸水害 attentions・空エリア名フォールバック
    // -------------------------------------------------------------------------

    @Test
    fun jmaAlert_stormSpecialWarning_resolvesToStormWindLevel5() {
        val muni = JmaMunicipality("1310100", "131016", "千代田区", "ちよだく", "130000", "東京都", "東京都")
        val alert = JmaAlertRepository.evaluateParsedWarnings(
            municipality = muni,
            distinctActiveWarnings = listOf(
                MunicipalityWarningItem(code = "35", name = "暴風特別警報", status = "発表", isSpecial = true, isWarning = true)
            ),
            headlineText = "東京都では暴風に特別警戒してください。"
        )
        assertEquals(AlertLevel.LEVEL_5, alert.alertLevel)
        assertEquals(DisasterType.STORM_WIND, alert.targetDisasterPrimary)
        assertTrue(alert.disasterDetails.any { it.disasterType == DisasterType.STORM_WIND && it.alertLevel == AlertLevel.LEVEL_5 })
        assertTrue(alert.hasAnyDisasterInfo)
    }

    @Test
    fun jmaAlert_heavyRainWithInundationAttention_setsInundationLevel3() {
        val muni = JmaMunicipality("1310100", "131016", "千代田区", "ちよだく", "130000", "東京都", "東京都")
        val alert = JmaAlertRepository.evaluateParsedWarnings(
            municipality = muni,
            distinctActiveWarnings = listOf(
                MunicipalityWarningItem(code = "03", name = "大雨警報", status = "発表", isWarning = true)
            ),
            activeAttentions = setOf("浸水害"),
            headlineText = "低い土地の浸水に警戒してください。"
        )
        assertEquals(AlertLevel.LEVEL_3, alert.alertLevel)
        assertTrue(alert.disasterFlags.inundation)
        assertTrue(alert.disasterDetails.any { it.disasterType == DisasterType.INUNDATION && it.alertLevel == AlertLevel.LEVEL_3 })
    }

    @Test
    fun jmaAlert_noWarningsProducesLevel0AndNoDisasterInfo() {
        val muni = JmaMunicipality("1310100", "131016", "千代田区", "ちよだく", "130000", "東京都", "東京都")
        val alert = JmaAlertRepository.evaluateParsedWarnings(
            municipality = muni,
            distinctActiveWarnings = emptyList()
        )
        assertEquals(AlertLevel.LEVEL_0, alert.alertLevel)
        assertTrue(alert.activeWarnings.isEmpty())
        assertFalse(alert.hasAnyDisasterInfo)
    }

    // -------------------------------------------------------------------------
    // 2. MeteoAlarmRepository: 非加盟国除外 & 単語境界 severity 判定
    // -------------------------------------------------------------------------

    @Test
    fun meteoAlarm_nonMemberCountriesAreExcluded() {
        val moscow = City("ru", "モスクワ", "Moscow", "Russia", 55.7558, 37.6173)
        val istanbul = City("tr", "イスタンブール", "Istanbul", "Turkey", 41.0082, 28.9784)
        val minsk = City("by", "ミンスク", "Minsk", "Belarus", 53.9006, 27.5590)
        val cairo = City("eg", "カイロ", "Cairo", "Egypt", 30.0444, 31.2357)
        val paris = City("fr", "パリ", "Paris", "France", 48.8566, 2.3522)

        assertFalse(MeteoAlarmRepository.isSupported(moscow))
        assertFalse(MeteoAlarmRepository.isSupported(istanbul))
        assertFalse(MeteoAlarmRepository.isSupported(minsk))
        assertFalse(MeteoAlarmRepository.isSupported(cairo))
        assertTrue(MeteoAlarmRepository.isSupported(paris))
    }

    @Test
    fun meteoAlarm_substringRedDoesNotFalseEscalateToExtreme() {
        val entry = MeteoAlarmRepository.MeteoAlarmRawEntry(
            id = "test-1",
            title = "Prepared wind advisory for coastal area",
            event = "Moderate Wind Advisory",
            areaDesc = "Coastal",
            severity = "Moderate",
            onset = "",
            expires = "",
            sent = "",
            identifier = "id-1",
            capXmlUrl = null
        )
        val (_, severity) = MeteoAlarmRepository.determineTypeAndSeverity(entry)
        assertEquals(AlertSeverity.MODERATE, severity)
    }

}
