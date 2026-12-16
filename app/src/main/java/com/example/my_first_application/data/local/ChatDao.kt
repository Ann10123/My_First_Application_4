package com.example.my_first_application.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM users WHERE isOnline = 1")
    fun getOnlineUsers(): Flow<List<UserEntity>>

    @Transaction
    @Query("SELECT * FROM personal_chats ORDER BY chatId DESC")
    fun getAllPersonalChats(): Flow<List<PersonalChatWithUser>>

    @Transaction
    @Query("SELECT * FROM channels ORDER BY channelId DESC")
    fun getAllChannels(): Flow<List<ChannelWithAdmin>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChats(chats: List<PersonalChatEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: PersonalChatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: ChannelEntity)

    @Update
    suspend fun updateChat(chat: PersonalChatEntity)

    @Update
    suspend fun updateChannel(channel: ChannelEntity)

    @Delete
    suspend fun deleteChat(chat: PersonalChatEntity)

    @Delete
    suspend fun deleteChannel(channel: ChannelEntity)
}