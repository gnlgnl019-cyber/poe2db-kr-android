package com.sunuhwi.poe2dbkr

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 광고 스위치 확인.
 *
 * 정식 출시 빌드에서는 PoB 불러오기 전면 광고를 켠다.
 * 테스트 기간에 다시 끄면 이 테스트도 같이 손봐야 한다.
 */
class AdsSwitchTest {

    @Test
    fun 광고_스위치는_켜져_있다() {
        assertTrue(BuildConfig.ENABLE_ADS)
    }
}
