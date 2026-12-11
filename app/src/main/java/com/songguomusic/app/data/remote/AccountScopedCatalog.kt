package com.songguomusic.app.data.remote

/** Owner and immutable catalogue rows are captured together under the repository's state lock. */
internal data class AccountScopedCatalog<T>(val accountId: String?, val entries: List<T>) {
    fun forAccount(expected: String?): List<T> =
        entries.takeIf { !expected.isNullOrBlank() && expected == accountId }.orEmpty()
}
