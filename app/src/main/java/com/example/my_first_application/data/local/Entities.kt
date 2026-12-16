package com.example.my_first_application.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val userId: Int = 0,
    val name: String,
    val isOnline: Boolean = true
)

@Entity(
    tableName = "personal_chats",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class PersonalChatEntity(
    @PrimaryKey(autoGenerate = true)
    val chatId: Int = 0,
    val userId: Int,
    val lastMessage: String,
    val time: String
)

@Entity(
    tableName = "channels",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["adminId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["adminId"])]
)
data class ChannelEntity(
    @PrimaryKey(autoGenerate = true)
    val channelId: Int = 0,
    val adminId: Int,
    val title: String,
    val description: String,
    val subscribers: String
)

data class PersonalChatWithUser(
    @Embedded val chat: PersonalChatEntity,
    @Relation(parentColumn = "userId", entityColumn = "userId")
    val user: UserEntity
)

data class ChannelWithAdmin(
    @Embedded val channel: ChannelEntity,
    @Relation(parentColumn = "adminId", entityColumn = "userId")
    val admin: UserEntity
)