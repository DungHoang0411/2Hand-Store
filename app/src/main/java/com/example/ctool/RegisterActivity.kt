package com.example.ctool

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // Ép dùng nền trắng đồng bộ với MainActivity
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    RegisterScreen { finish() }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseDatabase.getInstance().getReference("Users")
    val context = LocalContext.current

    // Màu cam chủ đạo đồng bộ
    val primaryOrange = Color(0xFFFF7A00)

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {

        // 1. VẼ MẢNG MÀU GRADIENT GÓC TRÊN BÊN PHẢI (ĐỒNG BỘ VỚI TRANG ĐĂNG NHẬP)
        Canvas(modifier = Modifier.fillMaxWidth().height(300.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFDAB9).copy(alpha = 0.6f), Color.Transparent),
                    center = Offset(size.width, 0f),
                    radius = size.width * 0.8f
                ),
                center = Offset(size.width, 0f),
                radius = size.width * 0.8f
            )
        }

        // Tích hợp cuộn màn hình (verticalScroll) đề phòng bàn phím đẩy lên khi nhập nhiều ô
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // 2. HEADER: TIÊU ĐỀ & ĐIỀU HƯỚNG QUAY LẠI
            Text(
                text = "Đăng ký",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )

            Row(
                modifier = Modifier.padding(top = 8.dp, bottom = 40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Đã có tài khoản? ", color = Color.Gray, fontSize = 14.sp)
                Text(
                    text = "Đăng nhập",
                    color = primaryOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onBack() }
                )
            }

            // 3. KHU VỰC NHẬP LIỆU PHONG CÁCH THƯƠNG MẠI (BO TRÒN VIÊN THUỐC)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Họ tên khách hàng", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                singleLine = true,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = primaryOrange,
                    unfocusedBorderColor = Color(0xFFEEEEEE),
                    containerColor = Color.Transparent,
                    cursorColor = primaryOrange
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                placeholder = { Text("Số điện thoại", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                singleLine = true,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = primaryOrange,
                    unfocusedBorderColor = Color(0xFFEEEEEE),
                    containerColor = Color.Transparent,
                    cursorColor = primaryOrange
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Email", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                singleLine = true,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = primaryOrange,
                    unfocusedBorderColor = Color(0xFFEEEEEE),
                    containerColor = Color.Transparent,
                    cursorColor = primaryOrange
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Mật khẩu", color = Color.LightGray) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                singleLine = true,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = primaryOrange,
                    unfocusedBorderColor = Color(0xFFEEEEEE),
                    containerColor = Color.Transparent,
                    cursorColor = primaryOrange
                )
            )

            Spacer(modifier = Modifier.height(40.dp))

            // 4. NÚT TẠO TÀI KHOẢN KHÁCH HÀNG
            Button(
                onClick = {
                    if (email.isNotEmpty() && password.isNotEmpty() && name.isNotEmpty() && phone.isNotEmpty()) {
                        isLoading = true
                        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                            isLoading = false
                            if (task.isSuccessful) {
                                val uid = auth.currentUser?.uid
                                // Lưu thông tin chuẩn định dạng khách hàng (customer/phone)
                                uid?.let {
                                    db.child(it).setValue(
                                        mapOf(
                                            "fullName" to name,
                                            "phone" to phone,
                                            "role" to "customer"
                                        )
                                    ).addOnSuccessListener {
                                        Toast.makeText(context, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                                        onBack() // Quay về màn hình đăng nhập
                                    }
                                }
                            } else {
                                Toast.makeText(context, "Đăng ký thất bại: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                shape = RoundedCornerShape(50)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Tạo tài khoản", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}