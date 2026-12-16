/*
 * Created by Injoit on 3.2.2023.
 * Copyright © 2023 Quickblox. All rights reserved.
 */

package com.quickblox.android_ui_kit.domain.usecases

import android.util.Log
import com.quickblox.android_ui_kit.ExcludeFromCoverage
import com.quickblox.android_ui_kit.QuickBloxUiKit
import com.quickblox.android_ui_kit.domain.exception.repository.DialogsRepositoryException
import com.quickblox.android_ui_kit.domain.repository.ConnectionChatTypes
import com.quickblox.android_ui_kit.domain.usecases.base.BaseUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SyncDialogsUseCase : BaseUseCase<Unit>() {
    private val TAG = SyncDialogsUseCase::class.java.simpleName

    private val dialogRepository = QuickBloxUiKit.getDependency().getDialogsRepository()
    private var connectionRepository = QuickBloxUiKit.getDependency().getConnectionRepository()

    private var scope = CoroutineScope(Dispatchers.IO)
    private var syncJob: Job? = null

    override suspend fun execute() {
        if (isScopeNotActive(scope)) {
            scope = CoroutineScope(Dispatchers.IO)
        }

        scope.launch {
            dialogRepository.subscribeDialogEvents().collect { dialogEntity ->
                dialogEntity?.let {
                    try {
                        dialogRepository.updateDialogInLocal(dialogEntity)
                    } catch (exception: DialogsRepositoryException) {
                        Log.d(TAG, exception.message ?: "unexpected exception")
                    }
                }
            }
        }

        scope.launch {
            connectionRepository.subscribe().collect { type ->
                val isReconnectionSuccess = type == ConnectionChatTypes.RECONNECTED_CHAT
                if (isReconnectionSuccess) {
                    loadLocalDialogsAndJoin()
                    return@collect
                }

                val connectionExist = type == ConnectionChatTypes.CONNECTED_CHAT

                syncJob?.cancel()
                setSyncInProgressAndClearLocal()

                if (connectionExist) {
                    syncJob = syncDialogs()
                }
            }
        }
    }

    private suspend fun setSyncInProgressAndClearLocal() {
        dialogRepository.setLocalSynced(false)
        dialogRepository.clearAllDialogsInLocal()
    }

    private fun syncDialogs(): Job {
        return CoroutineScope(Dispatchers.IO).launch {
            dialogRepository.getAllDialogsFromRemote().onCompletion {
                if (coroutineContext.isActive) {
                    dialogRepository.setLocalSynced(true)
                }
            }.collect { result ->
                try {
                    val entity = result.getOrThrow()
                    dialogRepository.saveDialogToLocal(entity)
                } catch (repositoryException: DialogsRepositoryException) {
                    // TODO: need to add logic for reload error dialogs
                    repositoryException.toString()
                }
            }
        }
    }

    private fun loadLocalDialogsAndJoin() {
        val dialogs = dialogRepository.getAllDialogsFromLocal()
        dialogRepository.joinDialogs(dialogs)
    }

    @ExcludeFromCoverage
    override suspend fun release() {
        setSyncInProgressAndClearLocal()
        scope.cancel()
    }
}