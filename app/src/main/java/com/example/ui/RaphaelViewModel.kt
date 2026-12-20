package com.example.ui

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.preferences.AiProviderMode
import com.example.core.preferences.RaphaelSettings
import com.example.core.preferences.SettingsStore
import com.example.core.security.SecureCredentialStore
import com.example.core.system.DeviceTelemetry
import com.example.core.system.SystemTelemetry
import com.example.core.voice.VoiceController
import com.example.core.voice.VoiceState
import com.example.data.ai.AiRepository
import com.example.data.ai.AiRequest
import com.example.data.ai.AiResponse
import com.example.data.ai.AiTurn
import com.example.data.ai.ConnectionStatus
import com.example.data.ai.OfflineAssistantEngine
import com.example.data.ai.RaphaelAiRouter
import com.example.data.ai.WebFetchResult
import com.example.data.ai.WebResearchFetcher
import com.example.data.db.ConversationEntity
import com.example.data.db.FileRecordEntity
import com.example.data.db.MemoryEntity
import com.example.data.db.MessageEntity
import com.example.data.db.RaphaelDatabase
import com.example.data.db.TaskEntity
import com.example.data.repository.RaphaelRepository
import com.example.ui.components.CoreActivityState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

enum class RaphaelDestination(val label: String) {
    HOME("Home"),
    CHAT("Chat"),
    SKILLS("Skills"),
    MEMORY("Memory"),
    TOOLS("Tools"),
    FILES("Files"),
    SETTINGS("Settings"),
}

sealed interface WebResearchState {
    data object Idle : WebResearchState
    data object Loading : WebResearchState
    data class Loaded(val result: WebFetchResult) : WebResearchState
    data class Error(val message: String) : WebResearchState
}

@OptIn(ExperimentalCoroutinesApi::class)
class RaphaelViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val credentialStore = SecureCredentialStore(context)
    private val settingsStore = SettingsStore(context)
    private val offlineEngine = OfflineAssistantEngine()
    private val aiRouter: AiRepository = RaphaelAiRouter(credentialStore, offlineEngine)
    private val repository = RaphaelRepository(RaphaelDatabase.getInstance(context))

    val voiceController = VoiceController(context) { transcript ->
        sendCommand(transcript, navigateToChat = true)
    }

    val settings: StateFlow<RaphaelSettings> = settingsStore.settings

    private val _currentDestination = MutableStateFlow(RaphaelDestination.HOME)
    val currentDestination: StateFlow<RaphaelDestination> = _currentDestination.asStateFlow()

    private val _activeConversationId = MutableStateFlow<Long?>(null)
    val activeConversationId: StateFlow<Long?> = _activeConversationId.asStateFlow()

    val conversations: StateFlow<List<ConversationEntity>> = repository.observeConversations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<MessageEntity>> = _activeConversationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<MemoryEntity>> = repository.observeMemories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.observeTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val files: StateFlow<List<FileRecordEntity>> = repository.observeFiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _commandDraft = MutableStateFlow("")
    val commandDraft: StateFlow<String> = _commandDraft.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _coreState = MutableStateFlow(CoreActivityState.IDLE)
    val coreState: StateFlow<CoreActivityState> = _coreState.asStateFlow()

    private val _statusLine = MutableStateFlow("CORE SYNCHRONIZED • AWAITING COMMAND")
    val statusLine: StateFlow<String> = _statusLine.asStateFlow()

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Idle)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _telemetry = MutableStateFlow(SystemTelemetry.read(context))
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _hasCustomApiKey = MutableStateFlow(
        credentialStore.hasApiKey(SecureCredentialStore.CUSTOM_PROVIDER_ALIAS),
    )
    val hasCustomApiKey: StateFlow<Boolean> = _hasCustomApiKey.asStateFlow()

    private val _maskedApiKey = MutableStateFlow(
        credentialStore.maskedPreview(SecureCredentialStore.CUSTOM_PROVIDER_ALIAS),
    )
    val maskedApiKey: StateFlow<String> = _maskedApiKey.asStateFlow()

    private val _webState = MutableStateFlow<WebResearchState>(WebResearchState.Idle)
    val webState: StateFlow<WebResearchState> = _webState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            voiceController.state.collect { vState ->
                if (!_isProcessing.value) {
                    _coreState.value = when (vState) {
                        VoiceState.Idle -> CoreActivityState.IDLE
                        VoiceState.Listening -> CoreActivityState.LISTENING
                        VoiceState.Processing -> CoreActivityState.THINKING
                        VoiceState.Speaking -> CoreActivityState.SPEAKING
                        is VoiceState.Error -> CoreActivityState.ERROR
                    }
                }
            }
        }
        viewModelScope.launch {
            settings.collect { s ->
                voiceController.setSpeechRate(s.speechRate)
            }
        }
    }

    fun navigateTo(destination: RaphaelDestination) {
        _currentDestination.value = destination
        refreshTelemetry()
    }

    fun updateCommandDraft(text: String) {
        _commandDraft.value = text
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun refreshTelemetry() {
        _telemetry.value = SystemTelemetry.read(context)
    }

    fun startNewConversation() {
        viewModelScope.launch {
            val id = repository.createConversation("Resonance #${conversations.value.size + 1}")
            _activeConversationId.value = id
            _currentDestination.value = RaphaelDestination.CHAT
            _statusLine.value = "NEW CONVERSATION CHANNEL OPENED"
        }
    }

    fun selectConversation(id: Long) {
        _activeConversationId.value = id
        _currentDestination.value = RaphaelDestination.CHAT
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_activeConversationId.value == id) {
                _activeConversationId.value = null
            }
        }
    }

    fun clearActiveConversation() {
        val id = _activeConversationId.value ?: return
        viewModelScope.launch {
            repository.clearMessages(id)
            _statusLine.value = "CHANNEL TRANSCRIPT CLEARED"
        }
    }

    fun sendCommand(rawInput: String = _commandDraft.value, navigateToChat: Boolean = true) {
        val text = rawInput.trim()
        if (text.isEmpty() || _isProcessing.value) return
        _commandDraft.value = ""

        if (navigateToChat) {
            _currentDestination.value = RaphaelDestination.CHAT
        }

        viewModelScope.launch {
            _isProcessing.value = true
            _coreState.value = CoreActivityState.THINKING
            _statusLine.value = "ANALYZING QUERY • ${settings.value.providerMode.shortCode}"
            try {
                val convId = _activeConversationId.value ?: repository.createConversation(
                    title = text.take(40),
                ).also { _activeConversationId.value = it }

                val priorMessages = repository.getMessagesOnce(convId)
                val shouldRename = priorMessages.isEmpty()

                repository.appendMessage(
                    conversationId = convId,
                    role = "user",
                    content = text,
                    updateTitleTo = if (shouldRename) text.take(42) else null,
                )

                val memContext = repository.getMemoriesOnce()
                    .map { "[${it.category}] ${it.title}: ${it.content}" }
                val fileContext = repository.getFilesOnce()
                    .map { "${it.displayName}: ${it.excerptText.take(400)}" }
                val history = priorMessages
                    .filter { it.role == "user" || it.role == "raphael" }
                    .takeLast(10)
                    .map { AiTurn(role = if (it.role == "user") "user" else "assistant", content = it.content) }

                val request = AiRequest(
                    prompt = text,
                    history = history,
                    systemPrompt = settings.value.systemPersonaPrompt,
                    memoryContext = memContext,
                    fileContext = fileContext,
                    temperature = settings.value.temperature,
                )

                val response = aiRouter.sendMessage(request, settings.value)
                _coreState.value = CoreActivityState.EXECUTING

                when (response) {
                    is AiResponse.Success -> {
                        repository.appendMessage(
                            conversationId = convId,
                            role = "raphael",
                            content = response.text,
                            sourceLabel = response.sourceLabel,
                            isPlaceholder = response.isPlaceholder,
                        )
                        _statusLine.value = "RESPONSE COMPLETE • ${response.latencyMs} MS"
                        if (settings.value.autoSpeakReplies) {
                            voiceController.speak(response.text)
                        }
                    }

                    is AiResponse.Failure -> {
                        repository.appendMessage(
                            conversationId = convId,
                            role = "raphael",
                            content = response.message,
                            sourceLabel = response.sourceLabel,
                            isError = true,
                        )
                        _coreState.value = CoreActivityState.ERROR
                        _statusLine.value = "FAULT • ${response.sourceLabel}"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _coreState.value = CoreActivityState.ERROR
                _statusLine.value = "EXECUTION ERROR"
                _toastMessage.value = e.localizedMessage ?: "Command execution failed."
            } finally {
                _isProcessing.value = false
                if (_coreState.value != CoreActivityState.ERROR) {
                    delay(450)
                    if (voiceController.state.value is VoiceState.Idle) {
                        _coreState.value = CoreActivityState.IDLE
                    }
                }
                refreshTelemetry()
            }
        }
    }

    // Memory Vault CRUD
    fun addMemory(title: String, content: String, category: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.saveMemory(
                MemoryEntity(
                    title = title.trim(),
                    content = content.trim(),
                    category = category,
                ),
            )
            _toastMessage.value = "Memory sealed into vault."
        }
    }

    fun toggleMemoryPin(memory: MemoryEntity) {
        viewModelScope.launch {
            repository.updateMemory(memory.copy(pinned = !memory.pinned))
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch { repository.deleteMemory(id) }
    }

    // Task Planner CRUD
    fun addTask(title: String, details: String, priority: String, autoGenerateSteps: Boolean) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val steps = if (autoGenerateSteps) {
                offlineEngine.synthesizeLocalPlan(title.trim()).joinToString("\n")
            } else {
                ""
            }
            repository.saveTask(
                TaskEntity(
                    title = title.trim(),
                    details = details.trim(),
                    priority = priority,
                    stepsText = steps,
                ),
            )
            _toastMessage.value = "Task registered."
        }
    }

    fun toggleTaskStatus(task: TaskEntity) {
        viewModelScope.launch {
            val next = if (task.status == "ACTIVE") "DONE" else "ACTIVE"
            repository.updateTask(task.copy(status = next))
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch { repository.deleteTask(id) }
    }

    // Files (Android Storage Access Framework — zero broad storage permission)
    fun importFileUri(uri: Uri) {
        viewModelScope.launch {
            _statusLine.value = "INDEXING LOCAL ARTIFACT…"
            runCatching {
                withContext(Dispatchers.IO) {
                    val resolver = context.contentResolver
                    var name = "Imported Document"
                    var size = 0L
                    resolver.query(uri, null, null, null, null)?.use { cursor ->
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (cursor.moveToFirst()) {
                            if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                        }
                    }
                    val mime = resolver.getType(uri) ?: "application/octet-stream"
                    val isTextLike = mime.startsWith("text/") ||
                        mime.contains("json") ||
                        mime.contains("xml") ||
                        mime.contains("javascript") ||
                        name.endsWith(".kt") || name.endsWith(".rs") || name.endsWith(".py") ||
                        name.endsWith(".md") || name.endsWith(".txt") || name.endsWith(".csv") ||
                        name.endsWith(".toml") || name.endsWith(".yaml") || name.endsWith(".yml")

                    val excerpt = if (isTextLike) {
                        resolver.openInputStream(uri)?.use { stream ->
                            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                                val buf = CharArray(8192)
                                val read = reader.read(buf)
                                if (read > 0) String(buf, 0, read) else "(Empty text file)"
                            }
                        } ?: "(Unable to open file stream)"
                    } else {
                        "Binary artifact ($mime, $size bytes). Preview unavailable for non-text files."
                    }

                    FileRecordEntity(
                        displayName = name,
                        uriString = uri.toString(),
                        mimeType = mime,
                        sizeBytes = size,
                        excerptText = excerpt,
                    )
                }
            }.onSuccess { record ->
                repository.saveFile(record)
                _statusLine.value = "FILE INDEXED • ${record.displayName}"
                _toastMessage.value = "Indexed ${record.displayName}"
            }.onFailure { err ->
                _statusLine.value = "FILE IMPORT FAILED"
                _toastMessage.value = err.localizedMessage ?: "Unable to read selected file."
            }
        }
    }

    fun deleteFile(id: Long) {
        viewModelScope.launch { repository.deleteFile(id) }
    }

    fun sendFileForAnalysis(file: FileRecordEntity) {
        val prompt = "Analyze this file (`${file.displayName}`, ${file.mimeType}):\n\n```\n${file.excerptText.take(2800)}\n```"
        sendCommand(prompt, navigateToChat = true)
    }

    // Web Research
    fun fetchWebPage(url: String) {
        if (url.isBlank()) return
        viewModelScope.launch {
            _webState.value = WebResearchState.Loading
            _coreState.value = CoreActivityState.THINKING
            WebResearchFetcher.fetchPageText(url).fold(
                onSuccess = {
                    _webState.value = WebResearchState.Loaded(it)
                    _statusLine.value = "WEB EXTRACT COMPLETE"
                    _coreState.value = CoreActivityState.IDLE
                },
                onFailure = {
                    _webState.value = WebResearchState.Error(it.localizedMessage ?: "Request failed.")
                    _statusLine.value = "WEB EXTRACT ERROR"
                    _coreState.value = CoreActivityState.ERROR
                },
            )
        }
    }

    fun runCodeAnalysis(code: String): String = offlineEngine.analyzeCodeSnippet(code)

    // Settings & Encrypted Credentials
    fun updateSettings(transform: (RaphaelSettings) -> RaphaelSettings) {
        settingsStore.update(transform)
    }

    fun setProviderMode(mode: AiProviderMode) {
        settingsStore.update { it.copy(providerMode = mode) }
        _statusLine.value = "PROVIDER SET • ${mode.label.uppercase()}"
    }

    fun saveCustomApiKey(plainKey: String) {
        credentialStore.saveApiKey(SecureCredentialStore.CUSTOM_PROVIDER_ALIAS, plainKey)
        _hasCustomApiKey.value = credentialStore.hasApiKey(SecureCredentialStore.CUSTOM_PROVIDER_ALIAS)
        _maskedApiKey.value = credentialStore.maskedPreview(SecureCredentialStore.CUSTOM_PROVIDER_ALIAS)
        _connectionStatus.value = ConnectionStatus.Idle
        _toastMessage.value = if (plainKey.isBlank()) "API key cleared." else "API key encrypted in Keystore."
    }

    fun testCustomApiConnection() {
        viewModelScope.launch {
            _connectionStatus.value = ConnectionStatus.Testing
            _coreState.value = CoreActivityState.THINKING
            val result = aiRouter.testCustomConnection(settings.value)
            _connectionStatus.value = result
            _coreState.value = when (result) {
                is ConnectionStatus.Connected -> CoreActivityState.IDLE
                is ConnectionStatus.Error -> CoreActivityState.ERROR
                else -> CoreActivityState.IDLE
            }
            _statusLine.value = when (result) {
                is ConnectionStatus.Connected -> "API ONLINE • ${result.latencyMs} MS"
                is ConnectionStatus.Error -> "API TEST FAILED"
                else -> "READY"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceController.release()
    }
}
