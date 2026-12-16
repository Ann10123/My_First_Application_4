package com.example.my_first_application.model

import com.example.my_first_application.data.local.ChannelEntity
import com.example.my_first_application.data.local.PersonalChatEntity
import com.example.my_first_application.data.local.UserEntity

sealed interface ChatListItem {
    val uniqueKey: String
}

data class PersonalChat(
    override val uniqueKey: String,
    val entity: PersonalChatEntity,
    val senderName: String
) : ChatListItem

data class ChannelItem(
    override val uniqueKey: String,
    val entity: ChannelEntity,
    val adminName: String
) : ChatListItem

data class OnlineFriendsSection(
    override val uniqueKey: String = "online_friends_section",
    val friends: List<UserEntity>
) : ChatListItem