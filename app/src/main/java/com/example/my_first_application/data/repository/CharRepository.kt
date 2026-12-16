package com.example.my_first_application.data.repository

import com.example.my_first_application.data.local.ChannelEntity
import com.example.my_first_application.data.local.ChatDao
import com.example.my_first_application.data.local.PersonalChatEntity
import com.example.my_first_application.data.local.UserEntity
import com.example.my_first_application.data.remote.MessengerApiService
import com.example.my_first_application.model.ChannelItem
import com.example.my_first_application.model.ChatListItem
import com.example.my_first_application.model.OnlineFriendsSection
import com.example.my_first_application.model.PersonalChat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ChatRepository(
    private val dao: ChatDao,
    private val api: MessengerApiService
) {
    val allItemsFlow: Flow<List<ChatListItem>> = combine(
        dao.getOnlineUsers(),
        dao.getAllPersonalChats(),
        dao.getAllChannels()
    ) { users, chats, channels ->
        buildList {
            if (users.isNotEmpty()) {
                add(OnlineFriendsSection(friends = users))
            }
            chats.forEach { item ->
                add(
                    PersonalChat(
                        uniqueKey = "chat_${item.chat.chatId}",
                        entity = item.chat,
                        senderName = item.user.name
                    )
                )
            }
            channels.forEach { item ->
                add(
                    ChannelItem(
                        uniqueKey = "channel_${item.channel.channelId}",
                        entity = item.channel,
                        adminName = item.admin.name
                    )
                )
            }
        }
    }

    suspend fun syncFromApi() {
        val remoteUsers = api.getUsers()
        val remotePosts = api.getPosts()

        val userEntities = remoteUsers.map { dto ->
            UserEntity(
                userId = 100 + dto.id,
                name = dto.name,
                isOnline = dto.id % 2 == 1
            )
        }
        dao.insertUsers(userEntities)

        val chatEntities = remotePosts.map { post ->
            PersonalChatEntity(
                chatId = 100 + post.id,
                userId = 100 + post.userId,
                lastMessage = post.title.replaceFirstChar { it.uppercase() },
                time = "API"
            )
        }
        dao.insertChats(chatEntities)
    }

    suspend fun addNewChat(senderName: String, message: String) {
        val userId = dao.insertUser(UserEntity(name = senderName, isOnline = true)).toInt()
        dao.insertChat(PersonalChatEntity(userId = userId, lastMessage = message, time = "Щойно"))
    }

    suspend fun addNewChannel(title: String, description: String) {
        val adminId = dao.insertUser(UserEntity(name = "Адміністратор", isOnline = false)).toInt()
        dao.insertChannel(
            ChannelEntity(
                adminId = adminId,
                title = title,
                description = description,
                subscribers = "1 підписник"
            )
        )
    }

    suspend fun updateChat(chat: PersonalChatEntity, newMessage: String) {
        dao.updateChat(chat.copy(lastMessage = newMessage, time = "Змінено"))
    }

    suspend fun updateChannel(channel: ChannelEntity, newTitle: String, newDesc: String) {
        dao.updateChannel(channel.copy(title = newTitle, description = newDesc))
    }

    suspend fun deleteChat(chat: PersonalChatEntity) = dao.deleteChat(chat)

    suspend fun deleteChannel(channel: ChannelEntity) = dao.deleteChannel(channel)
}