/*
 * Created by Injoit on 3.4.2023.
 * Copyright © 2023 Quickblox. All rights reserved.
 */

package com.quickblox.android_ui_kit.domain.repository

import kotlinx.coroutines.flow.Flow
enum class ConnectionChatTypes {
    CONNECTED_CHAT,
    DISCONNECTED_CHAT,
    RECONNECTED_CHAT
}

interface ConnectionRepository {
    suspend fun connectChat()

    suspend fun disconnectChat()

    fun subscribe(): Flow<ConnectionChatTypes>
}