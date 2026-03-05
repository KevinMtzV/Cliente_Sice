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

    // Las URIs exactas que definimos en tu Content Provider original
    val URI_KARDEX = Uri.parse("content://com.example.marsphotos.provider/kardex")

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("App Cliente: Probando Content Provider", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN 1: PRUEBA DE LECTURA
        Button(
            onClick = {
                try {
                    // Usamos el ContentResolver para hacer la consulta
                    val cursor: Cursor? = context.contentResolver.query(
                        URI_KARDEX, null, null, null, null
                    )

                    if (cursor != null && cursor.moveToFirst()) {
                        val listaTemporal = mutableListOf<String>()
                        // Iteramos sobre los resultados.
                        // OJO: Cambia "Materia" por el nombre real de la columna en tu base de datos (Room)
                        val indexMateria = cursor.getColumnIndex("materia")

                        do {
                            val materia = if (indexMateria != -1) cursor.getString(indexMateria) else "Dato"
                            listaTemporal.add("Materia encontrada: $materia")
                        } while (cursor.moveToNext())

                        resultados = listaTemporal
                        mensajeEstado = "Lectura exitosa: ${listaTemporal.size} registros."
                        cursor.close()
                    } else {
                        resultados = emptyList()
                        mensajeEstado = "El cursor está vacío o nulo."
                    }
                } catch (e: SecurityException) {
                    mensajeEstado = "ERROR DE SEGURIDAD: No tienes permiso de lectura."
                } catch (e: Exception) {
                    mensajeEstado = "Error: ${e.message}"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Probar Permiso de LECTURA (Consultar Kardex)")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // BOTÓN 2: PRUEBA DE ESCRITURA
        Button(
            onClick = {
                try {
                    val valores = ContentValues().apply {
                        put("materia", "Hackeo Avanzado 101")
                    }
                    // Intentamos insertar
                    context.contentResolver.insert(URI_KARDEX, valores)
                    mensajeEstado = "Escritura exitosa (Raro, debería estar bloqueado en el Provider)"
                } catch (e: SecurityException) {
                    mensajeEstado = "ERROR DE SEGURIDAD: No tienes permiso de escritura."
                } catch (e: UnsupportedOperationException) {
                    // Si recuerdas, lanzamos esta excepción en el Provider para el método insert
                    mensajeEstado = "Permiso concedido, PERO el Provider rechazó la escritura (UnsupportedOperation)."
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

        Spacer(modifier = Modifier.height(16.dp))

        // LISTA DE RESULTADOS
        LazyColumn {
            items(resultados) { item ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(text = item, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}