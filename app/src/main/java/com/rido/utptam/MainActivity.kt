package com.rido.utptam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rido.utptam.ui.theme.UTPTAMTheme

data class WasteItem(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val imageResId: Int? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UTPTAMTheme {
                EcoSortApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoSortApp() {
    var wasteList by remember {
        mutableStateOf(
            listOf(
                WasteItem(1, "Kulit Pisang", "Organik", "Kulit pisang yang mudah terurai dan bisa dijadikan pupuk kompos.", R.drawable.kulit_pisang),
                WasteItem(2, "Botol Minuman", "Anorganik", "Botol plastik bekas yang bisa didaur ulang menjadi biji plastik.", R.drawable.botol_minuman),
                WasteItem(3, "Baterai", "B3", "Baterai mengandung bahan kimia berbahaya, harus dibuang ke tempat penampungan khusus.", R.drawable.baterai),
                WasteItem(4, "Kaleng", "Anorganik", "Kaleng logam yang dapat didaur ulang berkali-kali tanpa mengurangi kualitasnya.", R.drawable.kaleng),
                WasteItem(5, "Sampah Medis", "B3", "Limbah medis dari rumah tangga seperti masker atau perban bekas.", R.drawable.sampah_medis)
            )
        )
    }

    var selectedItem by remember { mutableStateOf<WasteItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EcoSort", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Spacer(modifier = Modifier.height(4.dp))
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(wasteList) { item ->
                    WasteCard(item = item, onClick = { selectedItem = item })
                }
            }
        }

        if (selectedItem != null) {
            DetailDialog(item = selectedItem!!, onDismiss = { selectedItem = null })
        }

        if (showAddDialog) {
            AddWasteDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { newItem ->
                    wasteList = wasteList + newItem.copy(id = wasteList.size + 1)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun WasteCard(item: WasteItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.imageResId != null) {
                Image(
                    painter = painterResource(id = item.imageResId),
                    contentDescription = item.name,
                    modifier = Modifier
                        .size(80.dp)
                        .padding(4.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🗑️", fontSize = 40.sp)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = item.name, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when(item.category.lowercase()) {
                        "organik" -> MaterialTheme.colorScheme.primaryContainer
                        "b3" -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = item.category, 
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = when(item.category.lowercase()) {
                            "organik" -> MaterialTheme.colorScheme.onPrimaryContainer
                            "b3" -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DetailDialog(item: WasteItem, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Mengerti")
            }
        },
        title = { Text(text = item.name, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                if (item.imageResId != null) {
                    Image(
                        painter = painterResource(id = item.imageResId),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Text(text = "Kategori: ${item.category}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = item.description, lineHeight = 20.sp)
            }
        }
    )
}

@Composable
fun AddWasteDialog(onDismiss: () -> Unit, onAdd: (WasteItem) -> Unit) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Sampah Baru", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name, 
                    onValueChange = { name = it }, 
                    label = { Text("Nama Sampah") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category, 
                    onValueChange = { category = it }, 
                    label = { Text("Kategori (Contoh: Organik)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description, 
                    onValueChange = { description = it }, 
                    label = { Text("Deskripsi") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    if (name.isNotBlank() && category.isNotBlank()) {
                        onAdd(WasteItem(0, name, category, description))
                    }
                },
                enabled = name.isNotBlank() && category.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
