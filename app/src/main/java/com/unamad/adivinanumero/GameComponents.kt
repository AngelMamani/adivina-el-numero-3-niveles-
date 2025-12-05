package com.unamad.adivinanumero

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TituloJuego(texto: String = "Adivina el Número") {
    Text(
        text = texto,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1976D2),
        modifier = Modifier.padding(bottom = 32.dp)
    )
}

@Composable
fun MensajePista(mensaje: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mensaje,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            color = Color(0xFF424242)
        )
    }
}

@Composable
fun CampoEntrada(
    textoIngresado: String,
    onTextoCambio: (String) -> Unit,
    rango: String = "",
    enabled: Boolean = true
) {
    TextField(
        value = textoIngresado,
        onValueChange = onTextoCambio,
        label = { Text("Ingresa un número $rango") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        )
    )
}

@Composable
fun BotonesJuego(
    numeroAdivinado: Boolean,
    onAdivinar: () -> Unit,
    onNuevoJuego: () -> Unit,
    onVolver: () -> Unit
) {
    if (!numeroAdivinado) {
        Button(
            onClick = onAdivinar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Adivinar", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onVolver,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text("Volver", fontSize = 16.sp)
        }

        Button(
            onClick = onNuevoJuego,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text("Nuevo Juego", fontSize = 16.sp)
        }
    }
}

@Composable
fun ContadorIntentos(intentos: Int) {
    Text(
        text = "Intentos: $intentos",
        fontSize = 16.sp,
        color = Color(0xFF757575)
    )
}

