package com.sunuhwi.poe2dbkr

import androidx.annotation.StringRes

/**
 * 화면 맨 위에서 고르는 서버.
 *
 * 시세·장비 가치·거래소는 모두 리그 이름 하나로 조회하므로, 서버를 고르면
 * 그 서버에 해당하는 poe.ninja 리그를 찾아 앱 전체가 같은 리그를 쓰게 한다.
 */
enum class GameServer(val key: String, @StringRes val label: Int) {
    CURRENT("current", R.string.server_current),
    STANDARD("standard", R.string.server_standard),
    HARDCORE("hardcore", R.string.server_hardcore),
    ;

    companion object {
        fun of(key: String?): GameServer =
            entries.firstOrNull { it.key == key } ?: CURRENT
    }
}

/** 서버 하나에 붙은 리그와, 요청한 리그가 없어 다른 리그로 대신한 경우의 표시 */
data class LeaguePick(
    val server: GameServer,
    val league: MarketLeague,
    /** 요청한 리그가 poe.ninja에 없어 다른 리그 시세를 쓰는 중인지 */
    val fallback: Boolean = false,
)

/**
 * 서버 → poe.ninja 리그 매핑.
 *
 * 리그 이름은 판마다 달라지므로(예: `Conquerors of Wraeclast`,
 * `Hardcore Conquerors of Wraeclast`) 이름에 들어 있는 낱말로 가른다.
 * - 스탠다드: `standard`가 들어 있고 `hardcore`가 아닌 리그
 * - 하드코어: `hardcore`가 들어 있는 리그
 * - 현재 리그: 둘 다 아니고 SSF·루쓰리스도 아닌 활성 챌린지 리그
 *
 * SSF(솔로 셀프파운드) 리그도 이름에 standard/hardcore가 들어 있으므로 먼저 걸러 낸다.
 */
object ServerLeagues {

    private val SSF = listOf("ssf", "solo", "self", "found")
    private val RUTHLESS = "ruthless"

    /** 이름을 낱말 단위로 비교하기 위해 소문자 낱말 목록으로 바꾼다 */
    internal fun tokens(league: MarketLeague): List<String> =
        "${league.id} ${league.name}"
            .lowercase()
            .replace('-', ' ')
            .replace('_', ' ')
            .split(' ', '/', '(', ')')
            .filter { it.isNotBlank() }

    internal fun isSsf(league: MarketLeague): Boolean {
        val words = tokens(league)
        return "ssf" in words || words.containsAll(SSF)
    }

    internal fun isRuthless(league: MarketLeague): Boolean = RUTHLESS in tokens(league)

    internal fun isHardcore(league: MarketLeague): Boolean = "hardcore" in tokens(league)

    internal fun isStandard(league: MarketLeague): Boolean = "standard" in tokens(league)

    /** 세 서버 중 어디에도 속하지 않는 활성 챌린지 리그 */
    internal fun isChallenge(league: MarketLeague): Boolean =
        !isStandard(league) && !isHardcore(league) && !isSsf(league) && !isRuthless(league)

    /** 요청한 서버의 리그 이름 (poe.ninja에 아직 없을 때 안내문에 쓴다) */
    fun wantedName(server: GameServer): String = when (server) {
        GameServer.CURRENT -> CURRENT_LEAGUE
        GameServer.STANDARD -> "Standard"
        GameServer.HARDCORE -> "Hardcore"
    }

    /** 1.0 정식 출시 리그 이름 */
    const val CURRENT_LEAGUE = "Conquerors of Wraeclast"

    /**
     * 서버에 맞는 리그를 고른다.
     *
     * 요청한 서버의 리그가 하나도 없으면 스탠다드 → 목록 첫 리그 순서로 대신하고
     * [LeaguePick.fallback]을 켠다. 리그 목록이 비어 있으면 null.
     */
    fun pick(server: GameServer, leagues: List<MarketLeague>): LeaguePick? {
        if (leagues.isEmpty()) return null
        when (server) {
            GameServer.CURRENT -> {
                val challenge = leagues.firstOrNull { isChallenge(it) }
                if (challenge != null) return LeaguePick(server, challenge)
                // 아직 챌린지 리그가 열리지 않았으면 스탠다드 시세로 대신한다.
                return LeaguePick(server, standardOrFirst(leagues), true)
            }

            GameServer.STANDARD -> {
                val clean = leagues.filter {
                    isStandard(it) && !isHardcore(it) && !isSsf(it) && !isRuthless(it)
                }
                val loose = leagues.filter { isStandard(it) && !isHardcore(it) }
                val pick = exact("Standard", clean) ?: clean.firstOrNull()
                ?: loose.firstOrNull()
                return if (pick != null) LeaguePick(server, pick) else firstAsFallback(server, leagues)
            }

            GameServer.HARDCORE -> {
                val clean = leagues.filter { isHardcore(it) && !isSsf(it) && !isRuthless(it) }
                val loose = leagues.filter { isHardcore(it) }
                val pick = exact("Hardcore", clean) ?: clean.firstOrNull()
                ?: loose.firstOrNull()
                return if (pick != null) LeaguePick(server, pick) else firstAsFallback(server, leagues)
            }
        }
    }

    /** 리그 하나를 골랐을 때 그 리그가 어느 서버에 해당하는지 (시세 탭 스피너 → 상단 서버 동기화) */
    fun serverFor(leagueId: String, leagues: List<MarketLeague>): GameServer? {
        // 대신 고른(fallback) 리그가 아니라 그 서버의 제 리그일 때만 서버를 바꾼다.
        val direct = listOf(GameServer.HARDCORE, GameServer.STANDARD)
        direct.forEach { server ->
            val pick = pick(server, leagues) ?: return@forEach
            if (!pick.fallback && pick.league.id == leagueId) return server
        }
        val current = pick(GameServer.CURRENT, leagues) ?: return null
        return if (!current.fallback && current.league.id == leagueId) GameServer.CURRENT else null
    }

    private fun exact(name: String, leagues: List<MarketLeague>): MarketLeague? =
        leagues.firstOrNull { it.name.equals(name, ignoreCase = true) || it.id.equals(name, ignoreCase = true) }

    private fun standardOrFirst(leagues: List<MarketLeague>): MarketLeague =
        leagues.firstOrNull { isStandard(it) && !isHardcore(it) } ?: leagues.first()

    private fun firstAsFallback(server: GameServer, leagues: List<MarketLeague>): LeaguePick =
        LeaguePick(server, standardOrFirst(leagues), true)
}
