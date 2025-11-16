package com.osman.home_ui.model

sealed class QrCode(
    open val text: String? = null
) {

    data class Url(
        val url: String?,
        val title: String?,
        override val text: String? = null,
    ) : QrCode(text)

    data class Text(
        override val text: String
    ) : QrCode(text)

    data class Phone(
        val number: String?,
        val type: Int,
        override val text: String? = null
    ) : QrCode(text) {
        companion object {
            const val TYPE_UNKNOWN: Int = 0
            const val TYPE_WORK: Int = 1
            const val TYPE_HOME: Int = 2
            const val TYPE_FAX: Int = 3
            const val TYPE_MOBILE: Int = 4
        }
    }

    data class Email(
        val type: Int,
        val address: String?,
        val subject: String?,
        val body: String?,
        override val text: String? = null
    ) : QrCode(text) {
        companion object {
            const val TYPE_UNKNOWN: Int = 0
            const val TYPE_WORK: Int = 1
            const val TYPE_HOME: Int = 2
        }
    }

    data class Wifi(
        val ssid: String?,
        val password: String?,
        val encryptionType: Int,
        override val text: String? = null
    ) : QrCode(text) {
        companion object {
            const val TYPE_OPEN: Int = 1
            const val TYPE_WPA: Int = 2
            const val TYPE_WEP: Int = 3
        }
    }

}