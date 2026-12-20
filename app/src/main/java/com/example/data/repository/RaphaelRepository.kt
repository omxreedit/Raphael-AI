package com.example.data.repository

import com.example.data.db.ConversationEntity
import com.example.data.db.FileRecordEntity
import com.example.data.db.MemoryEntity
import com.example.data.db.MessageEntity
import com.example.data.db.RaphaelDatabase
import com.example.data.db.TaskEntity
import kotlinx.coroutines.flow.Flow

class RaphaelRepository(db: RaphaelDatabase) {
    private val conversations = db.conversationDao()
    private val memories = db.memoryDao()
    private val tasks = db.taskDao()
    private val files = db.fileRecordDao()

    fun observeConversations(): Flow<List<ConversationEntity>> = conversations.observeConversations()
    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> = conversations.observeMessages(conversationId)
    fun observeMemories(): Flow<List<MemoryEntity>> = memories.observeAll()
    fun observeTasks(): Flow<List<TaskEntity>> = tasks.observeAll()
    fun observeFiles(): Flow<List<FileRecordEntity>> = files.observeAll()

    suspend fun createConversation(title: String = "New Resonance"): Long =
        conversations.insertConversation(ConversationEntity(title = title))

    suspend fun deleteConversation(id: Long) = conversations.deleteConversation(id)

    suspend fun getMessagesOnce(conversationId: Long): List<MessageEntity> =
        conversations.getMessagesOnce(conversationId)

    suspend fun appendMessage(
        conversationId: Long,
        role: String,
        content: String,
        sourceLabel: String = "",
        isPlaceholder: Boolean = false,
        isError: Boolean = false,
        updateTitleTo: String? = null,
    ): Long {
        val now = System.currentTimeMillis()
        val id = conversations.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                role = role,
                content = content,
                sourceLabel = sourceLabel,
                isPlaceholder = isPlaceholder,
                isError = isError,
                createdAt = now,
            ),
        )
        if (updateTitleTo != null) {
            conversations.touchConversation(conversationId, updateTitleTo.take(42), now)
        } else {
            conversations.bumpTimestamp(conversationId, now)
        }
        return id
    }

    suspend fun clearMessages(conversationId: Long) = conversations.clearMessages(conversationId)

    suspend fun getMemoriesOnce(): List<MemoryEntity> = memories.getAllOnce()
    suspend fun saveMemory(memory: MemoryEntity): Long = memories.insert(memory)
    suspend fun updateMemory(memory: MemoryEntity) = memories.update(memory)
    suspend fun deleteMemory(id: Long) = memories.deleteById(id)

    suspend fun saveTask(task: TaskEntity): Long = tasks.insert(task)
    suspend fun updateTask(task: TaskEntity) = tasks.update(task)
    suspend fun deleteTask(id: Long) = tasks.deleteById(id)

    suspend fun getFilesOnce(): List<FileRecordEntity> = files.getAllOnce()
    suspend fun saveFile(file: FileRecordEntity): Long = files.insert(file)
    suspend fun deleteFile(id: Long) = files.deleteById(id)
}
