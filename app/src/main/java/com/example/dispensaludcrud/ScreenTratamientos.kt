package com.example.dispensaludcrud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenTratamientos() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).tratamientoDao() }
    val tratamientosFlow = remember { dao.getAll() }
    val tratamientos by tratamientosFlow.collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    var medicamento by remember { mutableStateOf("") }
    var dosis by remember { mutableStateOf("") }
    var horario by remember { mutableStateOf("") }
    var editando by remember { mutableStateOf<Tratamiento?>(null) }

    fun limpiarFormulario() {
        medicamento = ""
        dosis = ""
        horario = ""
        editando = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tratamientos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            TextField(
                value = medicamento,
                onValueChange = { medicamento = it },
                label = { Text("Medicamento") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = dosis,
                onValueChange = { dosis = it },
                label = { Text("Dosis (ej. 1 tableta)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = horario,
                onValueChange = { horario = it },
                label = { Text("Horario (ej. 08:00)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (medicamento.isBlank()) return@Button
                        val actual = editando
                        coroutineScope.launch {
                            if (actual == null) {
                                dao.insert(
                                    Tratamiento(
                                        medicamento = medicamento,
                                        dosis = dosis,
                                        horario = horario
                                    )
                                )
                            } else {
                                dao.update(
                                    actual.copy(
                                        medicamento = medicamento,
                                        dosis = dosis,
                                        horario = horario
                                    )
                                )
                            }
                            limpiarFormulario()
                        }
                    }
                ) {
                    Text(if (editando == null) "Guardar" else "Actualizar")
                }
                if (editando != null) {
                    OutlinedButton(onClick = { limpiarFormulario() }) {
                        Text("Cancelar")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tratamientos, key = { it.id }) { t ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.medicamento, style = MaterialTheme.typography.titleMedium)
                                Text("Dosis: ${t.dosis}")
                                Text("Horario: ${t.horario}")
                            }
                            IconButton(onClick = {
                                medicamento = t.medicamento
                                dosis = t.dosis
                                horario = t.horario
                                editando = t
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = {
                                coroutineScope.launch {
                                    dao.delete(t)
                                    if (editando?.id == t.id) limpiarFormulario()
                                }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}