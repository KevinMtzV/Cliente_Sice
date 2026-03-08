package com.example.cliente_sice

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClienteScreen()
        }
    }
}

@Composable
fun ClienteScreen() {
    val context = LocalContext.current
    var resultados by remember { mutableStateOf<List<String>>(emptyList()) }
    var mensajeEstado by remember { mutableStateOf("Esperando acción...") }

    // Las 4 URIs exactas que definimos en el SiceContentProvider
    val URI_KARDEX = Uri.parse("content://com.example.marsphotos.provider/kardex")
    val URI_CARGA = Uri.parse("content://com.example.marsphotos.provider/carga_academica")
    val URI_PARCIALES = Uri.parse("content://com.example.marsphotos.provider/parciales")
    val URI_FINALES = Uri.parse("content://com.example.marsphotos.provider/finales")

    // Función reutilizable para consultar cualquier tabla
    fun realizarConsulta(uri: Uri, nombreTabla: String) {
        try {
            val cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)

            if (cursor != null && cursor.moveToFirst()) {
                val listaTemporal = mutableListOf<String>()
                val indexMateria = cursor.getColumnIndex("materia")

                do {
                    val materia = if (indexMateria != -1) cursor.getString(indexMateria) else "Dato Desconocido"
                    listaTemporal.add("[$nombreTabla] Materia: $materia")
                } while (cursor.moveToNext())

                resultados = listaTemporal
                mensajeEstado = "Lectura exitosa: ${listaTemporal.size} registros en $nombreTabla."
                cursor.close()
            } else {
                resultados = emptyList()
                mensajeEstado = "El cursor de $nombreTabla está vacío o nulo."
            }
        } catch (e: SecurityException) {
            mensajeEstado = "ERROR DE SEGURIDAD: No tienes permiso de lectura."
        } catch (e: Exception) {
            mensajeEstado = "Error: ${e.message}"
        }
    }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("App Cliente: Probando Content Provider", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // BOTONES DE LECTURA (Uno para cada tabla)
        Button(onClick = { realizarConsulta(URI_KARDEX, "Kardex") }, modifier = Modifier.fillMaxWidth()) {
            Text("Consultar Kardex")
        }
        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { realizarConsulta(URI_CARGA, "Carga Académica") }, modifier = Modifier.fillMaxWidth()) {
            Text("Consultar Carga Académica")
        }
        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { realizarConsulta(URI_PARCIALES, "Parciales") }, modifier = Modifier.fillMaxWidth()) {
            Text("Consultar Parciales")
        }
        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { realizarConsulta(URI_FINALES, "Finales") }, modifier = Modifier.fillMaxWidth()) {
            Text("Consultar Finales")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = Color.Gray, thickness = 1.dp)
        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN DE PRUEBA DE ESCRITURA (Mecanismo de Seguridad)
        Button(
            onClick = {
                try {
                    val valores = ContentValues().apply {
                        put("materia", "Hackeo Avanzado 101")
                    }
                    context.contentResolver.insert(URI_KARDEX, valores)
                    mensajeEstado = "Escritura exitosa (Raro, debería estar bloqueado en el Provider)"
                } catch (e: SecurityException) {
                    mensajeEstado = "ERROR DE SEGURIDAD: No tienes permiso de escritura."
                } catch (e: UnsupportedOperationException) {
                    mensajeEstado = "Permiso concedido, PERO el Provider rechazó la escritura (Seguridad OK)."
                } catch (e: Exception) {
                    mensajeEstado = "Error: ${e.message}"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
        ) {
            Text("Probar Permiso de ESCRITURA (Insertar)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // PANTALLA DE ESTADO
        Text(text = mensajeEstado, color = if (mensajeEstado.contains("ERROR")) Color.Red else Color.Blue)

        Spacer(modifier = Modifier.height(8.dp))

        // LISTA DE RESULTADOS
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(resultados) { item ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(text = item, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}