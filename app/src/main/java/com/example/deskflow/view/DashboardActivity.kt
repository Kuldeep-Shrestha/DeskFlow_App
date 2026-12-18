package com.example.deskflow.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.deskflow.R
import kotlinx.coroutines.launch

private val navItems = listOf(
    "Dashboard" to DashboardIconType.Dashboard,
    "Tickets" to DashboardIconType.Ticket,
    "New Ticket" to DashboardIconType.NewTicket,
    "Announcements" to DashboardIconType.Announcement,
    "Users" to DashboardIconType.Person,
    "Settings" to DashboardIconType.Settings
)

private val sampleStats = listOf(
    StatCardData("Total Tickets", "24", "↑ 20%", DashboardIconType.Ticket, SoftBlueBg, ChartBlue),
    StatCardData("Open Tickets", "8", "↑ 14%", DashboardIconType.Clock, SoftBlueBg, ChartBlue),
    StatCardData("Resolved Tickets", "14", "↓ 27%", DashboardIconType.Check, SoftGreenBg, GreenAccent),
    StatCardData("Average Response Time", "2h 36m", "↓ 32%", DashboardIconType.Person, SoftPurpleBg, PurpleAccent)
)

private val sampleTickets = listOf(
    TicketRowData("#TKT-001", "Unable to access my account", "High", "Open", "Apr 28, 2025 10:24 AM", "Unassigned"),
    TicketRowData("#TKT-002", "Software installation request", "Medium", "In Progress", "Apr 28, 2025 09:12 AM", "Sarah Khan"),
    TicketRowData("#TKT-003", "Forgot password", "High", "Open", "Apr 27, 2025 04:45 PM", "Mike Chen"),
    TicketRowData("#TKT-004", "Feature request: dark mode", "Low", "Resolved", "Apr 27, 2025 02:17 PM", "Priya Sharma"),
    TicketRowData("#TKT-005", "Billing inquiry", "Medium", "In Progress", "Apr 26, 2025 11:03 AM", "David Wilson")
)

private val sampleActivities = listOf(
    ActivityItemData("Ticket #TKT-004 was resolved", "Feature request: dark mode", "2h ago", DashboardIconType.Check, SoftGreenBg, GreenAccent),
    ActivityItemData("New user registered", "john.doe@example.com", "4h ago", DashboardIconType.Person, SoftBlueBg, ChartBlue),
    ActivityItemData("Ticket #TKT-002 updated", "Status changed to In Progress", "5h ago", DashboardIconType.Ticket, SoftBlueBg, ChartBlue),
    ActivityItemData("User assigned", "Ticket #TKT-003 assigned to Mike Chen", "6h ago", DashboardIconType.Person, SoftPurpleBg, PurpleAccent),
    ActivityItemData("Ticket #TKT-001 created", "Unable to access my account", "8h ago", DashboardIconType.Ticket, SoftBlueBg, ChartBlue)
)

/**
 * Mobile-first Helpdesk Dashboard screen for Android phones.
 */
class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DashboardScreen()
        }
    }
}

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedNav by remember { mutableStateOf("Dashboard") }
    var searchQuery by remember { mutableStateOf("") }
    var showLast14Days by remember { mutableStateOf(false) }

    val filteredTickets = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            sampleTickets
        } else {
            val q = searchQuery.trim().lowercase()
            sampleTickets.filter {
                it.id.lowercase().contains(q) ||
                    it.subject.lowercase().contains(q) ||
                    it.assignedTo.lowercase().contains(q) ||
                    it.priority.lowercase().contains(q) ||
                    it.status.lowercase().contains(q)
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DashboardDrawerSheet(
                selectedItem = selectedNav,
                onSelect = { item ->
                    selectedNav = item
                    scope.launch { drawerState.close() }
                    if (item != "Dashboard") {
                        Toast.makeText(context, "$item screen coming soon", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    ) {
        Scaffold(
            containerColor = DashboardBg,
            topBar = {
                DashboardTopBar(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onBellClick = {
                        Toast.makeText(context, "No new notifications", Toast.LENGTH_SHORT).show()
                    }
                )
            },
            bottomBar = {
                DashboardBottomBar(
                    selected = selectedNav,
                    onSelect = { item ->
                        selectedNav = item
                        if (item != "Dashboard") {
                            Toast.makeText(context, "$item screen coming soon", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DashboardSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )

                Column {
                    Text(
                        text = "Good morning, Kuldeep!",
                        color = TextDark,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Here's what's happening with your helpdesk today.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCardItem(data = sampleStats[0], modifier = Modifier.weight(1f))
                        StatCardItem(data = sampleStats[1], modifier = Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCardItem(data = sampleStats[2], modifier = Modifier.weight(1f))
                        StatCardItem(data = sampleStats[3], modifier = Modifier.weight(1f))
                    }
                }

                TicketsOverviewCard(
                    rangeLabel = if (showLast14Days) "Last 14 days" else "Last 7 days",
                    values = if (showLast14Days) {
                        listOf(6f, 9f, 12f, 10f, 14f, 11f, 15f)
                    } else {
                        listOf(8f, 11f, 8f, 11f, 12f, 10f, 13f)
                    },
                    labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
                    onToggleRange = { showLast14Days = !showLast14Days }
                )

                TicketsByPriorityCard()

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Quick Actions",
                            color = TextDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        QuickActionRow("Create New Ticket", DashboardIconType.Ticket) {
                            Toast.makeText(context, "Create New Ticket coming soon", Toast.LENGTH_SHORT).show()
                        }
                        QuickActionRow("Manage Users", DashboardIconType.Person) {
                            Toast.makeText(context, "Manage Users coming soon", Toast.LENGTH_SHORT).show()
                        }
                        QuickActionRow("View Announcements", DashboardIconType.Announcement) {
                            Toast.makeText(context, "Announcements coming soon", Toast.LENGTH_SHORT).show()
                        }
                        QuickActionRow("Settings", DashboardIconType.Settings) {
                            Toast.makeText(context, "Settings coming soon", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Tickets",
                                color = TextDark,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "View All",
                                color = LinkBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable {
                                    Toast.makeText(context, "All tickets view coming soon", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (filteredTickets.isEmpty()) {
                            Text(
                                text = "No matching tickets found.",
                                color = TextMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        } else {
                            filteredTickets.forEachIndexed { index, ticket ->
                                TicketMobileRow(
                                    ticket = ticket,
                                    showDivider = index < filteredTickets.lastIndex
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Recent Activity",
                            color = TextDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        sampleActivities.forEachIndexed { index, activity ->
                            ActivityMobileRow(
                                item = activity,
                                showDivider = index < sampleActivities.lastIndex
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardDrawerSheet(
    selectedItem: String,
    onSelect: (String) -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color.Transparent,
        modifier = Modifier.width(260.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(BrandBlueMid, BrandBlueDark)
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_deskflow_headset),
                    contentDescription = "DeskFlow logo",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "DeskFlow",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            navItems.forEach { (label, iconType) ->
                val isSelected = label == selectedItem
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) Color.White.copy(alpha = 0.16f) else Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable { onSelect(label) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DashboardGlyph(
                            type = iconType,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTopBar(
    onMenuClick: () -> Unit,
    onBellClick: () -> Unit
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onMenuClick),
                        contentAlignment = Alignment.Center
                    ) {
                        DashboardGlyph(type = DashboardIconType.Menu, tint = TextDark, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_deskflow_headset),
                        contentDescription = "DeskFlow",
                        tint = BrandBlueMid,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "DeskFlow",
                        color = TextDark,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBellClick),
                        contentAlignment = Alignment.Center
                    ) {
                        DashboardGlyph(type = DashboardIconType.Bell, tint = TextLabel, modifier = Modifier.size(20.dp))
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-7).dp, y = 7.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(RedAccent)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BrandBlueMid),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "K",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = "Kuldeep Shrestha",
                            color = TextDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Admin",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
            HorizontalDivider(color = BorderLight)
        }
    }
}

@Composable
private fun DashboardSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardGlyph(
                type = DashboardIconType.Search,
                tint = TextPlaceholder,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search tickets, users, or keywords...",
                        color = TextPlaceholder,
                        fontSize = 13.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = TextDark, fontSize = 13.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DashboardBottomBar(
    selected: String,
    onSelect: (String) -> Unit
) {
    val bottomItems = listOf(
        "Dashboard" to DashboardIconType.Dashboard,
        "Tickets" to DashboardIconType.Ticket,
        "New Ticket" to DashboardIconType.NewTicket,
        "Users" to DashboardIconType.Person,
        "Settings" to DashboardIconType.Settings
    )
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = BorderLight)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomItems.forEach { (label, iconType) ->
                    val active = label == selected
                    val tint = if (active) BrandBlueMid else TextMuted
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelect(label) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        DashboardGlyph(type = iconType, tint = tint, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (label == "New Ticket") "New" else label,
                            color = tint,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun DashboardPhonePreview() {
    DashboardScreen()
}
