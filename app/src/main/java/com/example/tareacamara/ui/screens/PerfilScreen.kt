package com.example.tareacamara.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import com.example.tareacamara.ui.components.ImagenInteligente
import com.example.tareacamara.viewmodel.PerfilViewModel
import java.io.File
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PerfilScreen(){

    val perfilViewModel: PerfilViewModel = viewModel()

    val contexto = LocalContext.current

    var tienePermisoCamara by remember { mutableStateOf(false) }

    val uri by perfilViewModel.imagenUri.collectAsState()
    var fotoUri by remember{ mutableStateOf<Uri?>(null) }


    val launcherPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        tienePermisoCamara = isGranted
    }


    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uriSeleccionada ->
        perfilViewModel.actualizarDesdeGaleria(uriSeleccionada)
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if(exito) perfilViewModel.actualizarDesdeCamara(fotoUri)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement =   Arrangement.Center
    ) {
        ImagenInteligente(uri)

        Spacer(Modifier.height(24.dp))

        Button(onClick = {launcherGaleria.launch("image/*")}) {
            Text("Seleccionar desde Galeria")
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (tienePermisoCamara) {
                    val archivo = crearArchivoImagen(contexto)
                    val uriTemp = FileProvider.getUriForFile(
                        contexto,
                        "${contexto.packageName}.provider",
                        archivo
                    )
                    fotoUri = uriTemp
                    launcherCamara.launch(uriTemp)
                } else {
                    launcherPermisoCamara.launch(android.Manifest.permission.CAMERA)
                }
            }
        ) {
            Text("Tomar foto con camara")
        }
    }
}

fun crearArchivoImagen(context: Context): File {
    val directorio = context.getExternalFilesDir("Pictures")
    return File.createTempFile("perfil_", ".jpg", directorio)
}