package com.sunuhwi.poe2dbkr

import android.content.Context

/**
 * 화면 맨 위에서 고른 서버를 기억한다.
 *
 * 서버는 앱을 다시 열어도 그대로여야 하므로 기기 안에만 저장한다.
 */
class ServerStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(): GameServer = GameServer.of(prefs.getString(KEY, null))

    fun save(server: GameServer) {
        prefs.edit().putString(KEY, server.key).apply()
    }

    private companion object {
        const val PREFS = "server_choice"
        const val KEY = "server"
    }
}
