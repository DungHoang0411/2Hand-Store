package com.example.ctool

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProductDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val productId = intent.getStringExtra("PRODUCT_ID") ?: ""

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    ProductDetailScreen(productId, onBack = { finish() })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(productId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val primaryOrange = Color(0xFFFF7A00)

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseDatabase.getInstance()

    var product by remember { mutableStateOf<Map<String, Any>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var buyerName by remember { mutableStateOf("Người mua") }

    // 1. Tải dữ liệu sản phẩm
    LaunchedEffect(productId) {
        if (productId.isNotEmpty()) {
            db.getReference("market_products").child(productId)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        product = snapshot.value as? Map<String, Any>
                        isLoading = false
                    }
                    override fun onCancelled(error: DatabaseError) { isLoading = false }
                })
        }
    }

    // 2. Tải tên người mua hiện tại để làm hóa đơn
    LaunchedEffect(auth.currentUser?.uid) {
        auth.currentUser?.uid?.let { uid ->
            db.getReference("Users").child(uid).child("fullName").get().addOnSuccessListener {
                buyerName = it.value?.toString() ?: "Người mua"
            }
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = primaryOrange)
        }
        return
    }

    if (product == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Không tìm thấy thông tin sản phẩm", color = Color.Gray)
        }
        return
    }

    val productName = product!!["content"]?.toString() ?: ""
    val price = product!!["price"]?.toString() ?: "0"
    val description = product!!["description"]?.toString() ?: ""
    val category = product!!["category"]?.toString() ?: ""
    val author = product!!["author"]?.toString() ?: ""
    val sellerId = product!!["sellerId"]?.toString() ?: ""
    val imageUrl = product!!["imageUrl"]?.toString() ?: ""
    val imageBase64 = product!!["imageBase64"]?.toString() ?: ""

    val decodedBitmap = remember(imageBase64) {
        if (imageBase64.isNotEmpty()) {
            try {
                val imageBytes = Base64.decode(imageBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                bitmap?.asImageBitmap()
            } catch (e: Exception) { null }
        } else null
    }

    val formattedPrice = try {
        val priceInt = price.replace(Regex("[^0-9]"), "").toLong()
        String.format("%,d", priceInt).replace(",", ".") + "đ"
    } catch (e: Exception) { "${price}đ" }

    Scaffold(
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp).navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Nút Nhắn tin
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(context, ChatActivity::class.java)
                            intent.putExtra("RECEIVER_NAME", author)
                            intent.putExtra("PRODUCT_ID", productId)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryOrange),
                        border = androidx.compose.foundation.BorderStroke(1.dp, primaryOrange)
                    ) {
                        Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    }

                    // Nút Gọi điện
                    OutlinedButton(
                        onClick = { Toast.makeText(context, "Đang gọi cho $author...", Toast.LENGTH_SHORT).show() },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryOrange),
                        border = androidx.compose.foundation.BorderStroke(1.dp, primaryOrange)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                    }

                    // NÚT MUA HÀNG (MỚI THÊM)
                    Button(
                        onClick = {
                            val currentUserId = auth.currentUser?.uid ?: ""
                            if (currentUserId == sellerId) {
                                Toast.makeText(context, "Bạn không thể tự mua đồ mình bán!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            // Tạo gói dữ liệu đơn hàng mẫu
                            val orderData = mapOf(
                                "productId" to productId,
                                "productName" to productName,
                                "price" to price,
                                "buyerId" to currentUserId,
                                "buyerName" to buyerName,
                                "sellerId" to sellerId,
                                "sellerName" to author,
                                "timestamp" to com.google.firebase.database.ServerValue.TIMESTAMP
                            )

                            // Đẩy lên nhánh orders chung trên Database
                            db.getReference("orders").push().setValue(orderData)
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Đặt mua thành công!", Toast.LENGTH_LONG).show()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(context, "Lỗi đặt mua: ${it.message}", Toast.LENGTH_SHORT).show()
                                }
                        },
                        modifier = Modifier.weight(1.8f).height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mua ngay", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState())) {
            Box(modifier = Modifier.fillMaxWidth().height(350.dp).background(Color(0xFFF8F9FA))) {
                if (decodedBitmap != null) {
                    Image(bitmap = decodedBitmap, contentDescription = "Ảnh sản phẩm", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else if (imageUrl.isNotEmpty()) {
                    AsyncImage(model = imageUrl, contentDescription = "Ảnh sản phẩm", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Outlined.Image, null, tint = Color.LightGray, modifier = Modifier.align(Alignment.Center).size(64.dp))
                }
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.9f), modifier = Modifier.padding(16.dp).statusBarsPadding().size(40.dp).align(Alignment.TopStart)) {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = Color.Black) }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(formattedPrice, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = primaryOrange)
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFFEEEEEE)) {
                        Text(category, fontSize = 12.sp, color = Color.DarkGray, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(productName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black, lineHeight = 28.sp)
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color(0xFFFFDAB9), modifier = Modifier.size(52.dp)) {
                        Icon(Icons.Default.Person, null, tint = primaryOrange, modifier = Modifier.padding(12.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Người bán", fontSize = 13.sp, color = Color.Gray)
                        Text(author, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                Text("Mô tả chi tiết", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Spacer(Modifier.height(12.dp))
                Text(description, fontSize = 15.sp, color = Color.DarkGray, lineHeight = 22.sp)
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}