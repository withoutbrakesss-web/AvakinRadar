package com.avakinradar.app.data

import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkErrorMessagesTest {
    @Test fun identifiesDnsFailureEvenWhenWrapped() {
        val error = IOException("request failed", UnknownHostException("store.avakin.com"))
        assertEquals(
            "Не удалось найти адрес store.avakin.com. Проверьте DNS, VPN и подключение к интернету; снимок не обновлён.",
            NetworkErrorMessages.from(error)
        )
    }

    @Test fun identifiesSocketTimeout() {
        assertEquals(
            "Магазин не ответил вовремя. Проверьте подключение или VPN и повторите проверку.",
            NetworkErrorMessages.from(SocketTimeoutException())
        )
    }

    @Test fun leavesUnclassifiedErrorsUntouched() {
        assertNull(NetworkErrorMessages.from(IllegalStateException("other")))
    }

    @Test fun mapsWebViewHostLookupSeparately() {
        assertEquals(
            "WebView не смог найти адрес сервера магазина (DNS). Проверьте DNS, VPN и подключение к интернету.",
            NetworkErrorMessages.webView(-2, "net::ERR_NAME_NOT_RESOLVED")
        )
    }
}
