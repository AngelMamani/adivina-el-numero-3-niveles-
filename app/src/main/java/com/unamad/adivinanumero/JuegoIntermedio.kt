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
fun JuegoIntermedio(
    userId: String,
    username: String,
    onVolver: () -> Unit,
    onVerRanking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var numeroSecreto by remember { mutableIntStateOf(Random.nextInt(10000, 100000)) }
    var textoIngresado by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("Adivina el número de 5 dígitos") }
    var intentos by remember { mutableIntStateOf(0) }
    var numeroAdivinado by remember { mutableStateOf(false) }
    var numeroRevelado by remember { mutableStateOf(false) }
    var digitosAdivinados by remember { mutableStateOf(BooleanArray(5) { false }) }
    var digitosCorrectos by remember { mutableStateOf(CharArray(5) { '_' }) }

    fun obtenerDigitos(numero: Int): CharArray {
        return numero.toString().padStart(5, '0').toCharArray()
    }

    fun reiniciarJuego() {
        numeroSecreto = Random.nextInt(10000, 100000)
        textoIngresado = ""
        mensaje = "Adivina el número de 5 dígitos"
        intentos = 0
        numeroAdivinado = false
        numeroRevelado = false
        digitosAdivinados = BooleanArray(5) { false }
        digitosCorrectos = CharArray(5) { '_' }
    }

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
            text = "Modo: Intermedio",
            fontSize = 14.sp,
            color = Color(0xFF757575),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ContadorIntentos(intentos = intentos)

        Spacer(modifier = Modifier.height(16.dp))

        TituloJuego("Adivina el Número de 5 Dígitos")

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            obtenerDigitos(numeroSecreto).forEachIndexed { index, digito ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .background(
                            when {
                                numeroRevelado -> Color(0xFFE91E63)
                                digitosAdivinados[index] -> Color(0xFF4CAF50)
                                else -> Color.White
                            }
                        )
                        .border(2.dp, if (numeroRevelado) Color(0xFFC2185B) else Color(0xFF1976D2)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            numeroRevelado -> digito.toString()
                            digitosAdivinados[index] -> digitosCorrectos[index].toString()
                            else -> "_"
                        },
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            numeroRevelado -> Color.White
                            digitosAdivinados[index] -> Color.White
                            else -> Color(0xFF757575)
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (numeroRevelado) {
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Número revelado - Juego reiniciado",
                fontSize = 14.sp,
                color = Color(0xFFE91E63),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        MensajePista(mensaje = mensaje)

        Spacer(modifier = Modifier.height(24.dp))

        if (!numeroAdivinado) {
            CampoEntrada(
                textoIngresado = textoIngresado,
                onTextoCambio = { nuevoTexto ->
                    if (nuevoTexto.length <= 5 && nuevoTexto.all { it.isDigit() }) {
                        textoIngresado = nuevoTexto
                    }
                },
                rango = "(5 dígitos)",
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
                    mensaje = "Te rendiste. El número era: ${numeroSecreto.toString().padStart(5, '0')}"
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
                if (textoIngresado.length != 5) {
                    mensaje = "Debes ingresar exactamente 5 dígitos"
                } else {
                    val numeroIngresado = textoIngresado.toIntOrNull()
                    if (numeroIngresado == null) {
                        mensaje = "Por favor ingresa un número válido"
                    } else {
                        intentos++
                        val digitosSecretos = obtenerDigitos(numeroSecreto)
                        val digitosIngresados = obtenerDigitos(numeroIngresado)
                        var nuevosAdivinados = 0

                        digitosIngresados.forEachIndexed { index, digitoIngresado ->
                            if (digitoIngresado == digitosSecretos[index] && !digitosAdivinados[index]) {
                                digitosAdivinados[index] = true
                                digitosCorrectos[index] = digitoIngresado
                                nuevosAdivinados++
                            }
                        }

                        val totalAdivinados = digitosAdivinados.count { it }
                        
                        if (nuevosAdivinados > 0) {
                            mensaje = "¡Acertaste $nuevosAdivinados dígito(s)! Total: $totalAdivinados/5"
                        } else {
                            mensaje = "No acertaste ningún dígito. Sigue intentando"
                        }

                        if (totalAdivinados == 5) {
                            mensaje = "¡Correcto! Lo adivinaste en $intentos intento(s)"
                            numeroAdivinado = true
                            textoIngresado = ""
                            
                            scope.launch {
                                RankingRepository.saveGameResult(
                                    mode = "intermedio",
                                    userId = userId,
                                    username = username,
                                    intentos = intentos
                                )
                            }
                        } else {
                            textoIngresado = ""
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
                    reiniciarJuego()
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

