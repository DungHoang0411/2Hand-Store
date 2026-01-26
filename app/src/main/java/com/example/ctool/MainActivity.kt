package com.example.ctool

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LoginScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen() {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    // State quản lý dữ liệu nhập vào
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    // --- CẤU HÌNH MÀU SẮC ---
    val cyanColor = Color(0xFF00BCD4) // Màu nút Sign In
    val pinkColor = Color(0xFFE91E63) // Màu nút Đăng ký nhanh
    val blackText = Color.Black

    // Tự động chuyển trang nếu đã đăng nhập trước đó
    LaunchedEffect(Unit) {
        if (auth.currentUser != null) {
            context.startActivity(Intent(context, HomeActivity::class.java))
            (context as? ComponentActivity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 30.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- PHẦN LOGO ---
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .border(width = 4.dp, brush = Brush.linearGradient(listOf(cyanColor, pinkColor)), shape = CircleShape)
                    .padding(15.dp),
                contentAlignment = Alignment.Center
            ) {
                // Hãy đảm bảo bạn đã có file ảnh 'logo.png' trong thư mục res/drawable
                // Nếu chưa có, code sẽ báo đỏ ở chữ R.drawable.logo
                Image(
                    painter = painterResource(id = R.drawable.ctool),
                    contentDescription = "App Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

            // --- Ô NHẬP EMAIL ---
            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Username / Email", color = Color.Gray) },
                textStyle = TextStyle(color = blackText, fontSize = 16.sp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = cyanColor,
                    unfocusedIndicatorColor = Color.LightGray,
                    cursorColor = cyanColor
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            // --- Ô NHẬP PASSWORD ---
            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password", color = Color.Gray) },
                textStyle = TextStyle(color = blackText, fontSize = 16.sp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = null, tint = Color.Gray)
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = cyanColor,
                    unfocusedIndicatorColor = Color.LightGray,
                    cursorColor = cyanColor
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(40.dp))

            // --- NÚT SIGN IN (MÀU XANH) ---
            if (isLoading) {
                CircularProgressIndicator(color = cyanColor)
            } else {
                Button(
                    onClick = {
                        if (email.isNotBlank() && password.isNotBlank()) {
                            isLoading = true
                            auth.signInWithEmailAndPassword(email.trim(), password.trim())
                                .addOnCompleteListener { task ->
                                    isLoading = false
                                    if (task.isSuccessful) {
                                        Toast.makeText(context, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                                        context.startActivity(Intent(context, HomeActivity::class.java))
                                        (context as? ComponentActivity)?.finish()
                                    } else {
                                        Toast.makeText(context, "Lỗi: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        } else {
                            Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                        .shadow(elevation = 6.dp, shape = RoundedCornerShape(50)),
                    colors = ButtonDefaults.buttonColors(containerColor = cyanColor),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Sign In", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- NÚT ĐĂNG KÝ NHANH (MÀU HỒNG - MỚI THÊM) ---
            Button(
                onClick = {
                    // Chuyển sang màn hình Đăng ký
                    context.startActivity(Intent(context, RegisterActivity::class.java))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp) // Kích thước bằng nút Sign In
                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(50)),
                colors = ButtonDefaults.buttonColors(containerColor = pinkColor), // Màu hồng nổi bật
                shape = RoundedCornerShape(50)
            ) {
                Text("Đăng ký nhanh", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // --- ICON THÔNG TIN (GÓC DƯỚI) ---
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
                .size(24.dp)
        )
    }
}