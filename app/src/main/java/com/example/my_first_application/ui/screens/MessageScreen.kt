package com.example.my_first_application.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.my_first_application.data.local.AppDatabase
import com.example.my_first_application.data.local.ChannelEntity
import com.example.my_first_application.data.local.PersonalChatEntity
import com.example.my_first_application.model.ChannelItem
import com.example.my_first_application.model.ChatListItem
import com.example.my_first_application.model.OnlineFriendsSection
import com.example.my_first_application.model.PersonalChat
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import com.example.my_first_application.data.remote.RetrofitClient
import com.example.my_first_application.data.repository.ChatRepository

class MessageViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).chatDao()
    private val repository = ChatRepository(dao, RetrofitClient.apiService)

    val items: StateFlow<List<ChatListItem>> = repository.allItemsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var isLoading by mutableStateOf(false)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    init {
        // Автоматичне завантаження даних з API при старті екрана
        loadDataFromApi()
    }

    fun loadDataFromApi() {
        viewModelScope.launch {
            isLoading = true
            statusMessage = null
            try {
                repository.syncFromApi()
                statusMessage = "Дані з API збережено в БД"
            } catch (e: Exception) {
                statusMessage = "Офлайн-режим (дані з локальної БД)"
            } finally {
                isLoading = false
            }
        }
    }

    fun addNewChat(senderName: String, message: String) {
        viewModelScope.launch { repository.addNewChat(senderName, message) }
    }

    fun addNewChannel(title: String, description: String) {
        viewModelScope.launch { repository.addNewChannel(title, description) }
    }

    fun updateChat(chat: PersonalChatEntity, newMessage: String) {
        viewModelScope.launch { repository.updateChat(chat, newMessage) }
    }

    fun updateChannel(channel: ChannelEntity, newTitle: String, newDesc: String) {
        viewModelScope.launch { repository.updateChannel(channel, newTitle, newDesc) }
    }

    fun deleteChat(chat: PersonalChatEntity) {
        viewModelScope.launch { repository.deleteChat(chat) }
    }

    fun deleteChannel(channel: ChannelEntity) {
        viewModelScope.launch { repository.deleteChannel(channel) }
    }
}

@Composable
fun PersonalChatCard(
    chat: PersonalChat,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chat.senderName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B4052)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = chat.entity.lastMessage,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = chat.entity.time,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Row {
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Редагувати", tint = Color(0xFF0B4052))
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Видалити", tint = Color(0xFFC62828))
                }
            }
        }
    }
}

@Composable
fun ChannelItemCard(
    channel: ChannelItem,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B4052))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📢 ${channel.entity.title}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = channel.entity.description,
                    fontSize = 14.sp,
                    color = Color(0xFFE1F5FE)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${channel.entity.subscribers} • Адмін: ${channel.adminName}",
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFFB9E6F6)
                )
            }
            Row {
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Редагувати", tint = Color.White)
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Видалити", tint = Color(0xFFFF8A80))
                }
            }
        }
    }
}

@Composable
fun OnlineFriendsRow(section: OnlineFriendsSection) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    ) {
        Text(
            text = "Зараз онлайн:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0B4052),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(section.friends, key = { it.userId }) { user ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(64.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1565C0)),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = user.name.first().toString(),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = user.name.substringBefore(" "),
                        fontSize = 12.sp,
                        color = Color(0xFF0B4052),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun MessageScreen(
    modifier: Modifier = Modifier,
    viewModel: MessageViewModel = viewModel()
) {
    var textContent by rememberSaveable { mutableStateOf("Чати") }
    val items by viewModel.items.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingChat by remember { mutableStateOf<PersonalChatEntity?>(null) }
    var editingChannel by remember { mutableStateOf<ChannelEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFB9E6F6))
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = textContent,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            color = Color(0xFF0B4052),
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0B4052),
                    contentColor = Color.White
                )
            ) {
                Text(text = "Новий запис")
            }

            OutlinedButton(
                onClick = { viewModel.loadDataFromApi() },
                enabled = !viewModel.isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Оновити з API", color = Color(0xFF0B4052))
            }

            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color(0xFF0B4052),
                    strokeWidth = 2.dp
                )
            }
        }

        viewModel.statusMessage?.let { status ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = status,
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                color = Color(0xFF1565C0)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(
                items = items,
                key = { it.uniqueKey }
            ) { item ->
                when (item) {
                    is OnlineFriendsSection -> OnlineFriendsRow(section = item)
                    is PersonalChat -> PersonalChatCard(
                        chat = item,
                        onEditClick = { editingChat = item.entity },
                        onDeleteClick = {
                            textContent = "Запис видалено"
                            viewModel.deleteChat(item.entity)
                        }
                    )
                    is ChannelItem -> ChannelItemCard(
                        channel = item,
                        onEditClick = { editingChannel = item.entity },
                        onDeleteClick = {
                            textContent = "Канал видалено"
                            viewModel.deleteChannel(item.entity)
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        var isChannel by remember { mutableStateOf(false) }
        var titleOrName by remember { mutableStateOf("") }
        var messageOrDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (isChannel) "Додати канал" else "Додати особистий чат") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isChannel, onCheckedChange = { isChannel = it })
                        Text("Створити як канал")
                    }
                    OutlinedTextField(
                        value = titleOrName,
                        onValueChange = { titleOrName = it },
                        label = { Text(if (isChannel) "Назва каналу" else "Ім'я співрозмовника") }
                    )
                    OutlinedTextField(
                        value = messageOrDesc,
                        onValueChange = { messageOrDesc = it },
                        label = { Text(if (isChannel) "Опис каналу" else "Повідомлення") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (titleOrName.isNotBlank() && messageOrDesc.isNotBlank()) {
                        if (isChannel) {
                            viewModel.addNewChannel(titleOrName, messageOrDesc)
                            textContent = "Створено новий канал"
                        } else {
                            viewModel.addNewChat(titleOrName, messageOrDesc)
                            textContent = "Створено новий чат"
                        }
                        showAddDialog = false
                    }
                }) { Text("Зберегти") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Скасувати") }
            }
        )
    }

    editingChat?.let { chat ->
        var newText by remember { mutableStateOf(chat.lastMessage) }
        AlertDialog(
            onDismissRequest = { editingChat = null },
            title = { Text("Редагувати повідомлення") },
            text = {
                OutlinedTextField(
                    value = newText,
                    onValueChange = { newText = it },
                    label = { Text("Текст повідомлення") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newText.isNotBlank()) {
                        viewModel.updateChat(chat, newText)
                        textContent = "Чат оновлено"
                        editingChat = null
                    }
                }) { Text("Оновити") }
            },
            dismissButton = {
                TextButton(onClick = { editingChat = null }) { Text("Скасувати") }
            }
        )
    }

    editingChannel?.let { channel ->
        var newTitle by remember { mutableStateOf(channel.title) }
        var newDesc by remember { mutableStateOf(channel.description) }
        AlertDialog(
            onDismissRequest = { editingChannel = null },
            title = { Text("Редагувати канал") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Назва каналу") }
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Опис каналу") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newTitle.isNotBlank() && newDesc.isNotBlank()) {
                        viewModel.updateChannel(channel, newTitle, newDesc)
                        textContent = "Канал оновлено"
                        editingChannel = null
                    }
                }) { Text("Оновити") }
            },
            dismissButton = {
                TextButton(onClick = { editingChannel = null }) { Text("Скасувати") }
            }
        )
    }
}