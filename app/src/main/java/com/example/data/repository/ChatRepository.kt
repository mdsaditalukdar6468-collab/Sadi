package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val userDao: UserDao,
    private val groupSettingsDao: GroupSettingsDao,
    private val messageDao: MessageDao,
    private val joinRequestDao: JoinRequestDao,
    private val privateMessageDao: PrivateMessageDao
) {
    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun getUserByUid(uid: String): UserEntity? {
        return userDao.getUserByUid(uid)
    }

    suspend fun insertUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    fun getAllUsersFlow(): Flow<List<UserEntity>> {
        return userDao.getAllUsersFlow()
    }

    suspend fun updateUserStatus(uid: String, status: String) {
        userDao.updateUserStatus(uid, status)
    }

    suspend fun clearAllUsersExceptSadi(sadiUid: String) {
        userDao.clearAllUsersExceptSadi(sadiUid)
    }

    fun getGroupSettingsFlow(groupId: String): Flow<GroupSettingsEntity?> {
        return groupSettingsDao.getGroupSettingsFlow(groupId)
    }

    suspend fun getGroupSettings(groupId: String): GroupSettingsEntity? {
        return groupSettingsDao.getGroupSettings(groupId)
    }

    suspend fun saveGroupSettings(settings: GroupSettingsEntity) {
        groupSettingsDao.insertGroupSettings(settings)
    }

    suspend fun updateGroupSettings(settings: GroupSettingsEntity) {
        groupSettingsDao.updateGroupSettings(settings)
    }

    fun getAllMessagesFlow(): Flow<List<MessageEntity>> {
        return messageDao.getAllMessagesFlow()
    }

    suspend fun insertMessage(message: MessageEntity) {
        messageDao.insertMessage(message)
    }

    suspend fun clearAllMessages() {
        messageDao.clearAllMessages()
    }

    // Join Request features
    fun getAllRequestsFlow(): Flow<List<JoinRequestEntity>> {
        return joinRequestDao.getAllRequestsFlow()
    }

    suspend fun insertRequest(request: JoinRequestEntity) {
        joinRequestDao.insertRequest(request)
    }

    suspend fun deleteRequest(uid: String) {
        joinRequestDao.deleteRequest(uid)
    }

    // Private Messages features
    fun getPrivateMessagesFlow(roomId: String): Flow<List<PrivateMessageEntity>> {
        return privateMessageDao.getPrivateMessagesFlow(roomId)
    }

    suspend fun insertPrivateMessage(message: PrivateMessageEntity) {
        privateMessageDao.insertPrivateMessage(message)
    }

    suspend fun clearAllPrivateMessages() {
        privateMessageDao.clearAllPrivateMessages()
    }
}
