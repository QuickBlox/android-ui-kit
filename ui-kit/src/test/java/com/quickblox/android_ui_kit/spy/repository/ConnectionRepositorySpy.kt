/*
 * Created by Injoit on 3.4.2023.
 * Copyright © 2023 Quickblox. All rights reserved.
 */

package com.quickblox.android_ui_kit.spy.repository

import com.quickblox.android_ui_kit.domain.repository.ConnectionChatTypes
import com.quickblox.android_ui_kit.domain.repository.ConnectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

open class ConnectionRepositorySpy(initialType: ConnectionChatTypes = ConnectionChatTypes.DISCONNECTED_CHAT) : ConnectionRepository {
    private val flow: MutableStateFlow<ConnectionChatTypes> = MutableStateFlow(initialType)

    suspend fun setConnection(type: ConnectionChatTypes) {
        flow.emit(type)
    }

    override suspend fun connectChat() {
        flow.emit(ConnectionChatTypes.CONNECTED_CHAT)
    }

    override suspend fun disconnectChat() {
        flow.emit(ConnectionChatTypes.DISCONNECTED_CHAT)
    }

    override fun subscribe(): Flow<ConnectionChatTypes> {
        return flow
    }
}