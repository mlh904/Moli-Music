package com.songguomusic.app.diagnostics

import androidx.core.content.FileProvider

/** Only explicit local exports are shared; the provider is private and grants individual read URIs. */
class OperationLogFileProvider : FileProvider()
