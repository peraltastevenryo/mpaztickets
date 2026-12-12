package com.example.mpaztickets.ui

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.rememberAsyncImagePainter
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.mpaztickets.data.Ticket
import com.example.mpaztickets.util.fotoAModel
import com.example.mpaztickets.ui.componentes.EtiquetaEstado
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleTicketScreen(
    viewModel: TicketViewModel,
    usuarioViewModel: UsuarioViewModel,
    ticketId: Int,
    rolUsuario: String,
    onVolverAtras: () -> Unit
) {
    var ticket by remember { mutableStateOf<Ticket?>(null) }

    val context = LocalContext.current

    var estadoSeleccionado by remember { mutableStateOf("") }
    var expandedEstado by remember { mutableStateOf(false) }

    var responsableSeleccionado by remember { mutableStateOf("") }
    var expandedResponsable by remember { mutableStateOf(false) }
    var mostrarImagenAmpliada by remember { mutableStateOf(false) }
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val listaResponsables by usuarioViewModel.listaResponsables.collectAsState(initial = emptyList())

    val rolLimpio = rolUsuario.lowercase().trim()
    val esResponsable = rolLimpio == "responsable"
    val esAdmin = rolLimpio == "administrador" || rolLimpio == "admin"

    val estadosPosibles =
        listOf("Pendiente", "Revisado", "Asignado", "En Proceso", "Solucionado", "Cerrado")

    LaunchedEffect(ticketId) {
        val encontrado = viewModel.obtenerTicketPorId(ticketId)
        ticket = encontrado
        if (encontrado != null) {
            estadoSeleccionado = encontrado.estado
            responsableSeleccionado = encontrado.responsable ?: ""
        }
    }

    if (mostrarImagenAmpliada && !ticket?.fotoProblema.isNullOrEmpty()) {
        Dialog(
            onDismissRequest = { mostrarImagenAmpliada = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { mostrarImagenAmpliada = false },
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                val imagePainter =
                    rememberAsyncImagePainter(model = Uri.parse(ticket?.fotoProblema))
                Image(
                    painter = imagePainter,
                    contentDescription = "Foto ampliada",
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85.dp.value),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }

    if (mostrarDialogoEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminar = false },
            title = { Text("Eliminar ticket") },
            text = { Text("¿Seguro que deseas eliminar el ticket #$ticketId?") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogoEliminar = false
                    viewModel.eliminarTicket(ticketId) { eliminado ->
                        if (eliminado) {
                            Toast.makeText(context, "Ticket eliminado", Toast.LENGTH_SHORT).show()
                            onVolverAtras()
                        } else {
                            Toast.makeText(context, "No se pudo eliminar", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEliminar = false }) {
                    Text("Cancelar")
                }
            })
    }
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(text = "Detalle del Ticket", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            if (ticket == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val currentTicket = ticket!!

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Ticket #${currentTicket.id}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = currentTicket.titulo, style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        EtiquetaEstado(estado = currentTicket.estado)
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Descripcion:",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = currentTicket.descripcion,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Categoria: ${currentTicket.categoria}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Ubicacion: ${currentTicket.ubicacion}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Prioridad: ${currentTicket.prioridad}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Solicitante: ${currentTicket.solicitante}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Responsable actual: ${currentTicket.responsable ?: "Sin asignar"}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))

                        if (esAdmin) {
                            Text(
                                text = "Asignar a Responsable:",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            ExposedDropdownMenuBox(
                                expanded = expandedResponsable,
                                onExpandedChange = { expandedResponsable = !expandedResponsable },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = if (responsableSeleccionado.isEmpty()) "Seleccionar responsable" else responsableSeleccionado,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Responsable") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedResponsable
                                        )
                                    },
                                    modifier = Modifier
                                        .menuAnchor(
                                            MenuAnchorType.PrimaryNotEditable, true
                                        )
                                        .fillMaxWidth()
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedResponsable,
                                    onDismissRequest = { expandedResponsable = false }) {
                                    if (listaResponsables.isEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text("No hay usuarios responsables creados") },
                                            onClick = { expandedResponsable = false })
                                    } else {
                                        listaResponsables.forEach { usuarioResp ->
                                            DropdownMenuItem(
                                                text = { Text(usuarioResp.nombre) },
                                                onClick = {
                                                    expandedResponsable = false
                                                    viewModel.asignarResponsableATicket(
                                                        currentTicket, usuarioResp.nombre
                                                    )
                                                    ticket = currentTicket.copy(
                                                        responsable = usuarioResp.nombre,
                                                        estado = "Asignado"
                                                    )
                                                })
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (esResponsable) {
                            Text(
                                text = "Actualizar Estado:",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            ExposedDropdownMenuBox(
                                expanded = expandedEstado,
                                onExpandedChange = { expandedEstado = !expandedEstado },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = estadoSeleccionado,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Estado") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedEstado
                                        )
                                    },
                                    modifier = Modifier
                                        .menuAnchor(
                                            MenuAnchorType.PrimaryNotEditable, true
                                        )
                                        .fillMaxWidth()
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedEstado,
                                    onDismissRequest = { expandedEstado = false }) {
                                    estadosPosibles.forEach { opcion ->
                                        DropdownMenuItem(text = { Text(opcion) }, onClick = {
                                            estadoSeleccionado = opcion
                                            expandedEstado = false
                                            val ticketActualizado =
                                                currentTicket.copy(estado = opcion)
                                            viewModel.actualizarTicket(ticketActualizado)
                                            ticket = ticketActualizado
                                        })
                                    }
                                }
                            }
                        } else if (!esAdmin) {
                            Text(
                                text = "Estado actual: ${currentTicket.estado}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        if (!currentTicket.fotoProblema.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Evidencia fotografica (toca para ampliar):",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            val imagePainter =
                                rememberAsyncImagePainter(model = Uri.parse(currentTicket.fotoProblema))
                            Image(
                                painter = imagePainter,
                                contentDescription = "Foto del problema",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                                    .clip(RoundedCornerShape(16.dp)) // bordes redondeados
                                    .clickable { mostrarImagenAmpliada = true },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (esAdmin && ticket != null) {
                Button(
                    onClick = { mostrarDialogoEliminar = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eliminar ticket")
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            OutlinedButton(
                onClick = onVolverAtras, modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver Atras")
            }
        }
    }
}
