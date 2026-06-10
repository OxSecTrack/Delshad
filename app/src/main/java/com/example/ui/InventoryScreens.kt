package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.InventoryTransaction
import com.example.data.SteelProduct
import com.example.data.Supplier
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainInventoryAppScreen(viewModel: InventoryViewModel) {
    // Dynamic Layout direction based on current selected language
    CompositionLocalProvider(LocalLayoutDirection provides viewModel.currentLanguage.direction) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().padding(end = 4.dp)
                        ) {
                            Text(
                                viewModel.getString("app_title"), 
                                fontWeight = FontWeight.Black, 
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Dynamic Language switch dropdown
                                LanguageDropdown(viewModel = viewModel)

                                // Role Switcher Badge (Admin/User Switcher)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (viewModel.currentUserRole == "ADMIN") 
                                                Color(0xFFFFEA79)
                                            else 
                                                Color(0xFFE0E0E0)
                                        )
                                        .clickable { viewModel.toggleUserRole() }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically, 
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = viewModel.getString("change_user_role"),
                                            tint = Color.Black,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (viewModel.currentUserRole == "ADMIN") viewModel.getString("admin_mode") else viewModel.getString("operator_mode"),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                BottomNavigationBar(
                    selectedTab = viewModel.currentTab,
                    onTabSelected = { viewModel.selectTab(it) },
                    viewModel = viewModel
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Main screen navigation routing
                AnimatedContent(
                    targetState = viewModel.currentTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "ScreenTransition"
                ) { targetScreen ->
                    when (targetScreen) {
                        "dashboard" -> DashboardScreen(viewModel = viewModel)
                        "products" -> ProductsScreen(viewModel = viewModel)
                        "transactions" -> TransactionsScreen(viewModel = viewModel)
                        "suppliers" -> SuppliersScreen(viewModel = viewModel)
                        "online_prices" -> OnlinePricesScreen(viewModel = viewModel)
                        "calculator" -> CalculatorScreen(viewModel = viewModel)
                        "audit_logs" -> AuditLogsScreen(viewModel = viewModel)
                    }
                }
            }
        }

        // Add/Edit Product Dialog
        if (viewModel.showAddProductDialog) {
            ProductFormDialog(viewModel = viewModel)
        }

        // Add Transaction Dialog
        if (viewModel.showAddTransactionDialog) {
            TransactionFormDialog(viewModel = viewModel)
        }

        // Add Supplier Dialog
        if (viewModel.showAddSupplierDialog) {
            SupplierFormDialog(viewModel = viewModel)
        }

        // Export Excel Dialog
        if (viewModel.showExportDialog) {
            ExportCSVDialog(viewModel = viewModel)
        }
    }
}

// =========================================================================================
// TAB NAVIGATION BAR (5 golden standard tabs + calculator inside dashboard / inline menu)
// =========================================================================================
@Composable
fun BottomNavigationBar(selectedTab: String, onTabSelected: (String) -> Unit, viewModel: InventoryViewModel) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == "dashboard",
            onClick = { onTabSelected("dashboard") },
            icon = { Icon(Icons.Default.Home, contentDescription = viewModel.getString("dashboard")) },
            label = { Text(viewModel.getString("dashboard"), fontWeight = FontWeight.Bold, fontSize = 10.sp) }
        )
        NavigationBarItem(
            selected = selectedTab == "products",
            onClick = { onTabSelected("products") },
            icon = { Icon(Icons.Default.List, contentDescription = viewModel.getString("products")) },
            label = { Text(viewModel.getString("products"), fontWeight = FontWeight.Bold, fontSize = 10.sp) }
        )
        NavigationBarItem(
            selected = selectedTab == "transactions",
            onClick = { onTabSelected("transactions") },
            icon = { Icon(Icons.Default.Refresh, contentDescription = viewModel.getString("transactions")) },
            label = { Text(viewModel.getString("transactions"), fontWeight = FontWeight.Bold, fontSize = 10.sp) }
        )
        NavigationBarItem(
            selected = selectedTab == "suppliers",
            onClick = { onTabSelected("suppliers") },
            icon = { Icon(Icons.Default.Person, contentDescription = viewModel.getString("suppliers")) },
            label = { Text(viewModel.getString("suppliers"), fontWeight = FontWeight.Bold, fontSize = 10.sp) }
        )
        NavigationBarItem(
            selected = selectedTab == "online_prices",
            onClick = { onTabSelected("online_prices") },
            icon = { Icon(Icons.Default.Star, contentDescription = viewModel.getString("online_prices")) },
            label = { Text(viewModel.getString("online_prices"), fontWeight = FontWeight.Bold, fontSize = 10.sp) }
        )
    }
}

// Helpers for currency formatting
fun formatPriceIRR(price: Double): String {
    val formatter = DecimalFormat("#,###")
    val rials = formatter.format(price)
    val tomans = formatter.format(price / 10.0)
    return "$rials ریال ($tomans تومان)"
}

// =========================================================================================
// SCREEN: DASHBOARD & IRR FINANCIAL VALUATION REPORTS
// =========================================================================================
@Composable
fun DashboardScreen(viewModel: InventoryViewModel) {
    val products by viewModel.productsState.collectAsStateWithLifecycle()
    val transactions by viewModel.transactionsState.collectAsStateWithLifecycle()
    val lowStockItems by viewModel.lowStockProducts.collectAsStateWithLifecycle()

    // Aggregate statistics
    val totalPieces = products.sumOf { it.quantity }
    val totalWeightTons = products.sumOf { it.quantity * it.unitWeight } / 1000.0
    // Valuation calculation
    val totalValuationRials = products.sumOf { it.quantity * it.pricePerUnit }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = viewModel.getString("steel_mgmt_system"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = viewModel.getString("dashboard_sub"),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        // Reporting Valuation & Stock Summary Panel (Iranian Rails / Tomans evaluation)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = viewModel.getString("total_valuation_title"),
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 14.sp
                        )
                        Icon(
                            Icons.Default.Star, 
                            contentDescription = null, 
                            tint = Color(0xFFFFB300)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(viewModel.getString("total_valuation_approx"), fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = formatPriceIRR(totalValuationRials),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2E7D32)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Total weight metric
                        Column(modifier = Modifier.weight(1f)) {
                            Text(viewModel.getString("total_weight"), fontSize = 11.sp, color = Color.Gray)
                            val tonUnit = if (viewModel.currentLanguage == AppLanguage.EN) " tons" else " تن"
                            Text(
                                text = String.format(Locale.US, "%.2f", totalWeightTons) + tonUnit,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Total count metric
                        Column(modifier = Modifier.weight(1f)) {
                            Text(viewModel.getString("total_pieces"), fontSize = 11.sp, color = Color.Gray)
                            val unitText = if (viewModel.currentLanguage == AppLanguage.EN) " items" else " شاخه/برگ"
                            Text(
                                text = "$totalPieces" + unitText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // Low stock warning alerts
        if (lowStockItems.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = viewModel.getString("low_stock_warning"),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${lowStockItems.size} " + viewModel.getString("low_stock_warning"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp
                            )
                            Text(
                                text = viewModel.getString("order_restock_tip"),
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                        Button(
                            onClick = { viewModel.selectTab("products"); viewModel.selectedCategoryFilter.value = "ALL" },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(viewModel.getString("restock"), fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Quick Actions System
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = viewModel.getString("quick_actions"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick Action: Register Incoming
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.startAddTransaction("IN") },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFF2E7D32).copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = null, tint = Color(0xFF2E7D32))
                            }
                            Column {
                                Text(viewModel.getString("incoming_cargo"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(viewModel.getString("incoming_cargo_descr"), fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }

                    // Quick Action: Register Outgoing
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.startAddTransaction("OUT") },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFC62828).copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color(0xFFC62828))
                            }
                            Column {
                                Text(viewModel.getString("outgoing_cargo"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(viewModel.getString("outgoing_cargo_descr"), fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectTab("calculator") },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(viewModel.getString("calculator"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(viewModel.getString("formula_calculator_descr"), fontSize = 10.sp, color = Color.Gray)
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Exclusive Admin Audit Logs Button
        if (viewModel.currentUserRole == "ADMIN") {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectTab("audit_logs") },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock, 
                                contentDescription = null, 
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = viewModel.getString("audit_logs"), 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (viewModel.currentLanguage == AppLanguage.EN) "Security Log: Access modification files and operator history" else "مشاهده جزئیات دقیق لاگ فعالیت کاربران و ردپای تغییرات سیستمی", 
                                fontSize = 10.sp, 
                                color = Color.Gray
                            )
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Recent Activity Log Summary
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = viewModel.getString("recent_activities"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                TextButton(onClick = { viewModel.selectTab("transactions") }) {
                    Text(viewModel.getString("view_all_history"), fontSize = 11.sp)
                }
            }
        }

        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(viewModel.getString("no_transactions"), color = Color.Gray, fontSize = 12.sp)
                }
            }
        } else {
            val recents = transactions.take(4)
            items(recents) { tx ->
                TransactionRowItem(tx = tx)
            }
        }
    }
}

// =========================================================================================
// SCREEN: PRODUCTS (WITH ADVANCED SEARCH INTEGRATION)
// =========================================================================================
@Composable
fun ProductsScreen(viewModel: InventoryViewModel) {
    val products by viewModel.productsState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val isAdmin = viewModel.currentUserRole == "ADMIN"

    val categories = listOf(
        "ALL" to "همه",
        "REBAR" to "میلگرد",
        "BEAM" to "تیرآهن",
        "PROFILE" to "پروفیـل",
        "PLATE" to "ورق سیاه",
        "ANGLE_CHANNEL" to "نبشی/پایه"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Headers and top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "موجودی انبار کالا",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            
            // Allow adding product only for ADMINS
            if (isAdmin) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Export Excel/CSV Button
                    Button(
                        onClick = { viewModel.startExportProducts() },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "خروجی کالاها", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("خروجی", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { viewModel.startAddProduct() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "افزودن")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("افزودن کالا", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Gray.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = "فقط خواندنی", modifier = Modifier.size(12.dp), tint = Color.Gray)
                        Text("کاتالوگ قفل است", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Search panel and advanced trigger
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.searchQuery.value = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("نام کالا، نمره، کارخانه...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    
                    // Advanced search toggle
                    IconButton(
                        onClick = { viewModel.isAdvancedSearchEnabled = !viewModel.isAdvancedSearchEnabled },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (viewModel.isAdvancedSearchEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu, 
                            contentDescription = "فیلتر پیشرفته",
                            tint = if (viewModel.isAdvancedSearchEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Collapsible Advanced Search filters
                if (viewModel.isAdvancedSearchEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = viewModel.searchWarehouseCode,
                            onValueChange = { viewModel.searchWarehouseCode = it },
                            placeholder = { Text("مثال: الف-۱۰۱", fontSize = 12.sp) },
                            label = { Text("جستجوی کد انبار / سوله / قفسه", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            textStyle = TextStyle(fontSize = 12.sp)
                        )

                        TextButton(onClick = { viewModel.clearAdvancedFilters() }) {
                            Text("پاکسازی", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Category Filter Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (key, name) ->
                val isSelected = selectedFilter == key
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectedCategoryFilter.value = key },
                    label = { Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

        // Product List
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Search, 
                        contentDescription = null, 
                        modifier = Modifier.size(48.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "هیچ کالای منطبقی در انبار یافت نشد.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp, top = 8.dp)
            ) {
                items(products) { product ->
                    ProductCardItem(
                        product = product,
                        isAdmin = isAdmin,
                        onAddTransaction = { type -> viewModel.startAddTransaction(type, product) },
                        onEdit = { viewModel.startEditProduct(product) },
                        onDelete = { viewModel.deleteProduct(product) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCardItem(
    product: SteelProduct,
    isAdmin: Boolean,
    onAddTransaction: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val totalWeightTons = (product.quantity * product.unitWeight) / 1000.0
    val isLowStock = product.quantity <= product.minimumStock
    val totalStockValue = product.quantity * product.pricePerUnit

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Product Type Badge + Factory Brand
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categoryTag = getCategoryTag(product.categoryKey)
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = categoryTag,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = product.factory,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Actions visible/editable only by ADMINS
                if (isAdmin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "ویرایش", tint = Color.Gray, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Gray, modifier = Modifier.size(16.dp))
                        }
                    }
                } else {
                    Icon(
                        Icons.Default.Lock, 
                        contentDescription = "فقط خواندنی", 
                        tint = Color.LightGray, 
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Name of Product + Warehouse code location
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                
                // Warehouse code representation
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0F2F1), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "مکان: ${product.warehouseCode}",
                        fontSize = 10.sp,
                        color = Color(0xFF00796B),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Weights & Dimension attributes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "اندازه: ${product.size}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Text(
                    text = "وزن شاخه: ${product.unitWeight} kg",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Text(
                    text = "نرخ واحد: " + DecimalFormat("#,###").format(product.pricePerUnit / 10.0) + " تومان",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stock Details Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stock units
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "موجودی: ", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        text = "${product.quantity} ${product.unit}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    if (isLowStock) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "نیاز به شارژ",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Computed weights mapping
                Row {
                    Text(text = "وزن کلی: ", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = String.format(Locale.US, "%.2f تن", totalWeightTons),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Product IRR Total Valuation Block
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("ارزش انبار این محصول:", fontSize = 11.sp, color = Color.Gray)
                Text(
                    text = DecimalFormat("#,###").format(totalStockValue) + " ریال",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Direct actions: Quick Add / Remove Cargo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onAddTransaction("IN") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ورود کالا (+)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onAddTransaction("OUT") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("خروج کالا (-)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =========================================================================================
// SCREEN: TRANSACTIONS & TEMPORAL DATE FILTERS
// =========================================================================================
@Composable
fun TransactionsScreen(viewModel: InventoryViewModel) {
    val transactions by viewModel.transactionsState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.transactionSearchQuery.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "دفتر باسکول و جابجایی انبار",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            
            if (viewModel.currentUserRole == "ADMIN") {
                Button(
                    onClick = { viewModel.startExportTransactions() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "خروجی تراکنش‌ها", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("خروجی", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Integrated Search and Temporal Preset Drawer
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.transactionSearchQuery.value = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("راننده، پلاک تریلی، شماره حواله...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    IconButton(
                        onClick = { viewModel.isAdvancedSearchEnabled = !viewModel.isAdvancedSearchEnabled },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (viewModel.isAdvancedSearchEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu, 
                            contentDescription = "فیلتر ورودی/خروجی",
                            tint = if (viewModel.isAdvancedSearchEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Advanced filters drawer
                if (viewModel.isAdvancedSearchEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = viewModel.searchSupplierName,
                                onValueChange = { viewModel.searchSupplierName = it },
                                placeholder = { Text("تامین‌کننده/خریدار...", fontSize = 12.sp) },
                                label = { Text("جستجوی نام شخص/تامین‌کننده", fontSize = 10.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                textStyle = TextStyle(fontSize = 12.sp)
                            )
                        }

                        // Date presets
                        Text("بازه زمانی تراکنش‌ها:", fontSize = 11.sp, color = Color.Gray)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val presets = listOf(
                                "ALL" to "کل دوره",
                                "TODAY" to "امروز",
                                "WEEK" to "۷ روز اخیر",
                                "MONTH" to "۱ ماه اخیر"
                            )
                            presets.forEach { (key, label) ->
                                val active = viewModel.searchDateRangePreset == key
                                Button(
                                    onClick = { viewModel.searchDateRangePreset = key },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.3f),
                                        contentColor = if (active) MaterialTheme.colorScheme.onPrimary else Color.DarkGray
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "هیچ گزارش جابجایی منطبقی یافت نشد.",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp, top = 8.dp)
            ) {
                items(transactions) { tx ->
                    TransactionRowItem(tx = tx)
                }
            }
        }
    }
}

@Composable
fun TransactionRowItem(tx: InventoryTransaction) {
    val isIncoming = tx.type == "IN"
    val formattedDate = remember(tx.timestamp) {
        val df = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
        df.format(Date(tx.timestamp))
    }

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Circle Type Badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isIncoming) Color(0xFF2E7D32).copy(alpha = 0.12f) else Color(0xFFC62828).copy(alpha = 0.12f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isIncoming) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isIncoming) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Description Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isIncoming) "ورود به انبار (سفارش/تامین)" else "خروج از انبار (مشتری/حواله)",
                        fontSize = 12.sp,
                        color = if (isIncoming) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formattedDate,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = tx.productName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Detail specs grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isIncoming) "تامین‌کننده: ${tx.partyName.ifEmpty { "ناپیدا" }}" else "مشتری: ${tx.partyName.ifEmpty { "ناپیدا" }}",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "راننده: ${tx.driverName.ifEmpty { "نامعلوم" }} (${tx.truckPlate.ifEmpty { "پلاک ثبت نشده" }})",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "تعداد: ${tx.quantity} ${if (tx.categoryKey == "PLATE") "برگ" else "شاخه"}",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "وزن: ${tx.actualWeight} Kg",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                if (tx.invoiceNumber.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "حواله بار: ${tx.invoiceNumber}",
                            fontSize = 9.sp,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================================
// SCREEN: SUPPLIERS MANAGEMENT & PURCHASE HISTORY LOGS
// =========================================================================================
@Composable
fun SuppliersScreen(viewModel: InventoryViewModel) {
    val suppliers by viewModel.suppliersState.collectAsStateWithLifecycle()
    val isAdmin = viewModel.currentUserRole == "ADMIN"
    var supplierSearchText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "دفتر تامین‌کنندگان شرکت آهن",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            if (isAdmin) {
                Button(
                    onClick = { viewModel.startAddSupplier() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "تامین‌کننده")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ثبت واحد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Search bar
        OutlinedTextField(
            value = supplierSearchText,
            onValueChange = { supplierSearchText = it },
            placeholder = { Text("جستجو در تامین‌کنندگان (نام، تلفن، آدرس ...)", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

        val filteredSuppliers = suppliers.filter {
            it.name.contains(supplierSearchText, ignoreCase = true) ||
            it.phone.contains(supplierSearchText, ignoreCase = true) ||
            it.address.contains(supplierSearchText, ignoreCase = true)
        }

        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
            // Suppliers Column
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                if (filteredSuppliers.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                            Text("تامین‌کننده‌ای ثبت نشده است یا اطلاعاتی یافت نشد.", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                } else {
                    items(filteredSuppliers) { supplier ->
                        val isSelected = viewModel.selectedSupplierForDetail?.id == supplier.id
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectedSupplierForDetail = supplier },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = supplier.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )

                                    // Contacts metadata
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (isAdmin) {
                                            IconButton(onClick = { viewModel.startEditSupplier(supplier) }, modifier = Modifier.size(26.dp)) {
                                                Icon(Icons.Default.Edit, contentDescription = "ویرایش", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                            }
                                            IconButton(onClick = { viewModel.deleteSupplier(supplier) }, modifier = Modifier.size(26.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Text(supplier.phone, fontSize = 12.sp, color = Color.DarkGray)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 2.dp)) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Text(supplier.address, fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sliding or collapsible bottom detail drawer for Supplier's Purchase History
        viewModel.selectedSupplierForDetail?.let { supplier ->
            val supplierTxsState = viewModel.getTransactionsForSupplier(supplier.name).collectAsStateWithLifecycle(initialValue = emptyList<InventoryTransaction>())
            val supplierTxs = supplierTxsState.value

            Surface(
                modifier = Modifier.fillMaxWidth().height(260.dp),
                tonalElevation = 12.dp,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "سابقه کل خریدهای انباردار از: " + supplier.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "یادداشت‌ها: " + supplier.notes.ifEmpty { "بدون یادداشت خصوصی" },
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                        IconButton(onClick = { viewModel.selectedSupplierForDetail = null }) {
                            Icon(Icons.Default.Close, contentDescription = "بستن")
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                    if (supplierTxs.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("هیچ تراکنش جابجایی مچی با این تامین‌کننده در سیستم یافت نشد.", color = Color.Gray, fontSize = 11.sp)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(supplierTxs) { tx ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(tx.productName, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text("باسکول: ${tx.actualWeight} Kg | راننده: ${tx.driverName}", fontSize = 9.sp, color = Color.Gray)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("تعداد: ${tx.quantity} شاخه", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            val datef = SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(tx.timestamp))
                                            Text(datef, fontSize = 9.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================================
// RENDER HELPER FOR AI MARKDOWN ANALYSIS
// =========================================================================================
@Composable
fun RenderMarkdown(text: String) {
    val lines = text.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { line ->
            val trimmed = line.trim()
            when {
                trimmed.startsWith("###") -> {
                    Text(
                        text = trimmed.removePrefix("###").trim().replace("*", ""),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                    )
                }
                trimmed.startsWith("**") && trimmed.endsWith("**") -> {
                    Text(
                        text = trimmed.replace("**", ""),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                trimmed.startsWith("*") || trimmed.startsWith("-") -> {
                    Row(
                        modifier = Modifier.padding(start = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("•", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        val contentText = trimmed.substring(1).trim().replace("**", "")
                        Text(
                            text = contentText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
                trimmed.isNotEmpty() -> {
                    // Split bold segments if any inline ** exits
                    Text(
                        text = trimmed.replace("**", ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

// =========================================================================================
// SCREEN: ONLINE STEEL CHART CANVAS (LIVE MARKET TRACKER)
// =========================================================================================
@Composable
fun OnlinePricesScreen(viewModel: InventoryViewModel) {
    val selectedCategory = viewModel.selectedPriceChartCategory
    val historyData = viewModel.steelPricesHistory[selectedCategory] ?: emptyList()
    
    val catMeta = listOf(
        "REBAR" to "میلگرد",
        "BEAM" to "تیرآهن",
        "PROFILE" to "ناودانی/قوطی",
        "PLATE" to "ورق سیاه"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "شاخص قیمت آنلاین زنده آهن‌آلات (بازار تهران)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "نمودار زنده روند تغییرات نرخ هر کیلوگرم فلز فولاد ساختمانی در ۱۰ روز گذشته",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        // Tab Selector for Chart Categories
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                catMeta.forEach { (key, name) ->
                    val isSelected = selectedCategory == key
                    Button(
                        onClick = { viewModel.selectedPriceChartCategory = key },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.25f),
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text(name, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Custom High-Fidelity Interactive Canvas Chart Component
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val curTitle = catMeta.find { it.first == selectedCategory }?.second ?: ""
                            Text(
                                "قیمت پایه $curTitle",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text("درصد نوسان: +۳.۲٪ صعودی", fontSize = 10.sp, color = Color(0xFF2E7D32))
                        }
                        
                        val lastPrice = historyData.lastOrNull() ?: 0.0
                        Column(horizontalAlignment = Alignment.End) {
                            Text("نرخ لحظه‌ای امروز:", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = "${DecimalFormat("#,###").format(lastPrice / 10.0)} تومان/کیلو",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color(0xFFC62828)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Draw the custom line chart with canvas!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color(0xFF1E2836), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val width = size.width
                            val height = size.height

                            val maxVal = (historyData.maxOrNull() ?: 1.0) * 1.02
                            val minVal = (historyData.minOrNull() ?: 0.0) * 0.98
                            val range = maxVal - minVal

                            val pts = historyData.size
                            val stepX = width / (pts - 1)

                            val path = Path()
                            val fillPath = Path()

                            historyData.forEachIndexed { idx, price ->
                                val x = idx * stepX
                                val y = height - (((price - minVal) / range) * height).toFloat()

                                if (idx == 0) {
                                    path.moveTo(x, y)
                                    fillPath.moveTo(x, height)
                                    fillPath.lineTo(x, y)
                                } else {
                                    path.lineTo(x, y)
                                    fillPath.lineTo(x, y)
                                }

                                if (idx == pts - 1) {
                                    fillPath.lineTo(x, height)
                                    fillPath.close()
                                }
                            }

                            // Draw gradient fill underneath path
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF2196F3).copy(alpha = 0.35f), Color.Transparent)
                                )
                            )

                            // Draw main stroke line
                            drawPath(
                                path = path,
                                color = Color(0xFF2196F3),
                                style = Stroke(width = 3.dp.toPx())
                            )

                            // Draw data dots
                            historyData.forEachIndexed { idx, price ->
                                val x = idx * stepX
                                val y = height - (((price - minVal) / range) * height).toFloat()
                                drawCircle(
                                    color = if (idx == pts - 1) Color.Red else Color.White,
                                    radius = if (idx == pts - 1) 5.dp.toPx() else 3.dp.toPx(),
                                    center = Offset(x, y)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Simple Chart X indices
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("۱۰ روز پیش", fontSize = 9.sp, color = Color.Gray)
                        Text("۵ روز پیش", fontSize = 9.sp, color = Color.Gray)
                        Text("امروز (قیمت زنده بازار)", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ==========================================
        // AI POWERED STEEL PRICE FORECAST & ANALYST
        // ==========================================
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_analyst_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = viewModel.getString("ai_price_analyst"),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = viewModel.getString("ai_trend_subtitle"),
                                fontSize = 10.sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (viewModel.isAiAnalyzing) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                strokeWidth = 3.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = viewModel.getString("ai_loading"),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (viewModel.aiAnalysisError != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = viewModel.aiAnalysisError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { viewModel.analyzePriceTrend(selectedCategory) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (viewModel.currentLanguage == AppLanguage.EN) "Retry" else "تلاش مجدد",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (viewModel.aiAnalysisResult != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                RenderMarkdown(viewModel.aiAnalysisResult ?: "")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.analyzePriceTrend(selectedCategory) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (viewModel.currentLanguage == AppLanguage.EN) "Recalculate" else "بروزرسانی تحلیل",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.clearAiAnalysis() },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = viewModel.getString("close"),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = { viewModel.analyzePriceTrend(selectedCategory) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = viewModel.getString("get_ai_prediction"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Educational Market Information Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("توضیحات نوسان ارز و قیمت‌ها", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            "نمودارهای فوق مستقیماً بر مبنای نرخ اعلامی بورس فلزات و تالار صنعتی تهران شبیه‌سازی شده‌اند و صرفاً جهت محاسبه دارایی آهن‌فروشی ارزش علمی دارند.",
                            fontSize = 10.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================================
// SCREEN: IRON WEIGHT CALCULATOR
// =========================================================================================
@Composable
fun CalculatorScreen(viewModel: InventoryViewModel) {
    val types = listOf(
        "REBAR" to "میلگرد",
        "PLATE" to "ورق سیاه",
        "PROFILE" to "قوطی پروفيل",
        "BEAM" to "تیرآهن IPE"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "محاسبه‌گر تخصصی وزن آهن‌آلات",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "براساس استانداردهای اشتال و چگالی مهندسی ۷.۸۵ برای فولاد ساختمانی",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        // Horizontal Category Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                types.forEach { (key, title) ->
                    val isSelected = viewModel.calcType == key
                    Button(
                        onClick = { viewModel.calcType = key; viewModel.calculateWeight() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        // Selected Calculator Inputs
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "مشخصات فنی و ابعاد",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 13.sp
                    )
                    
                    when (viewModel.calcType) {
                        "REBAR" -> {
                            Text("قطر میلگرد (میلی‌متر)", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcRebarDiameter,
                                onValueChange = { viewModel.calcRebarDiameter = it; viewModel.calculateWeight() },
                                label = { Text("مثال: ۱۲، ۱۴، ۱۶، ۲۰") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("طول هر شاخه (متر)", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcRebarLength,
                                onValueChange = { viewModel.calcRebarLength = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("تعداد شاخه مورد نیاز", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcRebarCount,
                                onValueChange = { viewModel.calcRebarCount = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "PLATE" -> {
                            Text("طول ورق (متر)", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcPlateLength,
                                onValueChange = { viewModel.calcPlateLength = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("عرض ورق (متر)", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcPlateWidth,
                                onValueChange = { viewModel.calcPlateWidth = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("ضخامت ورق (میلی‌متر)", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcPlateThickness,
                                onValueChange = { viewModel.calcPlateThickness = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("تعداد کل برگ‌ها", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcPlateCount,
                                onValueChange = { viewModel.calcPlateCount = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "PROFILE" -> {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("طول قوطی (mm)", fontSize = 11.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = viewModel.calcProfileWidth,
                                        onValueChange = { viewModel.calcProfileWidth = it; viewModel.calculateWeight() },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("عرض قوطی (mm)", fontSize = 11.sp, color = Color.Gray)
                                    OutlinedTextField(
                                        value = viewModel.calcProfileHeight,
                                        onValueChange = { viewModel.calcProfileHeight = it; viewModel.calculateWeight() },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true
                                    )
                                }
                            }

                            Text("ضخامت جداره پروفیل (میلی‌متر)", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcProfileThickness,
                                onValueChange = { viewModel.calcProfileThickness = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("طول هر شاخه (متر)", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcProfileLength,
                                onValueChange = { viewModel.calcProfileLength = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("تعداد کل شاخه‌ها", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcProfileCount,
                                onValueChange = { viewModel.calcProfileCount = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "BEAM" -> {
                            Text("انتخاب سایز استاندارد تیرآهن IPE", fontSize = 11.sp, color = Color.Gray)
                            var expanded by remember { mutableStateOf(false) }
                            val typesList = listOf("IPE 12", "IPE 14", "IPE 16", "IPE 18", "IPE 20")
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { expanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground)
                                ) {
                                    Text(viewModel.calcBeamType, fontWeight = FontWeight.Bold)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    typesList.forEach { type ->
                                        DropdownMenuItem(
                                            text = { Text(type) },
                                            onClick = {
                                                viewModel.calcBeamType = type
                                                viewModel.calculateWeight()
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Text("تعداد شاخه تیرآهن (شاخه استاندارد ۱۲ متری)", fontSize = 11.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = viewModel.calcBeamCount,
                                onValueChange = { viewModel.calcBeamCount = it; viewModel.calculateWeight() },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Calculated weight output results card
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("خروجی وزن محاسباتی نهایی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    
                    Text(
                        text = String.format(Locale.US, "%.1f Kg", viewModel.calcResultWeight),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("معادل تن", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                String.format(Locale.US, "%.3f تن", viewModel.calcResultWeight / 1000.0),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("وزن یک شاخه/برگ", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                String.format(Locale.US, "%.1f Kg", viewModel.calcResultUnitWeight),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Shortcuts action directly addition to layout
                    if (viewModel.currentUserRole == "ADMIN") {
                        Button(
                            onClick = { viewModel.addCalculatedToProducts() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("افزودن مستقیم محصول محاسباتی به موجودی انبار", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    } else {
                        Text("ادمین می‌تواند این محصول محاسباتی را مستقیم به انبار بیافزاید.", fontSize = 10.sp, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}

// =========================================================================================
// DIALOG FORMS: PRODUCT ADD/EDIT
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormDialog(viewModel: InventoryViewModel) {
    val categories = listOf(
        "REBAR" to "میلگرد",
        "BEAM" to "تیرآهن",
        "PROFILE" to "ناودانی/قوطی",
        "PLATE" to "ورق سیاه",
        "ANGLE_CHANNEL" to "نبشی/پایه/ستونی"
    )

    Dialog(onDismissRequest = { viewModel.showAddProductDialog = false }) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (viewModel.editingProduct != null) "ویرایش محصول کالا" else "تعریف کالای فولادی جدید",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider()

                // Form details
                Text("نام و توصیف کالا", fontSize = 11.sp, color = Color.Gray)
                OutlinedTextField(
                    value = viewModel.prodName,
                    onValueChange = { viewModel.prodName = it },
                    placeholder = { Text("مثال: میلگرد ۱۴ آجدار اصفهان") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("سوله/قفسه انبار", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.prodWarehouseCode,
                            onValueChange = { viewModel.prodWarehouseCode = it },
                            placeholder = { Text("مثال: الف-۱۰۱") },
                            singleLine = true
                        )
                    }

                    Column(modifier = Modifier.weight(1.1f)) {
                        Text("ارزش ریالی تکی (ریال)", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.prodPricePerUnit,
                            onValueChange = { viewModel.prodPricePerUnit = it },
                            placeholder = { Text("مثال: ۳۵۰۰۰۰۰") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("دسته مقاطع فولادی", fontSize = 11.sp, color = Color.Gray)
                        var expanded by remember { mutableStateOf(false) }
                        
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground)
                            ) {
                                val label = categories.find { it.first == viewModel.prodCategory }?.second ?: "انتخاب"
                                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                categories.forEach { (key, name) ->
                                    DropdownMenuItem(
                                        text = { Text(name) },
                                        onClick = {
                                            viewModel.prodCategory = key
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("کارخانه سازنده", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.prodFactory,
                            onValueChange = { viewModel.prodFactory = it },
                            placeholder = { Text("مثال: ذوب آهن اصفهان") },
                            singleLine = true
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("سایز / نمره کالا", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.prodSize,
                            onValueChange = { viewModel.prodSize = it },
                            placeholder = { Text("مثال: ۱۶") },
                            singleLine = true
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("واحد شمارش", fontSize = 11.sp, color = Color.Gray)
                        var expanded by remember { mutableStateOf(false) }
                        val units = listOf("شاخه", "برگ", "عدد", "بندیل")
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground)
                            ) {
                                Text(viewModel.prodUnit, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                units.forEach { u ->
                                    DropdownMenuItem(
                                        text = { Text(u) },
                                        onClick = {
                                            viewModel.prodUnit = u
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(0.9f)) {
                        Text("موجودی", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.prodQuantity,
                            onValueChange = { viewModel.prodQuantity = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("وزن واحد (کیلوگرم)", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.prodUnitWeight,
                            onValueChange = { viewModel.prodUnitWeight = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    Column(modifier = Modifier.weight(0.9f)) {
                        Text("حد شارژ", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.prodMinStock,
                            onValueChange = { viewModel.prodMinStock = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { viewModel.showAddProductDialog = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("لغو")
                    }
                    Button(
                        onClick = { viewModel.saveProduct() },
                        enabled = viewModel.prodName.isNotEmpty() && viewModel.prodQuantity.isNotEmpty(),
                        modifier = Modifier.weight(1.5f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("ذخیره کالا", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// =========================================================================================
// DIALOG FORMS: INVENTORY TRANSACTION (IN_OUT)
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormDialog(viewModel: InventoryViewModel) {
    val products by viewModel.productsState.collectAsStateWithLifecycle()
    val isIncoming = viewModel.transactionTypeForDialog == "IN"

    Dialog(onDismissRequest = { viewModel.showAddTransactionDialog = false }) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isIncoming) "ثبت باسکول ورود بار" else "ثبت حواله خروج فروش مشتری",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isIncoming) Color(0xFF2E7D32) else Color(0xFFC62828)
                )

                HorizontalDivider()

                // Chosen Steel Product selector
                Text("انتخاب کالا برای این جابجایی", fontSize = 11.sp, color = Color.Gray)
                var expanded by remember { mutableStateOf(false) }

                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground)
                    ) {
                        val label = viewModel.selectedProductForTransaction?.name ?: "انتخاب کالای هدف"
                        Text(label, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        products.forEach { prod ->
                            DropdownMenuItem(
                                text = { Text("${prod.name} (موجودی: ${prod.quantity} ${prod.unit} - ${prod.factory})", fontSize = 12.sp) },
                                onClick = {
                                    viewModel.onTxProductSelected(prod)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تعداد (برگ/شاخه)", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.txQuantity,
                            onValueChange = { viewModel.onTxQuantityChanged(it) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    Column(modifier = Modifier.weight(1.2f)) {
                        Text("وزن باسکول (Kg)", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.txActualWeight,
                            onValueChange = { viewModel.txActualWeight = it },
                            placeholder = { Text("مثال: ۲۲۴۰") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isIncoming) "تامین‌کننده کالا" else "نام خریدار کالا", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.txPartyName,
                            onValueChange = { viewModel.txPartyName = it },
                            placeholder = { Text("مثال: آهن آلات البرز") },
                            singleLine = true
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("شماره حواله / فاکتور", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.txInvoiceNumber,
                            onValueChange = { viewModel.txInvoiceNumber = it },
                            placeholder = { Text("مثال: ف-۱۲۸") },
                            singleLine = true
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1.1f)) {
                        Text("نام راننده", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.txDriverName,
                            onValueChange = { viewModel.txDriverName = it },
                            placeholder = { Text("مثال: جواد رضایی") },
                            singleLine = true
                        )
                    }

                    Column(modifier = Modifier.weight(0.9f)) {
                        Text("شماره پلاک ماشین", fontSize = 11.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = viewModel.txTruckPlate,
                            onValueChange = { viewModel.txTruckPlate = it },
                            placeholder = { Text("مثال: ۲۳ب۴۵۶ ایران ۲۲") },
                            singleLine = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { viewModel.showAddTransactionDialog = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("انصراف")
                    }
                    Button(
                        onClick = { viewModel.saveTransaction() },
                        enabled = viewModel.selectedProductForTransaction != null && viewModel.txQuantity.isNotEmpty() && viewModel.txActualWeight.isNotEmpty(),
                        modifier = Modifier.weight(1.5f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isIncoming) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                    ) {
                        Text("ثبت تراکنش", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// =========================================================================================
// DIALOG FORMS: SUPPLIER ADD/EDIT
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierFormDialog(viewModel: InventoryViewModel) {
    Dialog(onDismissRequest = { viewModel.showAddSupplierDialog = false }) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (viewModel.editingSupplier != null) "ویرایش اطلاعات تامین‌کننده" else "ثبت اطلاعات تامین‌کننده جدید",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider()

                Text("نام شرکت / تامین‌کننده", fontSize = 11.sp, color = Color.Gray)
                OutlinedTextField(
                    value = viewModel.supName,
                    onValueChange = { viewModel.supName = it },
                    placeholder = { Text("مثال: فولاد البرز کویر") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("تلفن و اطلاعات تماس", fontSize = 11.sp, color = Color.Gray)
                OutlinedTextField(
                    value = viewModel.supPhone,
                    onValueChange = { viewModel.supPhone = it },
                    placeholder = { Text("مثال: 021-88889999") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("آدرس دفتر / انبار تامین‌کننده", fontSize = 11.sp, color = Color.Gray)
                OutlinedTextField(
                    value = viewModel.supAddress,
                    onValueChange = { viewModel.supAddress = it },
                    placeholder = { Text("مثال: تهران، جاده قدیم ابوحرب") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("یادداشت‌ها و جزئیات فعالیت", fontSize = 11.sp, color = Color.Gray)
                OutlinedTextField(
                    value = viewModel.supNotes,
                    onValueChange = { viewModel.supNotes = it },
                    placeholder = { Text("مثال: سقف اعتباری، تامین ورق گالوانیزه") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { viewModel.showAddSupplierDialog = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("انصراف")
                    }
                    Button(
                        onClick = { viewModel.saveSupplier() },
                        enabled = viewModel.supName.isNotEmpty(),
                        modifier = Modifier.weight(1.5f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("ثبت و ذخیره", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Helpers for products categories UI labels mapping
fun getCategoryTag(key: String): String {
    return when (key) {
        "REBAR" -> "میلگرد"
        "BEAM" -> "تیرآهن"
        "PROFILE" -> "قوطی پروفيل"
        "PLATE" -> "ورق سیاه"
        "ANGLE_CHANNEL" -> "نبشی/پایه/ستونی"
        else -> "متفرقه"
    }
}

@Composable
fun ExportCSVDialog(viewModel: InventoryViewModel) {
    val context = LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = { viewModel.showExportDialog = false },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share, 
                        contentDescription = null, 
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "خروجی اکسل / CSV",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(
                    text = "داده‌های مربوط به «${viewModel.exportTitle}» با موفقیت آماده خروجی شدند.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تعداد کل ردیف‌ها:", fontSize = 12.sp, color = Color.Gray)
                            Text("${viewModel.exportItemCount} ردیف", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("فرمت فایل:", fontSize = 12.sp, color = Color.Gray)
                            Text("Excel CSV (UTF-8)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2E7D32))
                        }
                    }
                }
                
                Text(
                    text = "می‌توانید برای کپی سریع در حافظه یا اشتراگ‌گذاری مستقیم در برنامه‌های دیگر (تلگرام، ایتا، واتساپ یا ایمیل) از دکمه‌های زیر استفاده کنید:",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Justify,
                    lineHeight = 16.sp
                )
                
                // Code block preview of CSV so user can see what they are exporting
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.05f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = viewModel.exportCsvContent.take(300) + if (viewModel.exportCsvContent.length > 300) "\n..." else "",
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = Color.DarkGray,
                        maxLines = 6,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Share button
                Button(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, viewModel.exportCsvContent)
                            type = "text/comma-separated-values"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "ارسال خروجی اکسل")
                        context.startActivity(shareIntent)
                        viewModel.showExportDialog = false
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("اشتراک‌گذاری", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Copy to Clipboard button
                OutlinedButton(
                    onClick = {
                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(viewModel.exportCsvContent))
                        Toast.makeText(context, "خروجی با موفقیت کپی شد!", Toast.LENGTH_SHORT).show()
                        viewModel.showExportDialog = false
                    },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("کپی متن", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.showExportDialog = false }) {
                Text("بستن", fontWeight = FontWeight.Bold)
            }
        }
    )
}

// =========================================================================================
// DROPDOWN COMPONENT: SYSTEM LANGUAGE SELECTOR (FA / ENG / AR / KU)
// =========================================================================================
@Composable
fun LanguageDropdown(viewModel: InventoryViewModel) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                .clickable { expanded = true }
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Language",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = viewModel.currentLanguage.displayName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppLanguage.values().forEach { lang ->
                DropdownMenuItem(
                    text = { Text(lang.displayName, fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    onClick = {
                        viewModel.setLanguage(lang)
                        expanded = false
                    }
                )
            }
        }
    }
}

// =========================================================================================
// SCREEN: COMMITTED ACTIVITY AUDIT LOG (EXCLUSIVE ACCESS TARGET FOR ADMINISTRATORS)
// =========================================================================================
@Composable
fun AuditLogsScreen(viewModel: InventoryViewModel) {
    val logs by viewModel.auditLogsState.collectAsStateWithLifecycle()
    var roleFilter by remember { mutableStateOf("ALL") } // "ALL", "ADMIN", "USER"
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current

    val filteredLogs = remember(logs, roleFilter, searchText) {
        logs.filter { log ->
            val matchesRole = when (roleFilter) {
                "ADMIN" -> log.userRole == "ADMIN"
                "USER" -> log.userRole != "ADMIN"
                else -> true
            }
            val matchesSearch = searchText.isEmpty() || 
                log.affectedItemName.contains(searchText, ignoreCase = true) ||
                log.details.contains(searchText, ignoreCase = true) ||
                log.actionType.contains(searchText, ignoreCase = true)
            matchesRole && matchesSearch
        }
    }

    val dtf = remember { SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dynamic Title bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = viewModel.getString("audit_logs"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (viewModel.currentLanguage == AppLanguage.EN) "Modification logs and reference traces" else "پایش تغییرات ثبت شده در سیستم انبارداری",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            if (viewModel.currentUserRole == "ADMIN" && logs.isNotEmpty()) {
                IconButton(
                    onClick = {
                        viewModel.clearAuditLogs()
                        Toast.makeText(context, "تمامی لاگ‌های سیستمی با موفقیت حذف شدند.", Toast.LENGTH_SHORT).show()
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "پاک کردن لاگ‌ها",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Filter layout
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text(viewModel.getString("search_placeholder"), fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    trailingIcon = if (searchText.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchText = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        }
                    } else null,
                    textStyle = TextStyle(fontSize = 11.sp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL", "ADMIN", "USER").forEach { role ->
                        val isSelected = roleFilter == role
                        val label = when (role) {
                            "ADMIN" -> viewModel.getString("admin_mode")
                            "USER" -> viewModel.getString("operator_mode")
                            else -> if (viewModel.currentLanguage == AppLanguage.EN) "All Users" else "همه کاربران"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary 
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                )
                                .clickable { roleFilter = role }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // List layout
        if (filteredLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                    Text(
                        text = if (viewModel.currentLanguage == AppLanguage.EN) "No modifications recorded" else "هیچ تاریخچه‌ای در این محدوده ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredLogs) { log ->
                    val (icon, tintColor, actionTitle) = when {
                        log.actionType.contains("product_create") -> Triple(Icons.Default.Add, Color(0xFF2E7D32), if (viewModel.currentLanguage == AppLanguage.EN) "Product Added" else "افزودن محصول")
                        log.actionType.contains("product_update") -> Triple(Icons.Default.Edit, Color(0xFF1976D2), if (viewModel.currentLanguage == AppLanguage.EN) "Product Updated" else "ویرایش محصول")
                        log.actionType.contains("product_delete") -> Triple(Icons.Default.Delete, Color(0xFFD32F2F), if (viewModel.currentLanguage == AppLanguage.EN) "Product Deleted" else "حذف کالا")
                        log.actionType.contains("supplier_add") -> Triple(Icons.Default.Person, Color(0xFF7B1FA2), if (viewModel.currentLanguage == AppLanguage.EN) "Supplier Added" else "افزودن تامین‌کننده")
                        log.actionType.contains("supplier_delete") -> Triple(Icons.Default.Close, Color(0xFFC2185B), if (viewModel.currentLanguage == AppLanguage.EN) "Supplier Deleted" else "حذف تامین‌کننده")
                        log.actionType.contains("transaction_add") -> Triple(Icons.Default.Refresh, Color(0xFFF57C00), if (viewModel.currentLanguage == AppLanguage.EN) "Transaction Registered" else "تراکنش باسکول")
                        else -> Triple(Icons.Default.Info, Color.Gray, log.actionType)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(tintColor.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = tintColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = actionTitle,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = log.affectedItemName,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (log.userRole == "ADMIN") Color(0xFFFFEA79) 
                                            else Color(0xFFE3F2FD)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (log.userRole == "ADMIN") viewModel.getString("admin_mode") else viewModel.getString("operator_mode"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = Color.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = log.details,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = dtf.format(Date(log.timestamp)),
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
