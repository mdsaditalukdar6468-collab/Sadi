package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.*
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ChatRepository(
        database.userDao(),
        database.groupSettingsDao(),
        database.messageDao(),
        database.joinRequestDao(),
        database.privateMessageDao()
    )

    companion object {
        const val FIXED_GROUP_ID = "we_are_friends_group_id"
        const val CORRECT_ENTRY_CODE = "646800"
    }

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeUserFlow: StateFlow<UserEntity?> = _currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(null)
            else repository.getAllUsersFlow().map { usersList ->
                val found = usersList.find { it.uid == user.uid }
                // fallback to original if not found (e.g. initial memory state)
                found ?: user
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    // Cache user credentials locally in memory for this demo authentication simulation
    private val credentialsStore = mutableMapOf<String, String>()

    val groupSettings: StateFlow<GroupSettingsEntity?> = repository.getGroupSettingsFlow(FIXED_GROUP_ID)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GroupSettingsEntity(FIXED_GROUP_ID, "We Are Friends")
        )

    val messages: StateFlow<List<MessageEntity>> = repository.getAllMessagesFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allUsers: StateFlow<List<UserEntity>> = repository.getAllUsersFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val joinRequests: StateFlow<List<JoinRequestEntity>> = repository.getAllRequestsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _activeRoomId = MutableStateFlow<String?>(null)
    
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val privateMessages: StateFlow<List<PrivateMessageEntity>> = _activeRoomId
        .flatMapLatest { roomId ->
            if (roomId == null) flowOf(emptyList())
            else repository.getPrivateMessagesFlow(roomId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            seedDatabaseIfNeeded()
            _isInitializing.value = false
        }
    }

    private suspend fun seedDatabaseIfNeeded() {
        // Build mock credentials pool
        credentialsStore["sadi@friends.com"] = "123456"
        credentialsStore["member@friends.com"] = "123456"
        credentialsStore["admin@friends.com"] = "123456"

        // Check if group settings already exist
        val currentSettings = repository.getGroupSettings(FIXED_GROUP_ID)
        if (currentSettings == null) {
            repository.saveGroupSettings(GroupSettingsEntity(FIXED_GROUP_ID, "We Are Friends 👥"))

            // Seed user catalog
            repository.insertUser(UserEntity("sadi@friends.com", "sadi@friends.com", "Sadi (Admin)", "admin", isSuperAdmin = true, status = "approved", avatarColor = 0xFF2196F3.toInt()))
            repository.insertUser(UserEntity("member@friends.com", "member@friends.com", "Fahim", "member", isSuperAdmin = false, status = "approved", avatarColor = 0xFF4CAF50.toInt()))
            repository.insertUser(UserEntity("admin@friends.com", "admin@friends.com", "Anika", "admin", isSuperAdmin = false, status = "approved", avatarColor = 0xFFE91E63.toInt()))

            // Seed introductory messages
            val now = System.currentTimeMillis()
            repository.insertMessage(
                MessageEntity(
                    text = "Welcome to Our Group! 👥 Feel free to chat here.",
                    createdAt = now - 600000,
                    senderEmail = "system@friends.com",
                    senderName = "System Bot",
                    senderRole = "admin"
                )
            )
            repository.insertMessage(
                MessageEntity(
                    text = "Ki obstha shobai? Sabai kemon acho?",
                    createdAt = now - 300000,
                    senderEmail = "member@friends.com",
                    senderName = "Fahim",
                    senderRole = "member"
                )
            )
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit, onFail: (String) -> Unit) {
        viewModelScope.launch {
            val sanitizedEmail = email.trim().lowercase()
            val storedPassword = credentialsStore[sanitizedEmail]
            if (storedPassword != null && storedPassword == password) {
                var userObj = repository.getUserByUid(sanitizedEmail)
                if (userObj == null) {
                    userObj = UserEntity(
                        uid = sanitizedEmail,
                        email = sanitizedEmail,
                        displayName = sanitizedEmail.substringBefore("@"),
                        role = if (sanitizedEmail == "sadi@friends.com" || sanitizedEmail == "admin@friends.com") "admin" else "member",
                        isSuperAdmin = sanitizedEmail == "sadi@friends.com",
                        status = "approved",
                        avatarColor = 0xFF9C27B0.toInt()
                    )
                    repository.insertUser(userObj)
                }
                _currentUser.value = userObj
                onSuccess()
            } else {
                onFail("Bhul Hoyeche: Password thik noy ba account-ti nei.")
            }
        }
    }

    fun register(
        email: String, 
        password: String, 
        displayName: String, 
        role: String, 
        avatarColor: Int, 
        onSuccess: () -> Unit, 
        onFail: (String) -> Unit
    ) {
        viewModelScope.launch {
            val sanitizedEmail = email.trim().lowercase()
            if (sanitizedEmail.isEmpty() || password.isEmpty() || displayName.isEmpty()) {
                onFail("Oshubidha: Shob ghor purnon korun.")
                return@launch
            }

            val userObj = UserEntity(
                uid = sanitizedEmail,
                email = sanitizedEmail,
                displayName = displayName,
                role = role,
                isSuperAdmin = sanitizedEmail == "sadi@friends.com",
                status = "approved",
                avatarColor = avatarColor
            )

            repository.insertUser(userObj)
            credentialsStore[sanitizedEmail] = password
            _currentUser.value = userObj
            onSuccess()
        }
    }

    fun joinWithCode(name: String, code: String, onSuccess: () -> Unit, onFail: (String) -> Unit) {
        viewModelScope.launch {
            val nameTrim = name.trim()
            val codeTrim = code.trim()
            if (nameTrim.isEmpty() || codeTrim.isEmpty()) {
                onFail("Oshubidha: Doya kore nam ebong code duto-i likhun.")
                return@launch
            }

            if (codeTrim != CORRECT_ENTRY_CODE) {
                onFail("Bhul Code: Tomar dewa code-ti thik na!")
                return@launch
            }

            // Create anonymous registration with status: pending
            val customUid = "anon_" + System.currentTimeMillis().toString().takeLast(6)
            val userObj = UserEntity(
                uid = customUid,
                email = "",
                displayName = nameTrim,
                role = "member",
                isSuperAdmin = false,
                status = "pending",
                avatarColor = 0xFF4CAF50.toInt()
            )

            repository.insertUser(userObj)

            // Submit requests
            repository.insertRequest(
                JoinRequestEntity(
                    uid = customUid,
                    name = nameTrim,
                    timestamp = System.currentTimeMillis()
                )
            )

            _currentUser.value = userObj
            onSuccess()
        }
    }

    fun approveUser(uid: String) {
        viewModelScope.launch {
            repository.updateUserStatus(uid, "approved")
            repository.deleteRequest(uid)
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun sendMessage(text: String) {
        val user = _currentUser.value ?: return
        if (text.trim().isEmpty()) return

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val messageObj = MessageEntity(
                text = text,
                createdAt = now,
                senderEmail = user.email,
                senderName = user.displayName,
                senderRole = user.role
            )
            repository.insertMessage(messageObj)

            // Dynamic replies mock
            simulateFriendReply(text)
        }
    }

    private fun simulateFriendReply(userText: String) {
        viewModelScope.launch {
            delay(1500)
            val friends = listOf(
                UserEntity("member@friends.com", "member@friends.com", "Fahim", "member", isSuperAdmin = false, status = "approved", avatarColor = 0xFF4CAF50.toInt()),
                UserEntity("admin@friends.com", "admin@friends.com", "Anika", "admin", isSuperAdmin = false, status = "approved", avatarColor = 0xFFE91E63.toInt())
            ).filter { it.uid != _currentUser.value?.uid }

            if (friends.isEmpty()) return@launch
            val responder = friends.random()

            val responses = listOf(
                "Darun hoyeche! 😊",
                "Hehehe, thik bolecho!",
                "Sotti, amader group-ta khub active!",
                "Great to hear that!",
                "Ha, sotti bhalo lagche chat kore.",
                "Abossoi!! Cholo aj bikele adda dei."
            )

            val replyText = responses.random()
            repository.insertMessage(
                MessageEntity(
                    text = replyText,
                    createdAt = System.currentTimeMillis(),
                    senderEmail = responder.email,
                    senderName = responder.displayName,
                    senderRole = responder.role
                )
            )
        }
    }

    fun updateGroupName(newName: String, onComplete: (Boolean, String) -> Unit) {
        val user = _currentUser.value
        if (user == null) {
            onComplete(false, "User log in kora nei.")
            return
        }

        // Only admins can change group name
        if (user.role != "admin") {
            onComplete(false, "Khomota Nei! Shudhu 10 jon admin ba Super Admin (Sadi) nam bodlate parbe.")
            return
        }

        val nameTrim = newName.trim()
        if (nameTrim.isEmpty()) {
            onComplete(false, "Bhul: Nam faka rakha jabe na.")
            return
        }

        viewModelScope.launch {
            repository.updateGroupSettings(GroupSettingsEntity(FIXED_GROUP_ID, nameTrim))
            onComplete(true, "Safol! Group-er nam change hoyeche.")
        }
    }

    fun setActiveRoomId(roomId: String?) {
        _activeRoomId.value = roomId
    }

    fun sendPrivateMessage(roomId: String, text: String) {
        val user = _currentUser.value ?: return
        if (text.trim().isEmpty()) return

        viewModelScope.launch {
            repository.insertPrivateMessage(
                PrivateMessageEntity(
                    roomId = roomId,
                    text = text,
                    createdAt = System.currentTimeMillis(),
                    senderUid = user.uid,
                    senderName = user.displayName
                )
            )
            simulatePrivateReply(roomId, text)
        }
    }

    private fun simulatePrivateReply(roomId: String, userText: String) {
        viewModelScope.launch {
            delay(1500)
            val activeUser = _currentUser.value ?: return@launch
            val components = roomId.split("_")
            val otherUid = components.firstOrNull { it != activeUser.uid } ?: components.first()
            val otherUser = repository.getUserByUid(otherUid)

            val otherName = otherUser?.displayName ?: "Bondhu"
            val responses = listOf(
                "Ami mail dekhlam, shob bhaloi.",
                "Ami code entry validation dekhlam, transparent dynamic real responsive!",
                "Ami group-e backup message ditesi.",
                "Eita direct personal workspace screen dynamic complete messaging!",
                "Dhonnobad inbox checking ar jonne."
            )

            repository.insertPrivateMessage(
                PrivateMessageEntity(
                    roomId = roomId,
                    text = responses.random(),
                    createdAt = System.currentTimeMillis(),
                    senderUid = otherUid,
                    senderName = otherName
                )
            )
        }
    }

    fun execSuperPower(onComplete: (String) -> Unit) {
        val user = _currentUser.value
        if (user == null || !user.isSuperAdmin) {
            onComplete("Permission Denied: Shudhu Sadi-r kache super power ache.")
            return
        }

        viewModelScope.launch {
            repository.clearAllMessages()
            repository.clearAllPrivateMessages()
            repository.clearAllUsersExceptSadi(user.uid)
            onComplete("👑 Sadi's Super Power Activated: Shob message delete hoyeche ebong user list clear kora hoyeche!")
        }
    }
}
