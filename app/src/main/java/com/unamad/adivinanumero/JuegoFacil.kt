package com.unamad.adivinanumero

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import kotlinx.coroutines.launch

@Composable
fun JuegoFacil(
    userId: String,
    username: String,
    onVolver: () -> Unit,
    onVerRanking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var numeroSecreto by remember { mutableIntStateOf(Random.nextInt(1, 101)) }
    var textoIngresado by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("Adivina el número (1-100)") }
    var intentos by remember { mutableIntStateOf(0) }
    var numeroAdivinado by remember { mutableStateOf(false) }
    var numeroRevelado by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD))
            .imePadding()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Modo: Fácil",
            fontSize = 14.sp,
            color = Color(0xFF757575),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ContadorIntentos(intentos = intentos)

        Spacer(modifier = Modifier.height(16.dp))

        TituloJuego("Adivina el Número")

        Spacer(modifier = Modifier.height(16.dp))

        if (numeroRevelado) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(Color(0xFFE91E63))
                    .border(3.dp, Color(0xFFC2185B))
                    .padding(horizontal = 8.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Número revelado",
                        fontSize = 16.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = numeroSecreto.toString(),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Número revelado - Juego reiniciado",
                fontSize = 14.sp,
                color = Color(0xFFE91E63),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        MensajePista(mensaje = mensaje)

        Spacer(modifier = Modifier.height(24.dp))

        if (!numeroAdivinado) {
            CampoEntrada(
                textoIngresado = textoIngresado,
                onTextoCambio = { textoIngresado = it },
                rango = "(1-100)",
                enabled = !numeroRevelado
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onVerRanking,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Text("Ver Ranking", fontSize = 14.sp)
            }
        }

        if (!numeroAdivinado && !numeroRevelado) {
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = {
                    numeroRevelado = true
                    mensaje = "Te rendiste. El número era: $numeroSecreto"
                    textoIngresado = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE91E63)
                )
            ) {
                Text("Me Rindo (Soy cabro)", fontSize = 16.sp, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!numeroAdivinado && !numeroRevelado) {
            Button(
                onClick = {
                val numeroIngresado = textoIngresado.toIntOrNull()
                if (numeroIngresado == null) {
                    mensaje = "Por favor ingresa un número válido"
                } else if (numeroIngresado < 1 || numeroIngresado > 100) {
                    mensaje = "El número debe estar entre 1 y 100"
                } else {
                    intentos++
                    when {
                        numeroIngresado < numeroSecreto -> {
                            mensaje = "Más alto"
                        }
                        numeroIngresado > numeroSecreto -> {
                            mensaje = "Más bajo"
                        }
                        else -> {
                            mensaje = "¡Correcto! Lo adivinaste en $intentos intento(s)"
                            numeroAdivinado = true
                            textoIngresado = ""
                            
                            scope.launch {
                                RankingRepository.saveGameResult(
                                    mode = "facil",
                                    userId = userId,
                                    username = username,
                                    intentos = intentos
                                )
                            }
                        }
                    }
                }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !numeroRevelado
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
                onClick = {
                    numeroSecreto = Random.nextInt(1, 101)
                    textoIngresado = ""
                    mensaje = "Adivina el número (1-100)"
                    intentos = 0
                    numeroAdivinado = false
                    numeroRevelado = false
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Nuevo Juego", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

