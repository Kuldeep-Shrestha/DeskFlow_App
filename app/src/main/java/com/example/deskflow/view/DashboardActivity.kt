package com.example.deskflow.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.deskflow.R
import com.example.deskflow.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val navItems = listOf(
    "Dashboard" to DashboardIconType.Dashboard,
    "Tickets" to DashboardIconType.Ticket,
    "Announcements" to DashboardIconType.Announcement,
    "Users" to DashboardIconType.Person,
    "Settings" to DashboardIconType.Settings
)

private val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

private data class LiveTicket(
    val id: String,
    val subject: String,
    val priority: String,
    val status: String,
    val createdAtMillis: Long,
    val createdAtDisplay: String,
    val assignedTo: String
)

private data class DashboardUiState(
    val displayName: String = "Admin",
    val firstName: String = "Admin",
    val roleLabel: String = "Admin",
    val avatarInitial: String = "A",
    val tickets: List<LiveTicket> = emptyList(),
    val activities: List<ActivityItemData> = emptyList()
)

/**
 * Mobile-first Helpdesk Dashboard screen backed by live Firebase Auth and Realtime Database data.
 */
class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            DashboardScreen()
        }
    }
}

@Composable
fun DashboardScreen() {
    val isPreview = LocalInspectionMode.current
    var uiState by remember { mutableStateOf(DashboardUiState()) }

    if (!isPreview) {
        DisposableEffect(Unit) {
            val auth = FirebaseAuth.getInstance()
            val db = FirebaseDatabase.getInstance()
            val currentUser = auth.currentUser
            val uid = currentUser?.uid

            var userListener: ValueEventListener? = null
            val userRef = uid?.let { db.getReference("users").child(it) }
            if (userRef != null) {
                val listener = object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val user = snapshot.getValue(UserModel::class.java)
                        val fullName = listOfNotNull(
                            user?.fName?.takeIf { it.isNotBlank() },
                            user?.lName?.takeIf { it.isNotBlank() }
                        ).joinToString(" ")
                        val emailFallback = currentUser.email.orEmpty()
                            .substringBefore("@")
                            .replaceFirstChar { ch ->
                                if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
                            }
                        val resolvedName = fullName.ifBlank { emailFallback.ifBlank { "User" } }
                        val first = resolvedName.substringBefore(" ").ifBlank { "User" }
                        val roleText = (user?.role?.takeIf { it.isNotBlank() } ?: "User")
                            .replaceFirstChar { ch ->
                                if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
                            }
                        val initial = resolvedName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"
                        uiState = uiState.copy(
                            displayName = resolvedName,
                            firstName = first,
                            roleLabel = roleText,
                            avatarInitial = initial
                        )
                    }

                    override fun onCancelled(error: DatabaseError) = Unit
                }
                userListener = listener
                userRef.addValueEventListener(listener)
            }

            val ticketsRef = db.getReference("tickets")
            val ticketsListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val loaded = mutableListOf<LiveTicket>()
                    for (child in snapshot.children) {
                        val rawId = child.child("id").getValue(String::class.java)
                            ?: child.key.orEmpty()
                        val formattedId = if (rawId.startsWith("#")) rawId else "#$rawId"
                        val subject = child.child("subject").getValue(String::class.java).orEmpty()
                        if (subject.isBlank()) continue
                        val priority = child.child("priority").getValue(String::class.java) ?: "Low"
                        val status = child.child("status").getValue(String::class.java) ?: "Open"
                        val assignedTo = child.child("assignedTo").getValue(String::class.java)
                            ?.takeIf { it.isNotBlank() } ?: "Unassigned"
                        val createdAtMillis = parseCreatedAtMillis(child.child("createdAt").value)
                        val createdAtDisplay = formatTimestamp(createdAtMillis, child.child("createdAt").value)
                        loaded.add(
                            LiveTicket(
                                id = formattedId,
                                subject = subject,
                                priority = priority,
                                status = status,
                                createdAtMillis = createdAtMillis,
                                createdAtDisplay = createdAtDisplay,
                                assignedTo = assignedTo
                            )
                        )
                    }
                    loaded.sortByDescending { it.createdAtMillis }
                    uiState = uiState.copy(tickets = loaded)
                }

                override fun onCancelled(error: DatabaseError) = Unit
            }
            ticketsRef.addValueEventListener(ticketsListener)

            val activitiesRef = db.getReference("activities")
            val activitiesListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val loaded = mutableListOf<ActivityItemData>()
                    for (child in snapshot.children) {
                        val title = child.child("title").getValue(String::class.java).orEmpty()
                        if (title.isBlank()) continue
                        val subtitle = child.child("subtitle").getValue(String::class.java).orEmpty()
                        val millis = parseCreatedAtMillis(child.child("createdAt").value)
                        val timeText = child.child("timeAgo").getValue(String::class.java)
                            ?.takeIf { it.isNotBlank() } ?: formatRelativeTime(millis)
                        val type = child.child("type").getValue(String::class.java).orEmpty()
                        val (iconType, bg, tint) = when {
                            type.equals("resolved", ignoreCase = true) ->
                                Triple(DashboardIconType.Check, SoftGreenBg, GreenAccent)
                            type.equals("user", ignoreCase = true) ->
                                Triple(DashboardIconType.Person, SoftBlueBg, ChartBlue)
                            type.equals("assigned", ignoreCase = true) ->
                                Triple(DashboardIconType.Person, SoftPurpleBg, PurpleAccent)
                            else ->
                                Triple(DashboardIconType.Ticket, SoftBlueBg, ChartBlue)
                        }
                        loaded.add(
                            ActivityItemData(
                                title = title,
                                subtitle = subtitle,
                                timeAgo = timeText,
                                iconType = iconType,
                                iconBg = bg,
                                iconTint = tint
                            )
                        )
                    }
                    uiState = uiState.copy(activities = loaded.reversed())
                }

                override fun onCancelled(error: DatabaseError) = Unit
            }
            activitiesRef.addValueEventListener(activitiesListener)

            onDispose {
                if (userRef != null && userListener != null) {
                    userRef.removeEventListener(userListener)
                }
                ticketsRef.removeEventListener(ticketsListener)
                activitiesRef.removeEventListener(activitiesListener)
            }
        }
    }

    DashboardContent(state = uiState)
}

@Composable
private fun DashboardContent(state: DashboardUiState) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedNav by remember { mutableStateOf("Dashboard") }
    var searchQuery by remember { mutableStateOf("") }
    var showLast14Days by remember { mutableStateOf(false) }

    val totalCount = state.tickets.size
    val openCount = state.tickets.count { it.status.equals("Open", ignoreCase = true) }
    val resolvedCount = state.tickets.count { it.status.equals("Resolved", ignoreCase = true) }
    val closedCount = state.tickets.count { it.status.equals("Closed", ignoreCase = true) }

    val highCount = state.tickets.count { it.priority.equals("High", ignoreCase = true) }
    val mediumCount = state.tickets.count { it.priority.equals("Medium", ignoreCase = true) }
    val lowCount = state.tickets.count { it.priority.equals("Low", ignoreCase = true) }

    val statsCards = remember(totalCount, openCount, resolvedCount, closedCount) {
        listOf(
            StatCardData("Total Tickets", totalCount.toString(), DashboardIconType.Ticket, SoftBlueBg, ChartBlue),
            StatCardData("Open Tickets", openCount.toString(), DashboardIconType.Clock, SoftBlueBg, ChartBlue),
            StatCardData("Resolved Tickets", resolvedCount.toString(), DashboardIconType.Check, SoftGreenBg, GreenAccent),
            StatCardData("Closed Tickets", closedCount.toString(), DashboardIconType.Person, SoftPurpleBg, PurpleAccent)
        )
    }

    val daysWindow = if (showLast14Days) 14 else 7
    val overviewValues = remember(state.tickets, daysWindow) {
        computeWeeklyCounts(state.tickets, daysWindow)
    }

    val filteredTickets = remember(state.tickets, searchQuery) {
        val base = if (searchQuery.isBlank()) {
            state.tickets
        } else {
            val q = searchQuery.trim().lowercase()
            state.tickets.filter {
                it.id.lowercase().contains(q) ||
                    it.subject.lowercase().contains(q) ||
                    it.assignedTo.lowercase().contains(q) ||
                    it.priority.lowercase().contains(q) ||
                    it.status.lowercase().contains(q)
            }
        }
        base.take(5).map {
            TicketRowData(
                id = it.id,
                subject = it.subject,
                priority = it.priority,
                status = it.status,
                createdAt = it.createdAtDisplay,
                assignedTo = it.assignedTo
            )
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
                },
                onLogout = {
                    scope.launch { drawerState.close() }
                    setRememberMe(context, false)
                    FirebaseAuth.getInstance().signOut()
                    Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show()
                    context.startActivity(Intent(context, LoginActivity::class.java))
                    activity?.finish()
                }
            )
        }
    ) {
        Scaffold(
            containerColor = DashboardBg,
            topBar = {
                DashboardTopBar(
                    displayName = state.displayName,
                    roleLabel = state.roleLabel,
                    avatarInitial = state.avatarInitial,
                    hasUnread = state.activities.isNotEmpty(),
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onBellClick = {
                        val msg = if (state.activities.isEmpty()) {
                            "No new notifications"
                        } else {
                            "${state.activities.size} recent update(s)"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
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
                        text = "${timeOfDayGreeting()}, ${state.firstName}!",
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
                        StatCardItem(data = statsCards[0], modifier = Modifier.weight(1f))
                        StatCardItem(data = statsCards[1], modifier = Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCardItem(data = statsCards[2], modifier = Modifier.weight(1f))
                        StatCardItem(data = statsCards[3], modifier = Modifier.weight(1f))
                    }
                }

                TicketsOverviewCard(
                    rangeLabel = if (showLast14Days) "Last 14 days" else "Last 7 days",
                    values = overviewValues,
                    labels = weekDays,
                    hasTickets = state.tickets.isNotEmpty(),
                    onToggleRange = { showLast14Days = !showLast14Days }
                )

                TicketsByPriorityCard(
                    total = totalCount,
                    high = highCount,
                    medium = mediumCount,
                    low = lowCount
                )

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
                        QuickActionRow("Manage Tickets", DashboardIconType.Ticket) {
                            Toast.makeText(context, "Manage Tickets coming soon", Toast.LENGTH_SHORT).show()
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
                                text = if (searchQuery.isBlank()) "No tickets yet." else "No matching tickets found.",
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
                        if (state.activities.isEmpty()) {
                            Text(
                                text = "No recent activity yet.",
                                color = TextMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        } else {
                            state.activities.take(5).forEachIndexed { index, activity ->
                                ActivityMobileRow(
                                    item = activity,
                                    showDivider = index < minOf(4, state.activities.lastIndex)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun timeOfDayGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

private fun parseCreatedAtMillis(raw: Any?): Long {
    return when (raw) {
        is Long -> raw
        is Number -> raw.toLong()
        is String -> raw.toLongOrNull() ?: 0L
        else -> 0L
    }
}

private fun formatTimestamp(millis: Long, raw: Any?): String {
    if (millis > 0L) {
        val fmt = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault())
        return fmt.format(Date(millis))
    }
    return (raw as? String)?.takeIf { it.isNotBlank() } ?: "Just now"
}

private fun formatRelativeTime(millis: Long): String {
    if (millis <= 0L) return "Just now"
    val diffMins = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
    return when {
        diffMins < 1L -> "Just now"
        diffMins < 60L -> "${diffMins}m ago"
        diffMins < 1_440L -> "${diffMins / 60L}h ago"
        else -> "${diffMins / 1_440L}d ago"
    }
}

private fun computeWeeklyCounts(tickets: List<LiveTicket>, daysWindow: Int): List<Float> {
    val counts = FloatArray(7)
    val cutoff = System.currentTimeMillis() - daysWindow * 86_400_000L
    val cal = Calendar.getInstance()
    tickets.forEach { ticket ->
        if (ticket.createdAtMillis in cutoff..System.currentTimeMillis()) {
            cal.timeInMillis = ticket.createdAtMillis
            val idx = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                Calendar.SUNDAY -> 6
                else -> -1
            }
            if (idx >= 0) counts[idx] += 1f
        }
    }
    return counts.toList()
}

@Composable
private fun DashboardDrawerSheet(
    selectedItem: String,
    onSelect: (String) -> Unit,
    onLogout: () -> Unit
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

            Spacer(modifier = Modifier.weight(1f))

            HorizontalDivider(color = Color.White.copy(alpha = 0.18f))

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onLogout)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DashboardGlyph(
                        type = DashboardIconType.Logout,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Log Out",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardTopBar(
    displayName: String,
    roleLabel: String,
    avatarInitial: String,
    hasUnread: Boolean,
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
                        if (hasUnread) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-7).dp, y = 7.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(RedAccent)
                            )
                        }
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
                            text = avatarInitial,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = displayName,
                            color = TextDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = roleLabel,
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
        "Announcements" to DashboardIconType.Announcement,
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
                            text = if (label == "Announcements") "Alerts" else label,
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
    DashboardContent(state = DashboardUiState())
}
