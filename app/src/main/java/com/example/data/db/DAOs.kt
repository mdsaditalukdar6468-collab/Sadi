package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("UPDATE users SET status = :status WHERE uid = :uid")
    suspend fun updateUserStatus(uid: String, status: String)

    @Query("DELETE FROM users WHERE uid != :sadiUid")
    suspend fun clearAllUsersExceptSadi(sadiUid: String)
}

@Dao
interface GroupSettingsDao {
    @Query("SELECT * FROM group_settings WHERE groupId = :groupId LIMIT 1")
    fun getGroupSettingsFlow(groupId: String): Flow<GroupSettingsEntity?>

    @Query("SELECT * FROM group_settings WHERE groupId = :groupId LIMIT 1")
    suspend fun getGroupSettings(groupId: String): GroupSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupSettings(settings: GroupSettingsEntity)

    @Update
    suspend fun updateGroupSettings(settings: GroupSettingsEntity)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY createdAt ASC")
    fun getAllMessagesFlow(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("DELETE FROM messages")
    suspend fun clearAllMessages()
}

@Dao
interface JoinRequestDao {
    @Query("SELECT * FROM join_requests ORDER BY timestamp DESC")
    fun getAllRequestsFlow(): Flow<List<JoinRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: JoinRequestEntity)

    @Query("DELETE FROM join_requests WHERE uid = :uid")
    suspend fun deleteRequest(uid: String)
}

@Dao
interface PrivateMessageDao {
    @Query("SELECT * FROM private_messages WHERE roomId = :roomId ORDER BY createdAt ASC")
    fun getPrivateMessagesFlow(roomId: String): Flow<List<PrivateMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrivateMessage(message: PrivateMessageEntity)

    @Query("DELETE FROM private_messages")
    suspend fun clearAllPrivateMessages()
}
