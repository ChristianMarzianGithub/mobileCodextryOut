package com.example.listmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.listmanager.ui.theme.ListManagerTheme
import androidx.compose.runtime.getValue     // ✅ needed for `by`
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ListManagerTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ChecklistScreen()
                }
            }
        }
    }
}

data class Checklist(
    val id: Long,
    val title: String,
    val items: List<ChecklistItem>
)

data class ChecklistItem(
    val id: Long,
    val content: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(modifier: Modifier = Modifier) {
    val checklists = remember { mutableStateListOf<Checklist>() }
    var nextChecklistId by rememberSaveable { mutableLongStateOf(0L) }
    var nextItemId by rememberSaveable { mutableLongStateOf(0L) }

    fun addChecklist() {
        val newChecklist = Checklist(
            id = nextChecklistId++,
            title = "",
            items = emptyList()
        )
        checklists.add(newChecklist)
    }

    fun updateChecklistTitle(id: Long, title: String) {
        val index = checklists.indexOfFirst { it.id == id }
        if (index >= 0) {
            checklists[index] = checklists[index].copy(title = title)
        }
    }

    fun removeChecklist(id: Long) {
        checklists.removeAll { it.id == id }
    }

    fun addItemToChecklist(id: Long) {
        val index = checklists.indexOfFirst { it.id == id }
        if (index >= 0) {
            val updated = checklists[index]
            val newItem = ChecklistItem(id = nextItemId++, content = "")
            checklists[index] = updated.copy(items = updated.items + newItem)
        }
    }

    fun updateItem(checklistId: Long, itemId: Long, content: String) {
        val index = checklists.indexOfFirst { it.id == checklistId }
        if (index >= 0) {
            val checklist = checklists[index]
            val items = checklist.items.map { item ->
                if (item.id == itemId) item.copy(content = content) else item
            }
            checklists[index] = checklist.copy(items = items)
        }
    }

    fun removeItem(checklistId: Long, itemId: Long) {
        val index = checklists.indexOfFirst { it.id == checklistId }
        if (index >= 0) {
            val checklist = checklists[index]
            checklists[index] = checklist.copy(items = checklist.items.filterNot { it.id == itemId })
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.lists_title)) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { addChecklist() }) {
                Text(text = "+")
            }
        }
    ) { innerPadding ->
        if (checklists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.empty_lists_message),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(checklists, key = { it.id }) { checklist ->
                    ChecklistCard(
                        checklist = checklist,
                        onTitleChange = { updateChecklistTitle(checklist.id, it) },
                        onDeleteChecklist = { removeChecklist(checklist.id) },
                        onAddItem = { addItemToChecklist(checklist.id) },
                        onUpdateItem = { itemId, content -> updateItem(checklist.id, itemId, content) },
                        onDeleteItem = { itemId -> removeItem(checklist.id, itemId) }
                    )
                }
            }
        }
    }
}

@Composable
fun ChecklistCard(
    checklist: Checklist,
    onTitleChange: (String) -> Unit,
    onDeleteChecklist: () -> Unit,
    onAddItem: () -> Unit,
    onUpdateItem: (Long, String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = checklist.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(text = stringResource(id = R.string.list_name_placeholder)) },
                label = { Text(text = stringResource(id = R.string.list_name_placeholder)) }
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                checklist.items.forEach { item ->
                    ItemRow(
                        item = item,
                        onUpdateItem = { onUpdateItem(item.id, it) },
                        onDeleteItem = { onDeleteItem(item.id) }
                    )
                }
                TextButton(onClick = onAddItem) {
                    Text(text = stringResource(id = R.string.add_item))
                }
            }
            TextButton(onClick = onDeleteChecklist) {
                Text(text = stringResource(id = R.string.delete_list))
            }
        }
    }
}

@Composable
fun ItemRow(
    item: ChecklistItem,
    onUpdateItem: (String) -> Unit,
    onDeleteItem: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = item.content,
        onValueChange = onUpdateItem,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(text = stringResource(id = R.string.item_name_placeholder)) },
        label = { Text(text = stringResource(id = R.string.item_name_placeholder)) },
        trailingIcon = {
            IconButton(onClick = onDeleteItem) {
                Icon(imageVector = Icons.Filled.Delete, contentDescription = stringResource(id = R.string.delete_item))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun ChecklistScreenPreview() {
    val previewChecklists = listOf(
        Checklist(
            id = 1L,
            title = "Groceries",
            items = listOf(
                ChecklistItem(id = 1L, content = "Milk"),
                ChecklistItem(id = 2L, content = "Eggs")
            )
        ),
        Checklist(
            id = 2L,
            title = "Hardware Store",
            items = listOf(
                ChecklistItem(id = 3L, content = "Nails"),
                ChecklistItem(id = 4L, content = "Hammer")
            )
        )
    )

    ListManagerTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(previewChecklists) { checklist ->
                    ChecklistCard(
                        checklist = checklist,
                        onTitleChange = {},
                        onDeleteChecklist = {},
                        onAddItem = {},
                        onUpdateItem = { _, _ -> },
                        onDeleteItem = {}
                    )
                }
            }
        }
    }
}
