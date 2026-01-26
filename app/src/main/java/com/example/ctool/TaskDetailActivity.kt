package com.example.ctool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.google.firebase.database.*

class TaskDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val taskId = intent.getStringExtra("TASK_ID") ?: ""
        setContent { MaterialTheme { DetailScreen(taskId) { finish() } } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(taskId: String, onBack: () -> Unit) {
    var comment by remember { mutableStateOf("") }
    val comments = remember { mutableStateListOf<Map<String, String>>() }
    var taskData by remember { mutableStateOf<Map<String, Any>?>(null) }

    val taskRef = FirebaseDatabase.getInstance().getReference("congviec").child(taskId)

    LaunchedEffect(Unit) {
        taskRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                taskData = snapshot.value as? Map<String, Any>
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        taskRef.child("comments").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                comments.clear()
                for (child in snapshot.children) {
                    val map = child.value as? Map<String, String> ?: continue
                    comments.add(map)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Chi tiết & Phản hồi") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) },
        bottomBar = {
            BottomAppBar(containerColor = Color.White) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = comment, onValueChange = { comment = it }, modifier = Modifier.weight(1f), placeholder = { Text("Viết bình luận...") })
                    IconButton(onClick = {
                        if (comment.isNotBlank()) {
                            taskRef.child("comments").push().setValue(mapOf("user" to "User", "content" to comment))
                            comment = ""
                        }
                    }) { Icon(Icons.Default.Send, null, tint = Color(0xFF00BCD4)) }
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(Color(0xFFF5F5F5))) {
            Card(Modifier.padding(10.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(taskData?.get("title")?.toString() ?: "Đang tải...", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5C6BC0))
                    Spacer(Modifier.height(8.dp))
                    Text("Nội dung: ${taskData?.get("detail") ?: ""}")
                    Text("Người làm: ${taskData?.get("assignee") ?: ""}", fontWeight = FontWeight.Bold)
                    Text("Deadline: ${taskData?.get("deadline") ?: ""}", color = Color.Red)
                }
            }

            Text("  Bình luận:", fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))

            LazyColumn {
                items(comments) { c ->
                    Card(Modifier.padding(horizontal = 10.dp, vertical = 4.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(Modifier.padding(10.dp)) {
                            Text(c["user"] ?: "User", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(c["content"] ?: "")
                        }
                    }
                }
            }
        }
    }
}