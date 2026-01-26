package com.example.ctool

import android.app.ActivityOptions
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var selectedTab by remember { mutableIntStateOf(0) }
            val context = LocalContext.current

            // Cấu hình màu nền: Trang cá nhân (Tab 2) là Trắng, các trang khác Xám nhạt
            val backgroundColor = if(selectedTab == 2) Color.White else Color(0xFFF0F2F5)

            MaterialTheme {
                Scaffold(
                    containerColor = backgroundColor,
                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = selectedTab == 0, onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text("Diễn đàn") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF673AB7),
                                    unselectedIconColor = Color.Gray
                                )
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1, onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.Assignment, null) },
                                label = { Text("Giao việc") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF00BCD4),
                                    unselectedIconColor = Color.Gray
                                )
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2, onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Default.Person, null) },
                                label = { Text("Cá nhân") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black, // Icon đen khi chọn
                                    unselectedIconColor = Color.Gray
                                )
                            )
                        }
                    },
                    floatingActionButton = {
                        if (selectedTab == 1) {
                            FloatingActionButton(
                                onClick = {
                                    val intent = Intent(context, AddTaskActivity::class.java)
                                    context.startActivity(intent)
                                },
                                containerColor = Color(0xFF00BCD4), contentColor = Color.White
                            ) { Icon(Icons.Default.Add, null) }
                        } else if (selectedTab == 0) {
                            FloatingActionButton(
                                onClick = { context.startActivity(Intent(context, CreatePostActivity::class.java)) },
                                containerColor = Color(0xFF673AB7), contentColor = Color.White
                            ) { Icon(Icons.Default.Edit, null) }
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                        when (selectedTab) {
                            0 -> ForumTab(onAddPost = { context.startActivity(Intent(context, CreatePostActivity::class.java)) })
                            1 -> TaskListView()
                            2 -> ProfileScreenLight(onLogout = {
                                context.startActivity(Intent(context, MainActivity::class.java))
                                finish()
                            })
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. DIỄN ĐÀN (FORUM - FACEBOOK STYLE)
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumTab(onAddPost: () -> Unit) {
    val posts = remember { mutableStateListOf<Pair<String, Map<String, Any>>>() }
    var showCommentSheet by remember { mutableStateOf(false) }
    var selectedPostId by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(Unit) {
        FirebaseDatabase.getInstance().getReference("forum_posts").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                posts.clear()
                for (child in snapshot.children) {
                    val data = child.value as? Map<String, Any> ?: continue
                    posts.add(0, child.key!! to data)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Column(Modifier.fillMaxSize()) {
        // Header
        Row(Modifier.fillMaxWidth().background(Color.White).padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("CTOOL SOCIAL", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF673AB7))
            Icon(Icons.Default.Notifications, null, tint = Color.Gray)
        }

        LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
            // Story
            item {
                LazyRow(
                    modifier = Modifier.background(Color.White).padding(vertical = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { StoryItem("Tin của bạn", isMe = true) }
                    items(5) { i -> StoryItem("Người dùng ${i + 1}") }
                }
                Spacer(Modifier.height(10.dp))
            }
            // Quick Post
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).clickable { onAddPost() },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.LightGray) {
                            Icon(Icons.Default.Person, null, Modifier.padding(8.dp), tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("Bạn đang nghĩ gì?", color = Color.Gray, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.Image, null, tint = Color(0xFF4CAF50))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            // Posts Feed
            items(posts) { (id, data) ->
                PostItem(id, data) { selectedPostId = id; showCommentSheet = true }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    if (showCommentSheet) {
        ModalBottomSheet(onDismissRequest = { showCommentSheet = false }, sheetState = sheetState, containerColor = Color.White) {
            CommentSection(selectedPostId)
        }
    }
}

@Composable
fun PostItem(postId: String, post: Map<String, Any>, onCommentClick: () -> Unit) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val likes = post["likes"] as? Map<String, Boolean> ?: emptyMap()
    val isLiked = likes.containsKey(currentUserId)
    val likeCount = likes.size
    val dbRef = FirebaseDatabase.getInstance().getReference("forum_posts/$postId/likes")

    val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    val timestamp = post["timestamp"] as? Long ?: 0L
    val time = if (timestamp > 0) dateFormat.format(Date(timestamp)) else "Vừa xong"

    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(1.dp)) {
        Column {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color(0xFFEEEEEE)) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.padding(8.dp), tint = Color.Gray)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(post["author"].toString(), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(time, fontSize = 12.sp, color = Color.Gray)
                        Text(" • ", fontSize = 12.sp, color = Color.Gray)
                        Icon(Icons.Default.Public, null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    }
                }
                Icon(Icons.Default.MoreHoriz, null, tint = Color.Gray)
            }
            Text(post["content"].toString(), Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))

            // Like count
            if (likeCount > 0) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color(0xFF1877F2), modifier = Modifier.size(18.dp)) {
                        Icon(Icons.Default.ThumbUp, null, tint = Color.White, modifier = Modifier.padding(3.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Text("$likeCount", color = Color.Gray, fontSize = 13.sp)
                }
            }
            Divider(color = Color(0xFFF0F0F0))

            // Action Buttons
            Row(Modifier.padding(4.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                TextButton(onClick = { if (isLiked) dbRef.child(currentUserId).removeValue() else dbRef.child(currentUserId).setValue(true) }) {
                    Icon(if (isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp, null, tint = if (isLiked) Color(0xFF1877F2) else Color.Gray)
                    Spacer(Modifier.width(4.dp))
                    Text("Thích", color = if (isLiked) Color(0xFF1877F2) else Color.Gray, fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Normal)
                }
                TextButton(onClick = onCommentClick) {
                    Icon(Icons.Outlined.ChatBubbleOutline, null, tint = Color.Gray)
                    Spacer(Modifier.width(4.dp))
                    Text("Bình luận", color = Color.Gray)
                }
                TextButton(onClick = {}) {
                    Icon(Icons.Default.Share, null, tint = Color.Gray)
                    Spacer(Modifier.width(4.dp))
                    Text("Chia sẻ", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun CommentSection(postId: String) {
    var commentText by remember { mutableStateOf("") }
    val comments = remember { mutableStateListOf<Map<String, Any>>() }
    val dbRef = FirebaseDatabase.getInstance().getReference("forum_comments/$postId")
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "User"

    LaunchedEffect(postId) {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                comments.clear()
                for (child in snapshot.children) {
                    val data = child.value as? Map<String, Any> ?: continue
                    comments.add(data)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Column(Modifier.fillMaxHeight(0.8f).padding(16.dp)) {
        Text("Bình luận", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(10.dp))
        Divider()
        LazyColumn(Modifier.weight(1f).padding(vertical = 10.dp)) {
            items(comments) { comment ->
                Row(Modifier.padding(vertical = 8.dp)) {
                    Surface(modifier = Modifier.size(36.dp), shape = CircleShape, color = Color.LightGray) {
                        Icon(Icons.Default.Person, null, modifier = Modifier.padding(6.dp), tint = Color.White)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFF0F2F5)) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(comment["user"].toString(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(comment["content"].toString(), fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.imePadding()) {
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Viết bình luận...") },
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF0F0F0),
                    unfocusedContainerColor = Color(0xFFF0F0F0),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            IconButton(onClick = {
                if (commentText.isNotBlank()) {
                    dbRef.push().setValue(mapOf("user" to userEmail.substringBefore("@"), "content" to commentText))
                    commentText = ""
                }
            }) { Icon(Icons.Default.Send, null, tint = Color(0xFF00BCD4)) }
        }
    }
}

@Composable
fun StoryItem(name: String, isMe: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(65.dp)
                .border(2.dp, if (isMe) Color.LightGray else Color(0xFFFF9800), CircleShape)
                .padding(4.dp)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), shape = CircleShape, color = if (isMe) Color.Gray else Color.LightGray) {
                if(isMe) Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.padding(15.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(name, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

// ==========================================
// 2. PROFILE LIGHT MODE (NỀN TRẮNG)
// ==========================================

@Composable
fun ProfileScreenLight(onLogout: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    var fullName by remember { mutableStateOf("Loading...") }
    var mssv by remember { mutableStateOf("...") }

    // Lấy dữ liệu user
    LaunchedEffect(Unit) {
        user?.uid?.let { uid ->
            FirebaseDatabase.getInstance().getReference("Users").child(uid).get().addOnSuccessListener {
                fullName = it.child("fullName").value?.toString() ?: "User"
                mssv = it.child("mssv").value?.toString() ?: "..."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // Nền Trắng
            .padding(16.dp)
    ) {
        // --- HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(modifier = Modifier.size(80.dp), shape = CircleShape, color = Color(0xFFEEEEEE)) {
                Icon(Icons.Default.Person, null, tint = Color.Gray, modifier = Modifier.padding(16.dp))
            }
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                ProfileStatItemLight("15", "Bài viết")
                ProfileStatItemLight("125", "Follower")
                ProfileStatItemLight("150", "Following")
            }
        }

        Spacer(Modifier.height(12.dp))

        // --- NAME & BIO ---
        Text(fullName, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("MSSV: $mssv", color = Color.DarkGray, fontSize = 14.sp)
        Text("Sinh viên năng động - CTOOL App", color = Color.Gray, fontSize = 14.sp)

        Spacer(Modifier.height(16.dp))

        // --- BUTTONS ---
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) { Text("Chỉnh sửa hồ sơ", color = Color.Black, fontSize = 13.sp) }

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) { Text("Chia sẻ hồ sơ", color = Color.Black, fontSize = 13.sp) }

            Button(
                onClick = { auth.signOut(); onLogout() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0F0F0)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.width(40.dp).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) { Icon(Icons.Default.Logout, null, tint = Color.Red, modifier = Modifier.size(16.dp)) }
        }

        Spacer(Modifier.height(20.dp))

        // --- TABS ---
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.GridOn, null, tint = Color.Black)
                Spacer(Modifier.height(8.dp))
                Divider(color = Color.Black, thickness = 2.dp, modifier = Modifier.width(40.dp))
            }
            Icon(Icons.Outlined.List, null, tint = Color.Gray)
            Icon(Icons.Outlined.FavoriteBorder, null, tint = Color.Gray)
            Icon(Icons.Outlined.Lock, null, tint = Color.Gray)
        }
        Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)

        // --- GRID CONTENT ---
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxSize().padding(top = 2.dp)
        ) {
            items(15) {
                Box(
                    modifier = Modifier.aspectRatio(0.8f).background(Color(0xFFEEEEEE))
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.BottomStart).padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.PlayArrow, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(text = "${Random.nextInt(100, 999)}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStatItemLight(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color.Gray, fontSize = 12.sp)
    }
}

// ==========================================
// 3. TASK LIST VIEW (GIỮ NGUYÊN)
// ==========================================
@Composable
fun TaskListView() {
    val context = LocalContext.current
    val tasks = remember { mutableStateListOf<Map<String, Any>>() }
    LaunchedEffect(Unit) {
        FirebaseDatabase.getInstance().getReference("congviec").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                tasks.clear()
                for (child in snapshot.children) {
                    val data = child.value as? Map<String, Any> ?: continue
                    val fullData = data.toMutableMap(); fullData["id"] = child.key ?: ""
                    tasks.add(0, fullData)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(tasks) { task ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().clickable {
                    val intent = Intent(context, TaskDetailActivity::class.java).apply { putExtra("TASK_ID", task["id"].toString()) }
                    context.startActivity(intent)
                }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(task["title"].toString(), fontWeight = FontWeight.Bold, color = Color(0xFF5C6BC0))
                    Text("Người làm: ${task["assignee"]}", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}