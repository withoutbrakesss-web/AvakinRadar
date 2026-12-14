package com.avakinradar.app.data

import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Converts transport failures into actionable, non-sensitive diagnostics. */
internal object NetworkErrorMessages {
    fun from(error: Throwable): String? {
        var current: Throwable? = error
        val visited = mutableSetOf<Throwable>()
        while (current != null && visited.add(current)) {
            when (current) {
                is UnknownHostException -> return "Не удалось найти адрес store.avakin.com. Проверьте DNS, VPN и подключение к интернету; снимок не обновлён."
                is SocketTimeoutException -> return "Магазин не ответил вовремя. Проверьте подключение или VPN и повторите проверку."
            }
            current = current.cause
        }
        return null
    }

    fun webView(code: Int, description: String?): String =
        if (code == -2) {
            "WebView не смог найти адрес сервера магазина (DNS). Проверьте DNS, VPN и подключение к интернету."
        } else {
            "Ошибка загрузки страницы WebView ($code): ${description ?: "неизвестная ошибка сети"}."
        }
}
