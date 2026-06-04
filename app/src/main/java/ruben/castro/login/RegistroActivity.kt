package ruben.castro.login

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import ruben.castro.login.ui.theme.LoginTheme
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class RegistroActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoginTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantallaRegistro(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaRegistro(modifier: Modifier = Modifier) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contra by remember { mutableStateOf("") }
    var verificarContra by remember { mutableStateOf("") }
    var fechaNac by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance("https://login-2b764-default-rtdb.firebaseio.com")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Registro de Usuario", fontSize = 24.sp)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = contra,
            onValueChange = { contra = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = verificarContra,
            onValueChange = { verificarContra = it },
            label = { Text("Verificar contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = fechaNac,
            onValueChange = { fechaNac = it },
            label = { Text("Fecha de nacimiento (dd/mm/aaaa)") },
            placeholder = { Text("Ej: 01/01/2000") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (cargando) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    val correoLimpio = correo.trim()
                    val fechaNacLimpia = fechaNac.trim()

                    if (nombre.isBlank() || correoLimpio.isBlank() || contra.isBlank() || verificarContra.isBlank() || fechaNacLimpia.isBlank()) {
                        Toast.makeText(context, "Error: Ningún campo puede quedar vacío", Toast.LENGTH_SHORT).show()
                    } else if (contra != verificarContra) {
                        Toast.makeText(context, "Error: Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                    } else {
                        try {
                            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                            val fecha = LocalDate.parse(fechaNacLimpia, formatter)
                            val hoy = LocalDate.now()
                            val edad = Period.between(fecha, hoy).years
                            
                            if (edad < 18) {
                                Toast.makeText(context, "Error: Debes ser mayor de 18 años", Toast.LENGTH_SHORT).show()
                            } else {
                                cargando = true
                                auth.createUserWithEmailAndPassword(correoLimpio, contra)
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            val userId = auth.currentUser?.uid
                                            val nuevoUsuario = Usuario(
                                                username = nombre,
                                                email = correoLimpio,
                                                birthdate = fechaNacLimpia,
                                                edad = edad
                                            )
                                            if (userId != null) {
                                                database.getReference("usuarios").child(userId)
                                                    .setValue(nuevoUsuario)
                                                    .addOnSuccessListener {
                                                        cargando = false
                                                        Toast.makeText(context, "Registro exitoso", Toast.LENGTH_LONG).show()
                                                        (context as? ComponentActivity)?.finish()
                                                    }
                                                    .addOnFailureListener { e ->
                                                        cargando = false
                                                        Toast.makeText(context, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
                                                    }
                                            }
                                        } else {
                                            cargando = false
                                            Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                            }
                        } catch (e: DateTimeParseException) {
                            Toast.makeText(context, "Error: Formato de fecha inválido (dd/mm/aaaa)", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrarse")
            }
        }
    }
}
