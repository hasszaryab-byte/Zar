package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.core.GlobalMarkets
import com.example.core.SupportedCurrency
import com.example.model.AccountRole
import com.example.model.NexoraScreen
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun ProfileScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    onNavigate: (NexoraScreen) -> Unit,
    onSignOut: () -> Unit
) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()

    var displayName by remember(profile) { mutableStateOf(profile?.displayName ?: vm.currentUserDisplayName) }
    var businessName by remember(profile) { mutableStateOf(profile?.businessName ?: "") }
    var bio by remember(profile) { mutableStateOf(profile?.bio ?: "") }
    var role by remember(profile) { mutableStateOf(AccountRole.safeValueOf(profile?.role)) }
    var country by remember(profile, prefs) { mutableStateOf(profile?.country ?: prefs.marketCountry) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(
            title = strings.profile,
            subtitle = vm.currentUserEmail.ifBlank { "VERIFIED GOOGLE ACCOUNT" }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = NexoraTheme.extras.cyan, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(displayName, style = MaterialTheme.typography.titleLarge)
                            StatusPill(
                                if (vm.isAdminUser) "ADMIN • ${role.name}" else role.name,
                                if (vm.isAdminUser) NexoraTheme.extras.rose else NexoraTheme.extras.cyan
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text("Business / Store Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Bio / Company Focus") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Account Role", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccountRole.entries.forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.label) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Primary Market", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        GlobalMarkets.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { c ->
                                    FilterChip(selected = country == c, onClick = { country = c }, label = { Text(c, maxLines = 1) }, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    GradientButton(
                        text = "Save Profile",
                        onClick = {
                            vm.saveProfile(
                                displayName = displayName,
                                businessName = businessName,
                                role = role.name,
                                country = country,
                                currencyCode = prefs.currency,
                                language = prefs.language,
                                bio = bio
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "save_profile_button"
                    )
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(8.dp)) {
                    ProfileMenuRow("Payment History (Test Mode)", Icons.Filled.CreditCard) { onNavigate(NexoraScreen.PAYMENT_HISTORY) }
                    ProfileMenuRow(strings.settings, Icons.Filled.Settings) { onNavigate(NexoraScreen.SETTINGS) }
                    ProfileMenuRow(strings.support, Icons.Filled.HelpOutline) { onNavigate(NexoraScreen.HELP_SUPPORT) }
                    if (vm.isAdminUser) {
                        ProfileMenuRow(strings.admin, Icons.Filled.AdminPanelSettings) { onNavigate(NexoraScreen.ADMIN_DASHBOARD) }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NexoraTheme.extras.rose),
                    border = BorderStroke(1.dp, NexoraTheme.extras.rose.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOut, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = NexoraTheme.extras.cyan, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Text("→", color = NexoraTheme.extras.subtleText)
    }
}

@Composable
fun SettingsScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    onBack: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = strings.settings, subtitle = "THEME, CURRENCY & LANGUAGE", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Futuristic Dark Mode", style = MaterialTheme.typography.titleMedium)
                            Text("Deep navy & glowing blue/violet aesthetic", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                        }
                        Switch(
                            checked = prefs.darkMode,
                            onCheckedChange = { vm.setDarkMode(it) },
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Language (Multilingual / RTL Ready)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = prefs.language == "en",
                            onClick = { vm.setLanguage("en") },
                            label = { Text("English") },
                            modifier = Modifier.testTag("lang_en_chip")
                        )
                        FilterChip(
                            selected = prefs.language == "ur",
                            onClick = { vm.setLanguage("ur") },
                            label = { Text("اردو (Urdu)") },
                            modifier = Modifier.testTag("lang_ur_chip")
                        )
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Display Currency", style = MaterialTheme.typography.titleMedium)
                    Text("Live FX rate architecture (USD base conversions)", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SupportedCurrency.entries.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { curr ->
                                    FilterChip(
                                        selected = prefs.currency == curr.code,
                                        onClick = { vm.setCurrency(curr.code) },
                                        label = { Text("${curr.symbol} ${curr.code}") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenSupport) {
                    Text("Platform & Payment Setup Guide", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Android, Pakistan payment test mode, and global expansion architecture notes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexoraTheme.extras.subtleText
                    )
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    vm: NexoraViewModel,
    currency: SupportedCurrency,
    onBack: () -> Unit
) {
    if (!vm.isAdminUser) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            NexoraTopBar(title = "Admin Dashboard", onBack = onBack)
            GlassCard(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = NexoraTheme.extras.rose)
                Spacer(Modifier.height(8.dp))
                Text("Protected Administrator Area", style = MaterialTheme.typography.titleLarge)
                Text("Only verified platform administrators can access moderation, commissions, and user controls.", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
            }
        }
        return
    }

    val users by vm.adminUsers.collectAsStateWithLifecycle()
    val products by vm.adminProducts.collectAsStateWithLifecycle()
    val services by vm.adminServices.collectAsStateWithLifecycle()
    val orders by vm.adminOrders.collectAsStateWithLifecycle()
    val settings by vm.platformSettings.collectAsStateWithLifecycle()

    var tab by remember { mutableIntStateOf(0) }
    var commText by remember(settings) { mutableStateOf(settings.commissionPercent.toString()) }
    var announcement by remember(settings) { mutableStateOf(settings.announcement) }
    var maintenance by remember(settings) { mutableStateOf(settings.maintenanceMode) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = "Admin Dashboard", subtitle = "VERIFIED ADMIN CONTROL PANEL", onBack = onBack)

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Listings (${products.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Orders (${orders.size})") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Users (${users.size})") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Settings") })
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tab) {
                0 -> {
                    items(products, key = { it.id }) { p ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(p.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${p.sellerName} • ${currency.formatFromUsd(p.priceUsd)}", style = MaterialTheme.typography.bodySmall)
                                }
                                StatusPill(p.approvalStatus, if (p.approvalStatus == "APPROVED") NexoraTheme.extras.emerald else NexoraTheme.extras.amber)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { vm.approveProduct(p.id, true) }) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Approve")
                                }
                                OutlinedButton(onClick = { vm.approveProduct(p.id, false) }) {
                                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reject")
                                }
                            }
                        }
                    }
                    items(services, key = { "svc_${it.id}" }) { s ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text("[SERVICE] ${s.title}", style = MaterialTheme.typography.titleSmall)
                                    Text("${s.sellerName} • ${currency.formatFromUsd(s.priceUsd)}", style = MaterialTheme.typography.bodySmall)
                                }
                                StatusPill(s.approvalStatus, if (s.approvalStatus == "APPROVED") NexoraTheme.extras.emerald else NexoraTheme.extras.amber)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { vm.approveService(s.id, true) }) { Text("Approve") }
                                OutlinedButton(onClick = { vm.approveService(s.id, false) }) { Text("Reject") }
                            }
                        }
                    }
                }
                1 -> {
                    items(orders, key = { it.id }) { o ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("#${o.id.take(6).uppercase()} • ${o.itemsSummary}", style = MaterialTheme.typography.titleSmall)
                            Text("${o.buyerName} • ${o.paymentMethod} • ${currency.formatFromUsd(o.totalUsd)}", style = MaterialTheme.typography.bodySmall)
                            StatusPill(o.status, NexoraTheme.extras.cyan)
                        }
                    }
                }
                2 -> {
                    items(users, key = { it.id }) { u ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(u.displayName, style = MaterialTheme.typography.titleSmall)
                            Text("${u.email} • ${u.country} • ${u.currency}", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                            StatusPill(u.role, NexoraTheme.extras.violet)
                        }
                    }
                }
                3 -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Platform Governance", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(value = commText, onValueChange = { commText = it }, label = { Text("Commission Rate (%)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = announcement, onValueChange = { announcement = it }, label = { Text("Global Announcement Banner") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Maintenance Mode", modifier = Modifier.weight(1f))
                                Switch(checked = maintenance, onCheckedChange = { maintenance = it })
                            }
                            Spacer(Modifier.height(12.dp))
                            GradientButton(
                                text = "Save Platform Settings",
                                onClick = {
                                    vm.savePlatformSettings(commText.toDoubleOrNull() ?: 5.0, maintenance, announcement)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    onBack: () -> Unit
) {
    val tickets by vm.supportTickets.collectAsStateWithLifecycle()
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = strings.support, subtitle = "FAQ & TICKET DESK", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Submit a Support Ticket", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("How can we help?") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    GradientButton(
                        text = "Send Ticket",
                        onClick = {
                            vm.submitSupportTicket(subject, message) {
                                subject = ""
                                message = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "submit_support_button"
                    )
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Quick Architecture Guide", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("• Payments: JazzCash, Easypaisa, Bank Transfer PK, Visa, Mastercard, and PayPal run in TEST_MODE until live merchant credentials are configured server-side.", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                    Text("• AI Assistant: Powered by Firebase AI Logic with App Check — zero client-side API key needed.", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                    Text("• Cloud Data: Synced in real time to Firebase Firestore under per-user security rules.", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                }
            }

            if (tickets.isNotEmpty()) {
                item { Text("Your Tickets (${tickets.size})", style = MaterialTheme.typography.titleLarge) }
                items(tickets, key = { it.id }) { t ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(t.subject, style = MaterialTheme.typography.titleSmall)
                            StatusPill(t.status, NexoraTheme.extras.cyan)
                        }
                        Text(t.message, style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                    }
                }
            }
        }
    }
}
