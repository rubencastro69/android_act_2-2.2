package ruben.castro.login

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.database
import ruben.castro.login.ui.theme.LoginTheme

class PrincipalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val uid = Firebase.auth.currentUser?.uid ?: ""
        // Forzamos el uso de la URL correcta de tu proyecto
        val database = Firebase.database("https://login-2b764-default-rtdb.firebaseio.com")
        val myRef = database.getReference("usuarios").child(uid)

        setContent {
            LoginTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        uid = uid,
                        myRef = myRef,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(uid: String, myRef: DatabaseReference, modifier: Modifier = Modifier) {
    var nombre by remember { mutableStateOf("Cargando...") }
    var correo by remember { mutableStateOf("Cargando...") }
    var edad by remember { mutableStateOf("Cargando...") }
    var fechaNac by remember { mutableStateOf("Cargando...") }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        Log.d("FIREBASE", "Intentando leer UID: $uid")
        myRef.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                Log.d("FIREBASE", "Datos encontrados: ${snapshot.value}")
                nombre = snapshot.child("username").value?.toString() ?: "Sin nombre"
                correo = snapshot.child("email").value?.toString() ?: "Sin correo"
                edad = snapshot.child("edad").value?.toString() ?: "Sin edad"
                fechaNac = snapshot.child("birthdate").value?.toString() ?: "Sin fecha"
            } else {
                Log.d("FIREBASE", "El nodo del usuario no existe en la BD")
                nombre = "Usuario no registrado en BD"
                correo = Firebase.auth.currentUser?.email ?: "Sin correo"
                edad = "-"
                fechaNac = "-"
            }
        }.addOnFailureListener {
            Log.e("FIREBASE", "Error detallado: ${it.localizedMessage}")
            nombre = "Error: ${it.localizedMessage}"
            correo = "Verificar conexión"
            edad = "0"
            fechaNac = "-"
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "BIENVENIDO",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = nombre,
            fontSize = 30.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Correo: $correo",
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Fecha de Nacimiento: $fechaNac",
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Edad: $edad años",
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(onClick = {
            Firebase.auth.signOut()
            (context as? Activity)?.finish()
        }) {
            Text(text = "Cerrar Sesión")
        }
    }
}
