package com.example.my_first_application.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [UserEntity::class, PersonalChatEntity::class, ChannelEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "messenger_sqlite_db"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = database.chatDao()

                    val olenaId = dao.insertUser(UserEntity(name = "Олена Коваленко", isOnline = true)).toInt()
                    val andriiId = dao.insertUser(UserEntity(name = "Андрій", isOnline = true)).toInt()
                    val mamaId = dao.insertUser(UserEntity(name = "Мама", isOnline = false)).toInt()
                    val maksymId = dao.insertUser(UserEntity(name = "Максим", isOnline = true)).toInt()
                    dao.insertUser(UserEntity(name = "Ірина", isOnline = true))
                    dao.insertUser(UserEntity(name = "Дмитро", isOnline = true))
                    dao.insertUser(UserEntity(name = "Софія", isOnline = true))

                    dao.insertChat(PersonalChatEntity(userId = olenaId, lastMessage = "Привіт! Ти вже зробила лабораторну?", time = "14:20"))
                    dao.insertChat(PersonalChatEntity(userId = andriiId, lastMessage = "Скинув конспект у телеграм", time = "13:05"))
                    dao.insertChat(PersonalChatEntity(userId = mamaId, lastMessage = "Не забудь зайти в магазин, дорогою додому", time = "11:40"))
                    dao.insertChat(PersonalChatEntity(userId = maksymId, lastMessage = "...", time = "Вчора"))

                    dao.insertChannel(
                        ChannelEntity(
                            adminId = andriiId,
                            title = "Карта тривог",
                            description = "Увага! Оголошено повітряну тривогу!",
                            subscribers = "12.4K підписників"
                        )
                    )
                    dao.insertChannel(
                        ChannelEntity(
                            adminId = olenaId,
                            title = "Новини Університету",
                            description = "Розклад сесії вже доступний на сайті факультету",
                            subscribers = "3.1K підписників"
                        )
                    )
                }
            }
        }
    }
}