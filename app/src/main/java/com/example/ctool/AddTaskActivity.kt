package com.example.ctool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddTaskActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AddTaskScreen { finish() } } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Trung bình") }
    var deadline by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }

    var assignee by remember { mutableStateOf("") }
    var recipientDept by remember { mutableStateOf("") }
    var coDept by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Giao việc mới", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF673AB7)),
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.Close, null, tint = Color.White) } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).background(Color(0xFFF5F5F5))) {

            // --- SECTION 1: NỘI DUNG (MÀU XANH DƯƠNG) ---
            Card(Modifier.padding(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
                Column {
                    Box(Modifier.fillMaxWidth().background(Color(0xFF2196F3)).padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Description, null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Thông tin, nội dung công việc", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(Modifier.padding(16.dp)) {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tiêu đề *") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("Nội dung chi tiết") }, modifier = Modifier.fillMaxWidth().height(100.dp))
                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = "Dự án CMobile", onValueChange = {}, label = { Text("Bộ phận") }, readOnly = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = currentDate, onValueChange = {}, label = { Text("Ngày yêu cầu") }, readOnly = true, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = priority, onValueChange = { priority = it }, label = { Text("Mức độ ưu tiên") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Deadline") }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // --- SECTION 2: TIẾP NHẬN (MÀU XANH LÁ) ---
            Card(Modifier.padding(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
                Column {
                    Box(Modifier.fillMaxWidth().background(Color(0xFF4CAF50)).padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Thông tin tiếp nhận và xử lý", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(Modifier.padding(16.dp)) {
                        OutlinedTextField(value = recipientDept, onValueChange = { recipientDept = it }, label = { Text("Bộ phận tiếp nhận") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = assignee, onValueChange = { assignee = it }, label = { Text("Người tiếp nhận (thực hiện) *") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = coDept, onValueChange = { coDept = it }, label = { Text("Bộ phận phối hợp") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Ghi chú chung") }, modifier = Modifier.fillMaxWidth().height(80.dp))
                    }
                }
            }

            Button(
                onClick = {
                    val requestCode = "CV-${System.currentTimeMillis() % 10000}"
                    val data = mapOf(
                        "title" to title, "detail" to detail, "priority" to priority, "deadline" to deadline, "link" to link,
                        "recipientDept" to recipientDept, "assignee" to assignee, "coDept" to coDept, "note" to note,
                        "requestCode" to requestCode, "progress" to 0, "createDate" to currentDate
                    )
                    FirebaseDatabase.getInstance().getReference("congviec").push().setValue(data)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text("LƯU LẠI", fontWeight = FontWeight.Bold)
            }
        }
    }
}