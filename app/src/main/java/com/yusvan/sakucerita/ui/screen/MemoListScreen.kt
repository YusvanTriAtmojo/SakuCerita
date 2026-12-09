
package com.yusvan.sakucerita.ui.screen

import com.yusvan.sakucerita.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.filled.Settings
import coil.compose.AsyncImage
import com.yusvan.sakucerita.data.local.MemoEntity
import com.yusvan.sakucerita.ui.viewmodel.MemoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoListScreen(
    viewModel: MemoViewModel,
    onTambahMemo: () -> Unit,
    onMemoClick: (MemoEntity) -> Unit,
    onPengaturanKeamanan: () -> Unit
) {
    val memoList by viewModel.memoList.collectAsState()
    val jenisMemoList = listOf(
        "Semua" to R.string.all,
        "Umum" to R.string.category_general,
        "Kegiatan" to R.string.category_activity,
        "Vacation" to R.string.category_vacation,
        "Lainnya" to R.string.category_other
    )

    var selectedFilter by remember 
    {
        mutableStateOf("Semua")
    }

    var searchQuery by remember 
    {
        mutableStateOf("")
    }

    val filteredMemoList = remember(
        memoList,
        selectedFilter,
        searchQuery
    ) {
        memoList.filter 
        { memo ->
            val sesuaiKategori =
                selectedFilter == "Semua" || memo.jenisMemo == selectedFilter

            val query = searchQuery.trim()

            val sesuaiPencarian =
                query.isEmpty() ||
                    memo.judul.contains(query, ignoreCase = true) ||
                    memo.teks.contains(query, ignoreCase = true) ||
                    memo.jenisMemo.contains(query, ignoreCase = true)

            sesuaiKategori && sesuaiPencarian
        }
    }

    val selectedFilterResource = jenisMemoList
        .firstOrNull { it.first == selectedFilter }
        ?.second ?: R.string.all

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTambahMemo,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_memo)
                )
            }
        }
    ) { 
        paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            AnimatedFormBackground(modifier = Modifier.fillMaxSize())

            Column(modifier = Modifier.fillMaxSize()) 
            {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 20.dp,
                            end = 16.dp,
                            top = 20.dp,
                            bottom = 8.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "SakuCerita",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    IconButton(onClick = onPengaturanKeamanan) 
                    {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Pengaturan keamanan",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {searchQuery = it},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 8.dp
                        ),
                    placeholder = {Text(stringResource(R.string.search_memo))},
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.search)
                        )
                    },
                    trailingIcon = 
                    {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {searchQuery = ""}) 
                            {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = stringResource(R.string.clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(17.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 4.dp,
                            bottom = 8.dp
                        ),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    items(jenisMemoList) 
                    { (jenis, resourceId) ->
                        FilterChip(
                            selected = selectedFilter == jenis,
                            onClick = {selectedFilter = jenis},

                            label = {
                                Text(
                                    text = stringResource(resourceId),
                                    fontWeight = if (selectedFilter == jenis) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    }
                                )
                            },

                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),

                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == jenis,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 6.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            stringResource(R.string.search_results)
                        } else {
                            stringResource(selectedFilterResource)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(
                            R.string.memo_count,
                            filteredMemoList.size
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                when {
                    memoList.isEmpty() -> 
                    {
                        EmptyMemoContent(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f)
                        )
                    }

                    filteredMemoList.isEmpty() -> 
                    {
                        EmptyFilterContent(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            searchQuery = searchQuery
                        )
                    }
                    else -> 
                    {
                        MemoList(
                            memoList = filteredMemoList,
                            onMemoClick = onMemoClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun EmptyMemoContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.no_memo),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = stringResource(R.string.empty_memo_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )
    }
}


@Composable
private fun EmptyFilterContent(
    modifier: Modifier = Modifier,
    searchQuery: String
) {
    val isSearching = searchQuery.isNotBlank()

    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(38.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = if (isSearching) {
                stringResource(R.string.memo_not_found)
            } else {
                stringResource(R.string.no_memo)
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = if (isSearching) {
                stringResource(R.string.try_another_keyword)
            } else {
                stringResource(R.string.empty_category_description)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )
    }
}


@Composable
private fun MemoList(
    memoList: List<MemoEntity>,
    onMemoClick: (MemoEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = 100.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        items(
            items = memoList,
            key = { it.id }
        ) { memo ->
            MemoItem(
                memo = memo,
                onClick = {onMemoClick(memo)}
            )
        }
    }
}


@Composable
private fun MemoItem(
    memo: MemoEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            if (!memo.fotoPath.isNullOrBlank()) {
                AsyncImage(
                    model = memo.fotoPath,
                    contentDescription = stringResource(
                        R.string.memo_photo_description,
                        memo.judul
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = 24.dp,
                                topEnd = 24.dp
                            )
                        ),
                    contentScale = ContentScale.Crop
                )
            } 
            else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = stringResource(R.string.no_photo),
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = kategoriMemo(memo.jenisMemo),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = memo.judul,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = memo.teks,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = formatTanggal(memo.tanggal),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


@Composable
private fun kategoriMemo(jenisMemo: String): String {
    return when (jenisMemo) {
        "Umum" -> stringResource(R.string.category_general)
        "Kegiatan" -> stringResource(R.string.category_activity)
        "Vacation" -> stringResource(R.string.category_vacation)
        "Lainnya" -> stringResource(R.string.category_other)
        else -> jenisMemo
    }
}

private fun formatTanggal(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "dd MMM yyyy, HH:mm",
        Locale.getDefault()
    )
    return formatter.format(Date(timestamp))
}
