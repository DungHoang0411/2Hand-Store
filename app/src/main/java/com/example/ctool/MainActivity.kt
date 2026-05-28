package com.example.ctool

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        setContent {
            MaterialTheme {
                // Ép dùng nền trắng bất kể máy đang ở chế độ Dark/Light mode
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    LoginScreen(
                        onNavigateToHome = {
                            startActivity(Intent(this, HomeActivity::class.java))
                            finish()
                        },
                        onNavigateToRegister = {
                            startActivity(Intent(this, RegisterActivity::class.java))
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onNavigateToHome: () -> Unit, onNavigateToRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current

    // Mã màu chủ đạo từ ảnh mẫu (Cam sáng)
    val primaryOrange = Color(0xFFFF7A00)

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {

        // 1. VẼ MẢNG MÀU GRADIENT GÓC TRÊN BÊN PHẢI (Y HỆT ẢNH MẪU)
        Canvas(modifier = Modifier.fillMaxWidth().height(300.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFDAB9).copy(alpha = 0.6f), Color.Transparent),
                    center = Offset(size.width, 0f), // Tâm ở góc trên cùng bên phải
                    radius = size.width * 0.8f
                ),
                center = Offset(size.width, 0f),
                radius = size.width * 0.8f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(100.dp))

            // 2. HEADER: TIÊU ĐỀ & ĐĂNG KÝ
            Text(
                text = "Đăng nhập",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )

            Row(
                modifier = Modifier.padding(top = 8.dp, bottom = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Chưa có tài khoản? ", color = Color.Gray, fontSize = 14.sp)
                Text(
                    text = "Đăng ký",
                    color = primaryOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onNavigateToRegister() }
                )
            }

            // 3. KHU VỰC NHẬP LIỆU (BO TRÒN MỀM MẠI)
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Email / Số điện thoại", color = Color.LightGray) }, // Dùng placeholder như ảnh mẫu
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50), // Bo tròn toàn phần (viên thuốc)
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

            // QUÊN MẬT KHẨU (Lệch trái như ảnh mẫu)
            Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 12.dp, bottom = 32.dp)) {
                Text(
                    text = "Quên mật khẩu?",
                    color = primaryOrange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.CenterStart).clickable { /* Xử lý quên MK */ }
                )
            }

            // 4. NÚT ĐĂNG NHẬP
            Button(
                onClick = {
                    if (email.isNotEmpty() && password.isNotEmpty()) {
                        isLoading = true
                        auth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener { task ->
                                isLoading = false
                                if (task.isSuccessful) {
                                    onNavigateToHome()
                                } else {
                                    Toast.makeText(context, "Đăng nhập thất bại!", Toast.LENGTH_SHORT).show()
                                }
                            }
                    } else {
                        Toast.makeText(context, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                shape = RoundedCornerShape(50) // Bo tròn như ảnh mẫu
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Đăng nhập", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // 5. KHU VỰC MẠNG XÃ HỘI (Footer giống bản thiết kế)
            Text(
                text = "hoặc đăng nhập bằng mạng xã hội",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Icon giả lập Google
                SocialIconPlaceHolder(icon = Icons.Default.Email)
                // Icon giả lập Apple/Facebook
                SocialIconPlaceHolder(icon = Icons.Default.Lock)
            }
        }
    }
}

// Hàm hỗ trợ vẽ nút bấm mạng xã hội
@Composable
fun SocialIconPlaceHolder(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        modifier = Modifier.size(48.dp).clickable { },
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 2.dp // Tạo độ nổi nhẹ
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(24.dp))
        }
    }
}