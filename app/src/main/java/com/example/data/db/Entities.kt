package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val displayName: String,
    val role: String, // "member" or "admin"
    val isSuperAdmin: Boolean = false,
    val status: String = "approved", // "pending" or "approved"
    val avatarColor: Int
)

@Entity(tableName = "group_settings")
data class GroupSettingsEntity(
    @PrimaryKey val groupId: String,
    val groupName: String
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val createdAt: Long,
    val senderEmail: String,
    val senderName: String,
    val senderRole: String
)

@Entity(tableName = "join_requests")
data class JoinRequestEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val timestamp: Long
)

@Entity(tableName = "private_messages")
data class PrivateMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roomId: String, // unique room identifier, e.g. sorted uid1_uid2
    val text: String,
    val createdAt: Long,
    val senderUid: String,
    val senderName: String
)
