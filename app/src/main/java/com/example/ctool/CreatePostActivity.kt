package com.example.ctool

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import java.io.ByteArrayOutputStream

class CreatePostActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    AddProductScreen(onBack = { finish() })
                }
            }
        }
    }
}

// Hàm nén ảnh và chuyển đổi sang dạng Chuỗi văn bản (Base64) an toàn
fun uriToBase64(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream)

        // Nén ảnh xuống kích thước tối đa 800x800 để Database không bị phình to
        val maxWidth = 800
        val maxHeight = 800
        val ratio = Math.min(maxWidth.toFloat() / originalBitmap.width, maxHeight.toFloat() / originalBitmap.height)
        val width = Math.round(ratio * originalBitmap.width)
        val height = Math.round(ratio * originalBitmap.height)

        val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, false)

        val outputStream = ByteArrayOutputStream()
        // Giảm chất lượng ảnh xuống 70% để tối ưu dung lượng text
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        val byteArray = outputStream.toByteArray()

        Base64.encodeToString(byteArray, Base64.DEFAULT)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(onBack: () -> Unit) {
    var productName by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val categories = listOf("Công nghệ", "Sách vở", "Thời trang", "Phương tiện")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseDatabase.getInstance()
    val context = LocalContext.current
    val primaryOrange = Color(0xFFFF7A00)

    // Trình chọn ảnh từ thư viện
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> imageUri = uri }

    // Tải tên tác giả (người bán)
    var authorName by remember { mutableStateOf("Khách hàng") }
    LaunchedEffect(Unit) {
        auth.currentUser?.uid?.let { uid ->
            db.getReference("Users").child(uid).child("fullName").get().addOnSuccessListener {
                authorName = it.value?.toString() ?: "Khách hàng"
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Surface(color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = Color.Black) }
                Text("Đăng bán sản phẩm", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(start = 8.dp))
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {

            // Khung chọn hình ảnh
            Box(
                modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFF8F9FA)).clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = "Ảnh sản phẩm", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = primaryOrange, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Chạm để thêm hình ảnh", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Tên sản phẩm", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = productName, onValueChange = { productName = it }, placeholder = { Text("VD: Xe máy Honda Wave RSX...") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true, colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = primaryOrange, unfocusedBorderColor = Color(0xFFEEEEEE)))

            Spacer(modifier = Modifier.height(16.dp))
            Text("Loại sản phẩm", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(value = selectedCategory, onValueChange = {}, readOnly = true, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp), colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = primaryOrange, unfocusedBorderColor = Color(0xFFEEEEEE), focusedTrailingIconColor = primaryOrange))
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(Color.White)) {
                    categories.forEach { category -> DropdownMenuItem(text = { Text(category) }, onClick = { selectedCategory = category; expanded = false }) }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Mức giá (VNĐ)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = price, onValueChange = { price = it }, placeholder = { Text("VD: 12500000") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = primaryOrange, unfocusedBorderColor = Color(0xFFEEEEEE)))

            Spacer(modifier = Modifier.height(16.dp))
            Text("Mô tả chi tiết", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, placeholder = { Text("Mô tả tình trạng đồ của bạn...") }, modifier = Modifier.fillMaxWidth().height(120.dp), shape = RoundedCornerShape(12.dp), colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = primaryOrange, unfocusedBorderColor = Color(0xFFEEEEEE)))

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (productName.isNotEmpty() && price.isNotEmpty() && imageUri != null) {
                        isLoading = true

                        // Mã hóa ảnh sang dạng chữ
                        val base64Image = uriToBase64(context, imageUri!!)

                        if (base64Image != null) {
                            // TẠO GÓI DỮ LIỆU ĐĂNG BÁN (CÓ KÈM ID NGƯỜI BÁN)
                            val productData = mapOf(
                                "content" to productName,
                                "price" to price,
                                "description" to description,
                                "category" to selectedCategory,
                                "author" to authorName,
                                "sellerId" to (auth.currentUser?.uid ?: ""), // CHÚT CHỐT: LƯU LẠI UID NGƯỜI BÁN
                                "imageBase64" to base64Image,
                                "timestamp" to ServerValue.TIMESTAMP
                            )

                            db.getReference("market_products").push().setValue(productData).addOnCompleteListener { task ->
                                isLoading = false
                                if (task.isSuccessful) {
                                    Toast.makeText(context, "Đăng bán thành công!", Toast.LENGTH_SHORT).show()
                                    onBack()
                                } else {
                                    Toast.makeText(context, "Lỗi: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            isLoading = false
                            Toast.makeText(context, "Lỗi mã hóa ảnh!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Vui lòng nhập Tên, Giá và CHỌN ẢNH!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                shape = RoundedCornerShape(50)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("ĐĂNG BÁN", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}