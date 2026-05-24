package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.MessageEntity
import com.example.data.db.UserEntity
import com.example.ui.ChatViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppController()
                }
            }
        }
    }
}

sealed interface ActiveScreen {
    object Chat : ActiveScreen
    data class PrivateChat(val friend: UserEntity) : ActiveScreen
    object AdminDashboard : ActiveScreen
}

@Composable
fun MainAppController() {
    val viewModel: ChatViewModel = viewModel()
    val isInitializing by viewModel.isInitializing.collectAsState()
    val currentUser by viewModel.activeUserFlow.collectAsState()

    var activeScreen by remember { mutableStateOf<ActiveScreen>(ActiveScreen.Chat) }

    LaunchedEffect(currentUser) {
        if (currentUser == null) {
            activeScreen = ActiveScreen.Chat
        }
    }

    if (isInitializing) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("loading_indicator")
            )
        }
    } else {
        val user = currentUser
        if (user == null) {
            AuthScreen(viewModel)
        } else if (user.status == "pending") {
            WaitingScreen(viewModel)
        } else {
            when (val screen = activeScreen) {
                is ActiveScreen.Chat -> {
                    GroupChatScreen(
                        viewModel = viewModel,
                        currentUser = user,
                        onNavigateToPrivate = { friend ->
                            activeScreen = ActiveScreen.PrivateChat(friend)
                        },
                        onNavigateToAdmin = {
                            activeScreen = ActiveScreen.AdminDashboard
                        }
                    )
                }
                is ActiveScreen.PrivateChat -> {
                    PrivateChatScreen(
                        viewModel = viewModel,
                        currentUser = user,
                        friendObj = screen.friend,
                        onBack = { activeScreen = ActiveScreen.Chat }
                    )
                }
                is ActiveScreen.AdminDashboard -> {
                    AdminDashboardScreen(
                        viewModel = viewModel,
                        onBack = { activeScreen = ActiveScreen.Chat }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: ChatViewModel) {
    val context = LocalContext.current
    var isCodeMode by remember { mutableStateOf(true) } // Highlight entry code onboarding first
    var isRegisterMode by remember { mutableStateOf(false) }

    // Onboarding code entry fields
    var codeName by remember { mutableStateOf("") }
    var entryCode by remember { mutableStateOf("") }

    // Traditional log in credentials
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("member") }
    var selectedColorIndex by remember { mutableStateOf(0) }

    val avatarColors = listOf(
        0xFF2196F3.toInt(),
        0xFF4CAF50.toInt(),
        0xFFFF9800.toInt(),
        0xFFE91E63.toInt(),
        0xFF9C27B0.toInt(),
        0xFF607D8B.toInt()
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "We Are Friends 👥",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 24.sp
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isCodeMode) {
                        Text(
                            text = "Group Code Login 👥",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        OutlinedTextField(
                            value = codeName,
                            onValueChange = { codeName = it },
                            label = { Text("Tomar Nam Likhun") },
                            placeholder = { Text("E.g. Fahim") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("code_name_input")
                        )

                        OutlinedTextField(
                            value = entryCode,
                            onValueChange = { entryCode = it },
                            label = { Text("Entry Code") },
                            placeholder = { Text("646800") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp)
                                .testTag("entry_code_input")
                        )

                        Button(
                            onClick = {
                                viewModel.joinWithCode(codeName, entryCode,
                                    onSuccess = {
                                        Toast.makeText(context, "Abedon Sofol! Welcome pending wait.", Toast.LENGTH_SHORT).show()
                                    },
                                    onFail = { error ->
                                        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("code_submit_button")
                        ) {
                            Text(
                                "Join Request Pathan",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        TextButton(onClick = { isCodeMode = false }) {
                            Text("Click here to Login as Admin or Guest")
                        }
                    } else {
                        Text(
                            text = if (isRegisterMode) "Notun Account Khulun" else "Group-e Provesh Korun",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email likhun") },
                            placeholder = { Text("example@friends.com") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password likhun") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (isRegisterMode) 12.dp else 20.dp)
                        )

                        if (isRegisterMode) {
                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                label = { Text("Tomar Nam") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                            )

                            Text(
                                text = "Group Podobi (Role) Select Korun:",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .padding(bottom = 8.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Card(
                                    onClick = { selectedRole = "member" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedRole == "member") {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        }
                                    )
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("MEMBER 👤", fontWeight = FontWeight.Bold)
                                    }
                                }

                                Card(
                                    onClick = { selectedRole = "admin" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedRole == "admin") {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        }
                                    )
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("ADMIN 👑", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (isRegisterMode) {
                                    viewModel.register(
                                        email = email,
                                        password = password,
                                        displayName = displayName,
                                        role = selectedRole,
                                        avatarColor = avatarColors[selectedColorIndex],
                                        onSuccess = { Toast.makeText(context, "Account Safol!", Toast.LENGTH_SHORT).show() },
                                        onFail = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                    )
                                } else {
                                    viewModel.login(
                                        email = email,
                                        password = password,
                                        onSuccess = { Toast.makeText(context, "Shagotom!", Toast.LENGTH_SHORT).show() },
                                        onFail = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(text = if (isRegisterMode) "Register" else "Login")
                        }

                        if (!isRegisterMode) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "★ Quick testing accounts with password \"123456\":\n• sadi@friends.com (ADMIN / SUPER ADMIN)\n• member@friends.com (MEMBER)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { isRegisterMode = !isRegisterMode }) {
                                Text(if (isRegisterMode) "Already have accounts?" else "Register accounts?")
                            }
                            TextButton(onClick = { isCodeMode = true }) {
                                Text("Back to Code Login")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WaitingScreen(viewModel: ChatViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(50.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Apekkha Korun...",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Admin ekhono tomake approve koreni. Approve korle automatic app chalu hobe.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(30.dp))
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30)),
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(48.dp)
            ) {
                Text("Pichone Jan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupChatScreen(
    viewModel: ChatViewModel,
    currentUser: UserEntity,
    onNavigateToPrivate: (UserEntity) -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val messages by viewModel.messages.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val groupSettings by viewModel.groupSettings.collectAsState()
    var modalVisible by remember { mutableStateOf(false) }

    val lazyListState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            lazyListState.animateScrollToItem(messages.size)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFDDE2F1), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "WF",
                                color = Color(0xFF005CBB),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = (groupSettings?.groupName ?: "We Are Friends") + " 👥",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "12 members, 4 online",
                                fontSize = 11.sp,
                                color = Color(0xFF44474E)
                            )
                        }
                    }
                },
                actions = {
                    if (currentUser.role == "admin" || currentUser.isSuperAdmin) {
                        TextButton(
                            onClick = onNavigateToAdmin,
                            modifier = Modifier.testTag("admin_panel_button")
                        ) {
                            Text("Requests", color = Color(0xFF34C759), fontWeight = FontWeight.Bold)
                        }
                    }
                    IconButton(
                        onClick = { modalVisible = true },
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings Icon",
                            tint = Color(0xFF44474E)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.shadow(elevation = 1.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .testTag("chat_messages_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE1E2E9), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "TODAY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF44474E),
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                items(messages, key = { it.id }) { message ->
                    val isMyMsg = message.senderEmail == currentUser.email
                    MessageBubble(
                        message = message,
                        isCurrentUser = isMyMsg,
                        allUsers = allUsers,
                        currentUser = currentUser,
                        onPressAvatar = onNavigateToPrivate
                    )
                }
            }

            ChatInputRow { sentText ->
                viewModel.sendMessage(sentText)
            }
        }
    }

    if (modalVisible) {
        SettingsDialog(
            viewModel = viewModel,
            currentUser = currentUser,
            onDismiss = { modalVisible = false }
        )
    }
}

@Composable
fun MessageBubble(
    message: MessageEntity,
    isCurrentUser: Boolean,
    allUsers: List<UserEntity>,
    currentUser: UserEntity,
    onPressAvatar: (UserEntity) -> Unit
) {
    val sdf = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val formattedTime = sdf.format(Date(message.createdAt))

    val senderObj = remember(message.senderEmail, allUsers) {
        allUsers.find { it.uid == message.senderEmail || it.email == message.senderEmail } ?: UserEntity(
            uid = message.senderEmail,
            email = message.senderEmail,
            displayName = message.senderName,
            role = message.senderRole,
            isSuperAdmin = false,
            status = "approved",
            avatarColor = 0xFFDDE2F1.toInt()
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isCurrentUser) {
            val (avatarBg, avatarTextCol) = when {
                message.senderName.contains("Sadi", ignoreCase = true) ->
                    Pair(Color(0xFFD1E1FF), Color(0xFF001D4D))
                message.senderName.contains("Joydeep", ignoreCase = true) ->
                    Pair(Color(0xFFFFDBCB), Color(0xFF2E1500))
                message.senderName.contains("Anika", ignoreCase = true) ->
                    Pair(Color(0xFFFFDBCB), Color(0xFF2E1500))
                else ->
                    Pair(Color(0xFFDDE2F1), Color(0xFF005CBB))
            }

            val initials = message.senderName.take(1).uppercase(Locale.ROOT)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(avatarBg, CircleShape)
                    .clickable {
                        onPressAvatar(senderObj)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = avatarTextCol,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start
        ) {
            if (!isCurrentUser) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 2.dp, start = 4.dp)
                ) {
                    val senderNameColor = if (message.senderName.contains("Sadi", ignoreCase = true)) {
                        Color(0xFF6750A4)
                    } else {
                        Color(0xFF005CBB)
                    }
                    Text(
                        text = message.senderName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = senderNameColor
                    )
                    if (message.senderRole == "admin") {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "[ADMIN]",
                            fontWeight = FontWeight.Black,
                            fontSize = 8.sp,
                            color = Color(0xFFEF4444)
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isCurrentUser) 16.dp else 0.dp,
                    bottomEnd = if (isCurrentUser) 0.dp else 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrentUser) {
                        Color(0xFF005CBB)
                    } else {
                        PureWhite
                    }
                ),
                border = if (!isCurrentUser) {
                    androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE1E2E9))
                } else {
                    null
                },
                modifier = Modifier
                    .widthIn(max = 270.dp)
                    .shadow(
                        elevation = if (isCurrentUser) 2.dp else 1.dp,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isCurrentUser) 16.dp else 0.dp,
                            bottomEnd = if (isCurrentUser) 0.dp else 16.dp
                        )
                    )
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = if (isCurrentUser) PureWhite else Color(0xFF1B1B1F),
                        lineHeight = 20.sp
                    )
                }
            }

            if (isCurrentUser) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp, end = 2.dp)
                ) {
                    Text(
                        text = formattedTime,
                        fontSize = 10.sp,
                        color = Color(0xFF74777F)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Sent",
                        tint = Color(0xFF005CBB),
                        modifier = Modifier.size(12.dp)
                    )
                }
            } else {
                Text(
                    text = formattedTime,
                    fontSize = 10.sp,
                    color = Color(0xFF74777F),
                    modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ChatInputRow(onSendMessage: (String) -> Unit) {
    var textState by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .shadow(elevation = 4.dp),
        color = PureWhite
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFDDE2F1))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { /* Attachment mocked */ },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Attachment",
                        tint = Color(0xFF005CBB),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(Color(0xFFF3F4F9), RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    TextField(
                        value = textState,
                        onValueChange = { textState = it },
                        placeholder = { Text("Ekhaney likhun...", fontSize = 14.sp, color = Color(0xFF74777F)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_text_input"),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                IconButton(
                    onClick = {
                        if (textState.trim().isNotEmpty()) {
                            onSendMessage(textState)
                            textState = ""
                        }
                    },
                    enabled = textState.trim().isNotEmpty(),
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            if (textState.trim().isNotEmpty()) Color(0xFF005CBB) else Color(0xFFDDE2F1),
                            RoundedCornerShape(14.dp)
                        )
                        .shadow(
                            elevation = if (textState.trim().isNotEmpty()) 4.dp else 0.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .testTag("send_message_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send Message Button",
                        tint = if (textState.trim().isNotEmpty()) PureWhite else Color(0xFF74777F),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    viewModel: ChatViewModel,
    currentUser: UserEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val groupSettings by viewModel.groupSettings.collectAsState()
    var newGroupName by remember { mutableStateOf("") }

    var showAlertDialog by remember { mutableStateOf(false) }
    var alertDialogTitle by remember { mutableStateOf("") }
    var alertDialogMessage by remember { mutableStateOf("") }
    var isSuccessAction by remember { mutableStateOf(false) }

    LaunchedEffect(groupSettings) {
        groupSettings?.let {
            newGroupName = it.groupName
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Group Settings ⚙",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_icon")) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close Modal")
                        }
                    }
                }

                item {
                    Text(
                        text = "Tomar Podobi: " + currentUser.role.uppercase(Locale.ROOT),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                item {
                    Text(
                        text = "Shudhu select kora admins group settings (Group-er nam) update korte parbe.",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }

                item {
                    OutlinedTextField(
                        value = newGroupName,
                        onValueChange = { newGroupName = it },
                        label = { Text("Notun group-er nam") },
                        placeholder = { Text("Example: Bondhu Sobai") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("group_name_input")
                    )
                }

                item {
                    Button(
                        onClick = {
                            viewModel.updateGroupName(newGroupName) { success, message ->
                                alertDialogTitle = if (success) "Safol!" else "Khomota Nei!"
                                alertDialogMessage = message
                                isSuccessAction = success
                                showAlertDialog = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_settings_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            "Nam Bodlan",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                if (currentUser.isSuperAdmin) {
                    item {
                        Button(
                            onClick = {
                                viewModel.execSuperPower { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    onDismiss()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sadi_super_power_button")
                        ) {
                            Text("👑 Sadi's Super Control", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = {
                            viewModel.logout()
                            onDismiss()
                            Toast.makeText(context, "Log Out Safol!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("logout_button"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.error)
                        )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "App Theke Log Out Hon",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                item {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_settings_button")
                    ) {
                        Text("Bondho Korun", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showAlertDialog) {
        AlertDialog(
            onDismissRequest = { showAlertDialog = false },
            title = {
                Text(
                    text = alertDialogTitle,
                    fontWeight = FontWeight.Bold,
                    color = if (isSuccessAction) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            },
            text = {
                Text(
                    text = alertDialogMessage,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAlertDialog = false
                        if (isSuccessAction) {
                            onDismiss()
                        }
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: ChatViewModel, onBack: () -> Unit) {
    val requests by viewModel.joinRequests.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Panel (Requests)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF7F9FF))
        ) {
            Text(
                text = "Pending Join Requests:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp),
                color = Color(0xFF1B1B1F)
            )

            if (requests.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No pending requests right now.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(requests) { request ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = request.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1B1B1F)
                                )
                                Button(
                                    onClick = { viewModel.approveUser(request.uid) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34C759))
                                ) {
                                    Text("Approve", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateChatScreen(
    viewModel: ChatViewModel,
    currentUser: UserEntity,
    friendObj: UserEntity,
    onBack: () -> Unit
) {
    val privateMessages by viewModel.privateMessages.collectAsState()
    val lazyListState = rememberLazyListState()

    val roomId = remember(currentUser.uid, friendObj.uid) {
        listOf(currentUser.uid, friendObj.uid).sorted().joinToString("_")
    }

    LaunchedEffect(roomId) {
        viewModel.setActiveRoomId(roomId)
    }

    LaunchedEffect(privateMessages.size) {
        if (privateMessages.isNotEmpty()) {
            lazyListState.animateScrollToItem(privateMessages.size)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFFFDBCB), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val initial = friendObj.displayName.take(1).uppercase()
                            Text(initial, color = Color(0xFF2E1500), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Inbox: ${friendObj.displayName}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Private Message", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.setActiveRoomId(null)
                        onBack()
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.shadow(elevation = 1.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF7F9FF))
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE1E2E9), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "TODAY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF44474E),
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                items(privateMessages) { msg ->
                    val isMyMsg = msg.senderUid == currentUser.uid
                    PrivateMessageBubble(msg, isMyMsg)
                }
            }

            ChatInputRow { sentText ->
                viewModel.sendPrivateMessage(roomId, sentText)
            }
        }
    }
}

@Composable
fun PrivateMessageBubble(message: com.example.data.db.PrivateMessageEntity, isCurrentUser: Boolean) {
    val sdf = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val formattedTime = sdf.format(Date(message.createdAt))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isCurrentUser) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(0xFFD1E1FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val initial = message.senderName.take(1).uppercase()
                Text(initial, color = Color(0xFF001D4D), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start
        ) {
            Card(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isCurrentUser) 16.dp else 0.dp,
                    bottomEnd = if (isCurrentUser) 0.dp else 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrentUser) Color(0xFF005CBB) else Color.White
                ),
                border = if (!isCurrentUser) {
                    androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE1E2E9))
                } else {
                    null
                },
                modifier = Modifier
                    .widthIn(max = 270.dp)
                    .shadow(
                        elevation = if (isCurrentUser) 2.dp else 1.dp,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isCurrentUser) 16.dp else 0.dp,
                            bottomEnd = if (isCurrentUser) 0.dp else 16.dp
                        )
                    )
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = if (isCurrentUser) Color.White else Color(0xFF1B1B1F),
                        lineHeight = 20.sp
                    )
                }
            }

            Text(
                text = formattedTime,
                fontSize = 10.sp,
                color = Color(0xFF74777F),
                modifier = Modifier.padding(top = 2.dp, start = if (isCurrentUser) 0.dp else 4.dp, end = if (isCurrentUser) 4.dp else 0.dp)
            )
        }
    }
}
