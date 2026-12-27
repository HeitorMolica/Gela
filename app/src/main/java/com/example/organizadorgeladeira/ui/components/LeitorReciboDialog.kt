package com.example.organizadorgeladeira.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.organizadorgeladeira.ui.theme.CoresApp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File

@Composable
fun LeitorReciboDialog(
    onTextoLido: (String) -> Unit,
    onFechar: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var temPermissao by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var processando by remember { mutableStateOf(false) }
    var mensagemErro by remember { mutableStateOf<String?>(null) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }
    val recognizer = remember {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    fun processarImagem(inputImage: InputImage) {
        processando = true
        mensagemErro = null
        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                processando = false
                val texto = visionText.text
                if (texto.isBlank()) {
                    mensagemErro = "Nenhum texto encontrado na imagem. Tente aproximar mais o recibo."
                } else {
                    onTextoLido(texto)
                }
            }
            .addOnFailureListener { e ->
                processando = false
                Log.e("LeitorRecibo", "Erro ao ler texto", e)
                mensagemErro = "Não foi possível ler a imagem. Tente novamente."
            }
    }

    val pedirPermissao = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedeu ->
        temPermissao = concedeu
    }

    val seletorGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputImage = InputImage.fromFilePath(context, uri)
                processarImagem(inputImage)
            } catch (e: Exception) {
                Log.e("LeitorRecibo", "Erro ao carregar foto da galeria", e)
                mensagemErro = "Erro ao abrir a foto selecionada."
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!temPermissao) {
            pedirPermissao.launch(Manifest.permission.CAMERA)
        }
    }

    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = CoresApp.CardFundo,
        title = {
            Text(
                text = "Ler recibo / nota fiscal",
                color = CoresApp.TextoPrincipal
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!temPermissao) {
                    Text(
                        text = "Permita o acesso à câmera para fotografar o recibo ou escolha uma foto da galeria.",
                        color = CoresApp.TextoSecundario
                    )
                    Button(onClick = { pedirPermissao.launch(Manifest.permission.CAMERA) }) {
                        Text("Permitir câmera")
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clipToBounds()
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                val previewView = PreviewView(ctx).apply {
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                }
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                                cameraProviderFuture.addListener({
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(previewView.surfaceProvider)
                                    }
                                    try {
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_BACK_CAMERA,
                                            preview,
                                            imageCapture
                                        )
                                    } catch (e: Exception) {
                                        Log.e("LeitorRecibo", "Erro ao abrir câmera", e)
                                    }
                                }, ContextCompat.getMainExecutor(ctx))

                                previewView
                            }
                        )

                        if (processando) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center),
                                color = CoresApp.AzulTitulo
                            )
                        }
                    }
                }

                mensagemErro?.let { erro ->
                    Text(
                        text = erro,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoresApp.VermelhoErro
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            seletorGaleria.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !processando,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Galeria")
                    }

                    if (temPermissao) {
                        Button(
                            onClick = {
                                processando = true
                                mensagemErro = null
                                val arquivoTemp = File.createTempFile("recibo_", ".jpg", context.cacheDir)
                                val outputOptions = ImageCapture.OutputFileOptions.Builder(arquivoTemp).build()

                                imageCapture.takePicture(
                                    outputOptions,
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                            try {
                                                val inputImage = InputImage.fromFilePath(
                                                    context,
                                                    Uri.fromFile(arquivoTemp)
                                                )
                                                processarImagem(inputImage)
                                            } catch (e: Exception) {
                                                processando = false
                                                mensagemErro = "Erro ao processar a foto."
                                            } finally {
                                                arquivoTemp.delete()
                                            }
                                        }

                                        override fun onError(exc: ImageCaptureException) {
                                            processando = false
                                            Log.e("LeitorRecibo", "Erro ao tirar foto", exc)
                                            mensagemErro = "Erro ao capturar foto."
                                        }
                                    }
                                )
                            },
                            enabled = !processando,
                            colors = ButtonDefaults.buttonColors(containerColor = CoresApp.AzulPrincipal),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Tirar foto")
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onFechar) {
                Text("Cancelar", color = CoresApp.AzulTitulo)
            }
        }
    )
}
