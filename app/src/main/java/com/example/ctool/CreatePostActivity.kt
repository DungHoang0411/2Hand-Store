package com.example.ctool

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CreatePostActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { CreatePostScreen { finish() } } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(onBack: () -> Unit) {
    var content by remember { mutableStateOf("") }
    val user = FirebaseAuth.getInstance().currentUser
    var userName by remember { mutableStateOf("User") }

    // Lấy tên người dùng (giả lập hoặc từ DB)
    LaunchedEffect(Unit) {
        // Code lấy tên user từ Firebase nếu cần
        userName = user?.email?.substringBefore("@") ?: "User"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tạo bài viết", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, null) } },
                actions = {
                    TextButton(onClick = {
                        if (content.isNotEmpty()) {
                            val postId = System.currentTimeMillis().toString()
                            val postData = mapOf(
                                "content" to content,
                                "author" to userName,
                                "timestamp" to System.currentTimeMillis(),
                                "likes" to 0
                            )
                            FirebaseDatabase.getInstance().getReference("forum_posts").child(postId).setValue(postData)
                            onBack()
                        }
                    }) {
                        Text("ĐĂNG", fontWeight = FontWeight.Bold, color = Color(0xFF673AB7), fontSize = 16.sp)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
        ) {
            // Thông tin User
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(50.dp), shape = CircleShape, color = Color.LightGray) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.padding(10.dp), tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(userName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFFEEEEEE),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Công khai", fontSize = 12.sp, color = Color.Gray)
                            Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Ô nhập nội dung
            TextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("Bạn đang nghĩ gì?", fontSize = 18.sp, color = Color.Gray) },
                modifier = Modifier.fillMaxWidth().weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // Khu vực thêm ảnh giả lập (Box xám)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
                    .clickable { /* Mở thư viện ảnh */ },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddPhotoAlternate, null, modifier = Modifier.size(40.dp), tint = Color.Gray)
                    Text("Thêm ảnh hoặc video", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Các tùy chọn bên dưới (Giống ảnh mẫu)
            OptionRow(Icons.Default.Image, "Ảnh / Video", Color(0xFF4CAF50))
            OptionRow(Icons.Default.PersonAdd, "Gắn thẻ bạn bè", Color(0xFF2196F3))
            OptionRow(Icons.Default.Place, "Thêm vị trí", Color(0xFFF44336))
            OptionRow(Icons.Default.EmojiEmotions, "Cảm xúc / Hoạt động", Color(0xFFFFC107))
        }
    }
}

@Composable
fun OptionRow(icon: ImageVector, text: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clickable { },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}