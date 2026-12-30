package com.example.mintly_kotlin.features.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mintly_kotlin.R
import com.example.mintly_kotlin.core.ui.components.CardItem
import com.example.mintly_kotlin.core.ui.components.MintlyTopBar
import com.example.mintly_kotlin.core.ui.components.SearchField
import com.example.mintly_kotlin.core.ui.components.toEuros
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import com.example.mintly_kotlin.data.CardCondition
import com.example.mintly_kotlin.data.CollectionItem
import android.content.Context
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CollectionScreen(
    toHome: () -> Unit,
    viewModel: CollectionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            MintlyTopBar(
                title = stringResource(R.string.my_collection),
                onBack = toHome,
                actions = {
                    FilledTonalIconButton(onClick = {}) {
                        Icon(Icons.Default.Tune, contentDescription = stringResource(R.string.filters))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.isOffline) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(stringResource(R.string.offline_notice),
                        color = MaterialTheme.colorScheme.error)
                }
            }
            if (state.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Text(
                        stringResource(R.string.total_value),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        state.totalAmount.toEuros(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                SearchField(
                    value = state.text,
                    onValueChange = viewModel::changeText,
                    placeholder = stringResource(R.string.search_collection)
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.cards_count, state.items.size),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        stringResource(R.string.sort_value_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            itemsIndexed(state.items, key = { _, item -> item.localId }) { index, item ->
                if (index >= state.items.size - 3) {
                    LaunchedEffect(state.items.size) {
                        viewModel.loadNextPage()
                    }
                }
                Column {
                    CardItem(card = item.card, onClick = {})
                    CollectionItemControls(
                        item = item,
                        onLess = { viewModel.changeQuantity(item, -1) },
                        onMore = { viewModel.changeQuantity(item, 1) },
                        onCondition = { viewModel.changeCondition(item) },
                        onRemove = { viewModel.removeItem(item) },
                        onShare = { shareCard(context, item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionItemControls(
    item: CollectionItem,
    onLess: () -> Unit,
    onMore: () -> Unit,
    onCondition: () -> Unit,
    onRemove: () -> Unit,
    onShare: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onLess, enabled = item.quantity > 1) {
                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.remove_one))
            }
            Text("x${item.quantity}", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onMore) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_one))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCondition) {
                Text(conditionLabel(item.condition))
            }
            TextButton(onClick = onRemove) {
                Text(stringResource(R.string.remove))
            }
        }
        TextButton(onClick = onShare) {
            Text(stringResource(R.string.share))
        }
    }
}

@Composable
private fun conditionLabel(condition: String): String {
    return when (CardCondition.entries.firstOrNull { it.name == condition }) {
        CardCondition.MINT -> stringResource(R.string.condition_mint)
        CardCondition.NEAR_MINT -> stringResource(R.string.condition_near_mint)
        CardCondition.EXCELLENT -> stringResource(R.string.condition_excellent)
        CardCondition.GOOD -> stringResource(R.string.condition_good)
        CardCondition.PLAYED -> stringResource(R.string.condition_played)
        CardCondition.POOR -> stringResource(R.string.condition_poor)
        null -> condition
    }
}

private fun shareCard(context: Context, item: CollectionItem) {
    val price = item.card.price?.toEuros() ?: context.getString(R.string.no_price)
    val message = context.getString(
        R.string.share_card_message,
        item.card.name,
        item.card.rarity,
        price
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(
        Intent.createChooser(intent, context.getString(R.string.share_card_title))
    )
}