package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SampleCatalog
import com.example.core.SupportedCurrency
import com.example.model.ServiceListing
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.NexoraImage
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun ServicesScreen(
    vm: NexoraViewModel,
    currency: SupportedCurrency,
    onBack: () -> Unit,
    onOpenService: (ServiceListing) -> Unit
) {
    val services by vm.marketplaceServices.collectAsStateWithLifecycle()
    var selectedCat by remember { mutableStateOf("All") }

    val filtered = remember(services, selectedCat) {
        services.filter { selectedCat == "All" || it.category.equals(selectedCat, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NexoraTopBar(
            title = "Services",
            subtitle = "GLOBAL AGENCIES & EXPERTS • ${currency.code}",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SampleCatalog.serviceCategories.forEach { cat ->
                FilterChip(
                    selected = selectedCat == cat,
                    onClick = { selectedCat = cat },
                    label = { Text(cat) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { svc ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_card_${svc.id}"),
                    onClick = { onOpenService(svc) },
                    borderColor = NexoraTheme.extras.violet.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    NexoraImage(
                        svc.imageKey,
                        svc.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusPill(svc.category.uppercase(), NexoraTheme.extras.violet)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = NexoraTheme.extras.amber, modifier = Modifier.size(14.dp))
                            Text(" ${svc.rating} (${svc.reviewCount})", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(svc.title, style = MaterialTheme.typography.titleLarge)
                    Text(svc.sellerName, style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        svc.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = NexoraTheme.extras.subtleText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                currency.formatFromUsd(svc.priceUsd),
                                style = MaterialTheme.typography.titleLarge,
                                color = NexoraTheme.extras.cyan,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = NexoraTheme.extras.subtleText, modifier = Modifier.size(13.dp))
                                Text(" ${svc.deliveryDays} days delivery", style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.subtleText)
                            }
                        }
                        GradientButton(
                            text = "View & Book",
                            onClick = { onOpenService(svc) },
                            modifier = Modifier.height(44.dp)
                        )
                    }
                }
            }
        }
    }
}
