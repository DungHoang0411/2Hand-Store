package com.example.ctool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ChatActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Nhận thông tin từ màn hình Chi tiết sản phẩm truyền sang
        val receiverName = intent.getStringExtra("RECEIVER_NAME") ?: "Khách hàng"
        val productId = intent.getStringExtra("PRODUCT_ID") ?: ""

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    ChatScreen(receiverName, productId, onBack = { finish() })
                }
            }
        }
    }
}

// Cấu trúc dữ liệu của 1 tin nhắn
data class ChatMessage(
    val text: String = "",
    val senderId: String = "",
    val timestamp: Long = 0L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(receiverName: String, productId: String, onBack: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseDatabase.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""
    val primaryOrange = Color(0xFFFF7A00)

    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }

    // Tạo phòng chat dựa trên ID của sản phẩm
    val chatRoomRef = db.getReference("chats/product_$productId")

    // Lắng nghe tin nhắn mới liên tục (Realtime)
    LaunchedEffect(productId) {
        chatRoomRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                messages.clear()
                for (child in snapshot.children) {
                    val msg = child.getValue(ChatMessage::class.java)
                    if (msg != null) messages.add(msg)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // --- HEADER CHAT ---
        Surface(color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(8.dp).statusBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại") }
                Spacer(Modifier.width(8.dp))
                Text(receiverName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        // --- KHU VỰC BONG BÓNG TIN NHẮN ---
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
        ) {
            item { Spacer(Modifier.height(16.dp)) }
            items(messages) { msg ->
                val isMe = msg.senderId == currentUserId
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMe) 16.dp else 4.dp,
                            bottomEnd = if (isMe) 4.dp else 16.dp
                        ),
                        color = if (isMe) primaryOrange else Color(0xFFF0F0F0)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (isMe) Color.White else Color.Black,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            fontSize = 15.sp
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }

        // --- THANH NHẬP TIN NHẮN ---
        Surface(color = Color.White, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Nhập tin nhắn...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = primaryOrange,
                        unfocusedBorderColor = Color(0xFFEEEEEE)
                    )
                )
                Spacer(Modifier.width(12.dp))

                // Nút Gửi
                Surface(
                    shape = CircleShape,
                    color = primaryOrange,
                    modifier = Modifier.size(52.dp).clickable {
                        if (messageText.isNotBlank()) {
                            val newMsg = ChatMessage(messageText, currentUserId, System.currentTimeMillis())
                            chatRoomRef.push().setValue(newMsg) // Đẩy tin nhắn lên mạng
                            messageText = "" // Xóa trắng ô nhập sau khi gửi
                        }
                    }
                ) {
                    Icon(Icons.Default.Send, null, tint = Color.White, modifier = Modifier.padding(14.dp))
                }
            }
        }
    }
}