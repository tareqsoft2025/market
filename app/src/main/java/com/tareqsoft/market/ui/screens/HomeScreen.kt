package com.tareqsoft.market.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tareqsoft.market.Routes
import com.tareqsoft.market.ui.AppIcons
import com.tareqsoft.market.ui.DarkGreen
import com.tareqsoft.market.ui.Danger
import com.tareqsoft.market.ui.DarkInk
import com.tareqsoft.market.ui.Info
import com.tareqsoft.market.ui.LocalContainer
import com.tareqsoft.market.ui.Warning
import com.tareqsoft.market.ui.money
import com.tareqsoft.market.update.UpdateState
import com.tareqsoft.market.util.Dates
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(navigate: (String) -> Unit) {
    val c = LocalContainer.current
    val repo = c.repo
    val settings by c.settings.state.collectAsState()
    val now = remember { System.currentTimeMillis() }
    var period by rememberSaveable { mutableStateOf(Period.TODAY) }
    val (from, to) = remember(period, now) { period.range(now) }
    val salesTotal by remember(from, to) { repo.sales.observeSalesTotal(from, to) }.collectAsStateWithLifecycle(0L)
    val salesCount by remember(from, to) { repo.sales.observeSalesCount(from, to) }.collectAsStateWithLifecycle(0)
    val returnsTotal by remember(from, to) { repo.sales.observeReturnsTotal(from, to) }.collectAsStateWithLifecycle(0L)
    val pendingBank by remember { repo.payments.observePendingBankCount() }.collectAsStateWithLifecycle(0)
    val lowStock by remember { repo.products.observeLowStockCount() }.collectAsStateWithLifecycle(0)
    val pos = rememberPos()
    val updater = c.updater
    val updateState by updater.state.collectAsState()
    val scope = rememberCoroutineScope()
    var showUpdates by rememberSaveable { mutableStateOf(false) }
    val mandatory = when (val state = updateState) {
        is UpdateState.Available -> state.release.mandatory
        is UpdateState.Downloading -> state.release.mandatory
        is UpdateState.ReadyToInstall -> state.release.mandatory
        is UpdateState.Failed -> state.release?.mandatory == true
        else -> false
    }

    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconTile(AppIcons.Departments, Color.White, MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text(
                            settings.storeName,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            Dates.date(now),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalIconButton(onClick = {
                        showUpdates = true
                        when (updateState) {
                            is UpdateState.Checking, is UpdateState.Downloading, is UpdateState.ReadyToInstall -> Unit
                            else -> scope.launch { updater.check() }
                        }
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "البحث عن تحديث جديد")
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkInk, contentColor = Color.White),
                ) {
                    Column(
                        Modifier.fillMaxWidth()
                            .background(Brush.linearGradient(listOf(DarkInk, DarkGreen)))
                            .drawBehind {
                                val end = if (layoutDirection == LayoutDirection.Rtl) 0f else size.width
                                val center = Offset(end, 0f)
                                for (radius in listOf(44.dp, 72.dp, 100.dp)) {
                                    drawCircle(
                                        color = Color(0xFFBAE7D4).copy(alpha = 0.16f),
                                        radius = radius.toPx(),
                                        center = center,
                                        style = Stroke(1.dp.toPx()),
                                    )
                                }
                            }
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (period == Period.TODAY) "ملخص اليوم" else "ملخص المبيعات",
                                Modifier.weight(1f),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFB9DBD1),
                            )
                            SummaryPeriodPicker(period) { period = it }
                        }
                        Text("صافي المبيعات", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            money(salesTotal - returnsTotal),
                            style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                        )
                        Text("$salesCount فاتورة", style = MaterialTheme.typography.labelMedium, color = Color(0xFFB9DBD1))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.22f))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            SalesFigure("المبيعات", money(salesTotal), Modifier.weight(1f))
                            SalesFigure("المردودات", money(returnsTotal), Modifier.weight(1f))
                        }
                    }
                }

                Card(
                    onClick = { navigate(Routes.POS) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconTile(Icons.Filled.ShoppingCart, Color.White, Color.White.copy(alpha = 0.16f))
                        Column(Modifier.weight(1f)) {
                            Text("نقطة البيع", style = MaterialTheme.typography.titleLarge)
                            Text(
                                if (pos.openBills > 0) "فواتير مفتوحة: ${pos.openBills}" else "ابدأ فاتورة جديدة",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }

                if (!showUpdates) UpdateBanner()

                if (pendingBank > 0 || lowStock > 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (pendingBank > 0) {
                            AttentionRow("تحويلات للمراجعة: $pendingBank", Warning) { navigate(Routes.COLLECTIONS) }
                        }
                        if (lowStock > 0) {
                            AttentionRow("نواقص المخزن: $lowStock", Danger) { navigate(Routes.PRODUCTS) }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("إدارة المحل", style = MaterialTheme.typography.titleLarge)
                    val tiles = listOf(
                        Tile("المخزن والأصناف", Icons.AutoMirrored.Filled.List, Routes.PRODUCTS, DarkGreen),
                        Tile("الفواتير والمردودات", Icons.Filled.DateRange, Routes.SALES, Info),
                        Tile("التحصيلات والتحويلات", AppIcons.Wallet, Routes.COLLECTIONS, DarkGreen),
                        Tile("العملاء والديون", Icons.Filled.Person, Routes.CUSTOMERS, Danger),
                        Tile("التقارير", Icons.Filled.Star, Routes.REPORTS, Warning),
                        Tile("أقسام المحل", AppIcons.Departments, Routes.CATEGORIES, Info),
                    )
                    tiles.chunked(2).forEach { tilesInRow ->
                        Row(
                            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            tilesInRow.forEach { tile ->
                                ModuleCard(tile, Modifier.weight(1f).fillMaxHeight()) { navigate(tile.route) }
                            }
                        }
                    }
                    OutlinedCard(
                        onClick = { navigate(Routes.SETTINGS) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconTile(Icons.Filled.Settings, DarkGreen, MaterialTheme.colorScheme.primaryContainer)
                            Text("الإعدادات والنسخ الاحتياطي", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(mandatory) {
        if (mandatory) showUpdates = false
    }
    if (showUpdates && !mandatory) {
        AlertDialog(
            onDismissRequest = { showUpdates = false },
            icon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
            title = { Text("تحديث التطبيق") },
            text = { UpdateBanner(showUpToDate = true) },
            confirmButton = { TextButton(onClick = { showUpdates = false }) { Text("إغلاق") } },
        )
    }
}

@Composable
private fun SummaryPeriodPicker(selected: Period, onSelect: (Period) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            onClick = { expanded = true },
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.14f),
            contentColor = Color.White,
        ) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(selected.label, style = MaterialTheme.typography.labelLarge)
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "تغيير فترة الملخص")
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            for (period in listOf(Period.TODAY, Period.YESTERDAY, Period.WEEK, Period.MONTH)) {
                DropdownMenuItem(
                    text = { Text(period.label) },
                    onClick = {
                        expanded = false
                        onSelect(period)
                    },
                )
            }
        }
    }
}

@Composable
private fun SalesFigure(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFFB9DBD1))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"))
    }
}

@Composable
private fun AttentionRow(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.09f),
        contentColor = color,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(8.dp).background(color, CircleShape))
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

private data class Tile(val title: String, val icon: ImageVector, val route: String, val color: Color)

@Composable
private fun ModuleCard(tile: Tile, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconTile(tile.icon, tile.color, tile.color.copy(alpha = 0.10f))
                Box(Modifier.weight(1f))
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(tile.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun IconTile(icon: ImageVector, tint: Color, background: Color) {
    Box(
        Modifier.size(44.dp).background(background, MaterialTheme.shapes.small),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

/** Shows when a new version is available on GitHub and lets the user install it. */
@Composable
fun UpdateBanner(showUpToDate: Boolean = false) {
    val updater = LocalContainer.current.updater
    val state by updater.state.collectAsState()
    val scope = rememberCoroutineScope()

    var text = ""
    var actionLabel: String? = null
    var onAction: () -> Unit = {}
    when (val s = state) {
        is UpdateState.Available -> {
            text = "يتوفر إصدار جديد ${s.release.version}"
            actionLabel = "تنزيل وتثبيت"
            onAction = { scope.launch { updater.download(s.release) } }
        }
        is UpdateState.Downloading -> text = "جارِ تنزيل التحديث ${(s.progress * 100).toInt()}%"
        is UpdateState.ReadyToInstall -> {
            text = "التحديث جاهز للتثبيت (بياناتك محفوظة)"
            actionLabel = "تثبيت الآن"
            onAction = { updater.install(s.file) }
        }
        is UpdateState.Failed -> {
            text = s.message
            actionLabel = "إعادة المحاولة"
            onAction = { scope.launch { updater.check() } }
        }
        is UpdateState.Checking -> text = "جارِ التحقق من التحديثات..."
        is UpdateState.UpToDate -> text = "أنت تستخدم أحدث إصدار (${updater.currentVersion})"
        UpdateState.Idle -> {}
    }
    val hidden = state is UpdateState.Idle ||
        (!showUpToDate && (state is UpdateState.Checking || state is UpdateState.UpToDate))
    if (hidden) return

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(text, fontWeight = FontWeight.Bold)
            val s = state
            if (s is UpdateState.Available && s.release.notes.isNotBlank()) {
                Text(s.release.notes.take(400), style = MaterialTheme.typography.bodySmall)
            }
            if (s is UpdateState.Downloading) {
                LinearProgressIndicator(progress = { s.progress }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            }
            val label = actionLabel
            if (label != null) {
                TextButton(onClick = onAction) { Text(label) }
            }
        }
    }
}
