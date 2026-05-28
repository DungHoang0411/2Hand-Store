package com.example.ctool

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var selectedTab by remember { mutableIntStateOf(0) }
            val context = LocalContext.current
            val primaryOrange = Color(0xFFFF7A00)
            val bgLight = Color(0xFFF8F9FA)

            MaterialTheme {
                Scaffold(
                    containerColor = bgLight,
                    bottomBar = {
                        NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                            NavigationBarItem(
                                selected = selectedTab == 0, onClick = { selectedTab = 0 },
                                icon = { Icon(if (selectedTab == 0) Icons.Default.Home else Icons.Outlined.Home, null) },
                                label = { Text("Trang chủ", fontSize = 11.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = primaryOrange, selectedTextColor = primaryOrange, indicatorColor = Color(0xFFFFDAB9).copy(alpha = 0.3f), unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray)
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1, onClick = { selectedTab = 1 },
                                icon = { Icon(if (selectedTab == 1) Icons.Default.Email else Icons.Outlined.Email, null) },
                                label = { Text("Tin nhắn", fontSize = 11.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = primaryOrange, selectedTextColor = primaryOrange, indicatorColor = Color(0xFFFFDAB9).copy(alpha = 0.3f), unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray)
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2, onClick = { selectedTab = 2 },
                                icon = { Icon(if (selectedTab == 2) Icons.Default.Person else Icons.Outlined.Person, null) },
                                label = { Text("Tài khoản", fontSize = 11.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = primaryOrange, selectedTextColor = primaryOrange, indicatorColor = Color(0xFFFFDAB9).copy(alpha = 0.3f), unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray)
                            )
                        }
                    },
                    floatingActionButton = {
                        if (selectedTab == 0) {
                            FloatingActionButton(
                                onClick = { context.startActivity(Intent(context, CreatePostActivity::class.java)) },
                                containerColor = primaryOrange, contentColor = Color.White, shape = CircleShape, elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
                            ) { Icon(Icons.Default.Add, null, modifier = Modifier.size(28.dp)) }
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                        when (selectedTab) {
                            0 -> MarketTabEcommerce()
                            1 -> MessageListView()
                            2 -> ProfileScreenEcommerce(onLogout = {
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

fun base64ToImageBitmap(base64String: String): androidx.compose.ui.graphics.ImageBitmap? {
    return try {
        val imageBytes = Base64.decode(base64String, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        bitmap.asImageBitmap()
    } catch (e: Exception) { null }
}

// ==========================================
// 1. TRANG CHỦ - 2Hand Store
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketTabEcommerce() {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tất cả") }
    val primaryOrange = Color(0xFFFF7A00)
    val products = remember { mutableStateListOf<Pair<String, Map<String, Any>>>() }

    LaunchedEffect(Unit) {
        FirebaseDatabase.getInstance().getReference("market_products").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                products.clear()
                for (child in snapshot.children) {
                    val data = child.value as? Map<String, Any> ?: continue
                    products.add(0, child.key!! to data)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    val filteredProducts = products.filter { item ->
        val productName = item.second["content"]?.toString() ?: ""
        val category = item.second["category"]?.toString() ?: ""
        val keyword = searchQuery.trim().lowercase(Locale.getDefault())

        val matchesCategory = selectedCategory == "Tất cả" || category == selectedCategory
        val matchesSearch = keyword.isBlank() || productName.lowercase(Locale.getDefault()).contains(keyword)

        matchesCategory && matchesSearch
    }

    Column(Modifier.fillMaxSize()) {
        Surface(color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        // THAY THẾ: Ctool market -> 2Hand Store
                        Text("2Hand Store", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = primaryOrange)
                    }
                    // THAY THẾ: Biểu tượng người dùng -> Logo thương hiệu đơn giản cho demo
                    Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(48.dp).border(2.dp, primaryOrange, CircleShape)) {
                        Icon(Icons.Default.Storefront, null, tint = primaryOrange, modifier = Modifier.padding(10.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm kiếm sản phẩm...", color = Color.Gray, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, contentDescription = "Xóa", tint = Color.Gray) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(50), singleLine = true,
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = primaryOrange, unfocusedBorderColor = Color(0xFFEEEEEE), containerColor = Color(0xFFF8F9FA))
                )
            }
        }

        LazyRow(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val categories = listOf("Tất cả", "Công nghệ", "Sách vở", "Thời trang", "Phương tiện")
            items(categories.size) { index ->
                val category = categories[index]
                val isSelected = category == selectedCategory
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) primaryOrange else Color.White,
                    border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)) else null,
                    modifier = Modifier.clickable { selectedCategory = category }.shadow(if (isSelected) 4.dp else 0.dp, RoundedCornerShape(50))
                ) {
                    Text(text = category, color = if (isSelected) Color.White else Color.DarkGray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Sản phẩm nổi bật", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text("Xem tất cả", fontSize = 13.sp, color = primaryOrange, fontWeight = FontWeight.Medium)
        }

        LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
            if (filteredProducts.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Inventory2, null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Không tìm thấy sản phẩm", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                items(filteredProducts.size) { index ->
                    val (id, data) = filteredProducts[index]
                    EcommerceProductCard(id, data, primaryOrange)
                }
            }
        }
    }
}

@Composable
fun EcommerceProductCard(productId: String, product: Map<String, Any>, primaryOrange: Color) {
    val context = LocalContext.current
    val productName = product["content"]?.toString()?.takeIf { it.isNotBlank() } ?: "Tên sản phẩm"
    val rawPrice = product["price"]?.toString() ?: "0"
    val description = product["description"]?.toString() ?: ""
    val imageBase64 = product["imageBase64"]?.toString() ?: ""

    val formattedPrice = try {
        val priceInt = rawPrice.replace(Regex("[^0-9]"), "").toLong()
        String.format("%,d", priceInt).replace(",", ".") + "đ"
    } catch (e: Exception) { "${rawPrice}đ" }

    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth().clickable {
        val intent = Intent(context, ProductDetailActivity::class.java)
        intent.putExtra("PRODUCT_ID", productId)
        context.startActivity(intent)
    }) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(Color(0xFFF3F4F6)), contentAlignment = Alignment.TopEnd) {
                if (imageBase64.isNotEmpty()) {
                    val imageBitmap = remember(imageBase64) { base64ToImageBitmap(imageBase64) }
                    if (imageBitmap != null) { Image(bitmap = imageBitmap, contentDescription = "Ảnh sản phẩm", contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                } else {
                    Icon(Icons.Outlined.Image, null, tint = Color.LightGray, modifier = Modifier.align(Alignment.Center).size(48.dp))
                }
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.9f), modifier = Modifier.padding(8.dp).size(28.dp).clickable { }) {
                    Icon(Icons.Outlined.FavoriteBorder, null, tint = Color.Gray, modifier = Modifier.padding(6.dp))
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(text = productName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (description.isNotBlank()) { Text(text = description, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp)) }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(formattedPrice, fontWeight = FontWeight.ExtraBold, color = primaryOrange, fontSize = 15.sp)
                    Surface(shape = RoundedCornerShape(8.dp), color = primaryOrange, modifier = Modifier.size(32.dp).clickable { }) {
                        Icon(Icons.Outlined.Email, null, tint = Color.White, modifier = Modifier.padding(6.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. TIN NHẮN (MESSAGE TAB)
// ==========================================
@Composable
fun MessageListView() {
    Column(Modifier.fillMaxSize()) {
        Surface(color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Text("Tin nhắn", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(16.dp))
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Hộp thư của bạn đang trống.", color = Color.Gray)
        }
    }
}

// ==========================================
// 3. TÀI KHOẢN (PROFILE DASHBOARD)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenEcommerce(onLogout: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseDatabase.getInstance()
    val uid = auth.currentUser?.uid ?: ""
    val context = LocalContext.current

    var fullName by remember { mutableStateOf("Khách hàng") }
    var phone by remember { mutableStateOf("...") }

    var showOrdersDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }

    val allOrders = remember { mutableStateListOf<Map<String, Any>>() }

    val primaryOrange = Color(0xFFFF7A00)
    val textDark = Color(0xFF1E293B)
    val textGray = Color(0xFF64748B)

    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            db.getReference("Users").child(uid).addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    fullName = snapshot.child("fullName").value?.toString() ?: "Khách hàng"
                    phone = snapshot.child("phone").value?.toString() ?: "Chưa cập nhật"
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            db.getReference("orders").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    allOrders.clear()
                    for (child in snapshot.children) {
                        val oData = child.value as? Map<String, Any> ?: continue
                        val mutableData = oData.toMutableMap()
                        mutableData["orderId"] = child.key ?: ""
                        allOrders.add(0, mutableData)
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    val buyOrders = allOrders.filter { it["buyerId"]?.toString() == uid }
    val totalSpent = buyOrders.sumOf {
        try { it["price"]?.toString()?.replace(Regex("[^0-9]"), "")?.toLong() ?: 0L } catch (e: Exception) { 0L }
    }
    val formattedTotalSpent = try {
        String.format("%,d", totalSpent).replace(",", ".") + "đ"
    } catch (e: Exception) { "0đ" }

    val cancelOrder = { orderId: String ->
        if (orderId.isNotEmpty()) {
            db.getReference("orders").child(orderId).removeValue().addOnSuccessListener {
                Toast.makeText(context, "Đã hủy đơn hàng!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Cập nhật thông tin", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Họ và tên") }, colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = primaryOrange))
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, label = { Text("Số điện thoại") }, colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = primaryOrange))
                }
            },
            confirmButton = {
                Button(onClick = {
                    db.getReference("Users").child(uid).updateChildren(mapOf("fullName" to editName, "phone" to editPhone)).addOnSuccessListener {
                        showEditDialog = false
                        Toast.makeText(context, "Thành công!", Toast.LENGTH_SHORT).show()
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = primaryOrange)) { Text("Lưu", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Hủy", color = Color.Gray) } }
        )
    }

    if (showOrdersDialog) {
        AlertDialog(
            onDismissRequest = { showOrdersDialog = false },
            title = { Text("Tất cả đơn hàng của bạn", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(buyOrders, key = { it["orderId"].toString() }) { order ->
                        DashboardOrderItemRow(
                            order = order,
                            currentUid = uid,
                            primaryOrange = primaryOrange,
                            onCancel = { cancelOrder(order["orderId"]?.toString() ?: "") },
                            onClick = {
                                showOrdersDialog = false
                                val intent = Intent(context, ProductDetailActivity::class.java)
                                intent.putExtra("PRODUCT_ID", order["productId"]?.toString() ?: "")
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showOrdersDialog = false }) { Text("Đóng", color = primaryOrange) } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Chào mừng, ${fullName.split(" ").last()}!", color = textDark, fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = primaryOrange),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(24.dp)) {
                Text("Tổng chi tiêu hệ thống", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                Text(
                    text = formattedTotalSpent,
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Text("Bấm nút Hủy đơn trên thẻ để xóa đơn", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Text("QUẢN LÝ NHANH", color = textDark, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 28.dp, bottom = 12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickActionChip(icon = "📦", title = "Đơn mua", color = primaryOrange, modifier = Modifier.weight(1f)) { showOrdersDialog = true }
            QuickActionChip(icon = "🏷️", title = "Đơn bán", color = primaryOrange, modifier = Modifier.weight(1f)) { showOrdersDialog = true }
            QuickActionChip(icon = "⚙️", title = "Hồ sơ", color = primaryOrange, modifier = Modifier.weight(1f)) { editName = fullName; editPhone = phone; showEditDialog = true }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Điểm thành viên (VIP)", color = textDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("${buyOrders.size * 10} / 500", color = primaryOrange, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                val progress = (buyOrders.size * 10f) / 500f
                LinearProgressIndicator(progress = { if (progress > 1f) 1f else progress }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(8.dp), color = primaryOrange, trackColor = Color(0xFFFFF0E6))

                Spacer(Modifier.height(20.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Hoàn thiện hồ sơ", color = textDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(if (phone != "Chưa cập nhật") "100%" else "50%", color = primaryOrange, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(progress = { if (phone != "Chưa cập nhật") 1f else 0.5f }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(8.dp), color = primaryOrange, trackColor = Color(0xFFFFF0E6))
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Lịch sử giao dịch", color = textDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = "Xem tất cả", color = primaryOrange, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { showOrdersDialog = true }.padding(4.dp))
        }

        val recentOrders = allOrders.filter { it["buyerId"] == uid || it["sellerId"] == uid }.take(3)
        if (recentOrders.isEmpty()) {
            Text("Chưa có giao dịch nào xuất hiện.", color = textGray, fontSize = 14.sp)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                recentOrders.forEach { order ->
                    key(order["orderId"].toString()) {
                        DashboardOrderItemRow(
                            order = order,
                            currentUid = uid,
                            primaryOrange = primaryOrange,
                            onCancel = { cancelOrder(order["orderId"]?.toString() ?: "") },
                            onClick = {
                                val intent = Intent(context, ProductDetailActivity::class.java)
                                intent.putExtra("PRODUCT_ID", order["productId"]?.toString() ?: "")
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(onClick = { auth.signOut(); onLogout() }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF0F0)), shape = RoundedCornerShape(12.dp)) {
            Text("Đăng xuất tài khoản", color = Color.Red, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(80.dp))
    }
}

@Composable
fun QuickActionChip(icon: String, title: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(48.dp).clickable { onClick() }, shape = RoundedCornerShape(12.dp), color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f)), shadowElevation = 1.dp) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
            Text(icon, fontSize = 16.sp)
            Spacer(Modifier.width(4.dp))
            Text(title, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ==========================================
// THẺ ĐƠN HÀNG (AN TOÀN 100% - KHÔNG DÙNG THƯ VIỆN NGOÀI LỀ)
// ==========================================
@Composable
fun DashboardOrderItemRow(
    order: Map<String, Any>,
    currentUid: String,
    primaryOrange: Color,
    onCancel: () -> Unit,
    onClick: () -> Unit
) {
    val isBuyer = order["buyerId"]?.toString() == currentUid
    val title = order["productName"]?.toString() ?: "Sản phẩm"
    val rawPrice = order["price"]?.toString() ?: "0"

    val formattedPrice = try {
        val priceInt = rawPrice.replace(Regex("[^0-9]"), "").toLong()
        (if (isBuyer) "-" else "+") + String.format("%,d", priceInt).replace(",", ".") + "đ"
    } catch (e: Exception) { "${rawPrice}đ" }

    val partnerName = if (isBuyer) "Mua từ: ${order["sellerName"]}" else "Bán cho: ${order["buyerName"]}"
    val priceColor = if (isBuyer) Color.Black else Color(0xFF2E7D32)
    val iconObj = if (isBuyer) Icons.Default.ShoppingCart else Icons.Default.AttachMoney

    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Color(0xFFFFF0E6), modifier = Modifier.size(44.dp)) {
                Icon(iconObj, null, tint = primaryOrange, modifier = Modifier.padding(10.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color(0xFF1E293B), fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(partnerName, color = Color(0xFF64748B), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formattedPrice, color = priceColor, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(start = 8.dp))
                // Nút hủy đơn an toàn, hiện trực tiếp dưới giá tiền đối với người mua
                if (isBuyer) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEE2E2),
                        modifier = Modifier.clickable { onCancel() }
                    ) {
                        Text(
                            text = "Hủy đơn",
                            color = Color(0xFFDC2626),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}