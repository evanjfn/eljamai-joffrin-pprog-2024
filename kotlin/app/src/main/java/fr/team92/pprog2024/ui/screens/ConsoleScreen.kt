package fr.team92.pprog2024.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import fr.team92.pprog2024.prolog.PrologConsole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.content.edit

@Composable
fun ConsoleScreen(messages: MutableList<String>) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // Création asynchrone de PrologConsole
    val prologConsoleState = produceState<PrologConsole?>(initialValue = null) {
        value = PrologConsole.create()
    }
    val prologConsole = prologConsoleState.value

    // Si la connexion n'est pas encore établie, on affiche un message de chargement
    if (prologConsole == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Connexion au serveur en cours...")
        }
        return
    }

    LaunchedEffect(prologConsole) {
        // On ajoute un message de bienvenue
        messages.add(prologConsole.getWelcomeMessage())
    }

    // Uri du fichier sélectionné
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Launcher pour sélectionner un fichier texte
    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        selectedUri = uri
    }

    // Lorsque le fichier est sélectionné, on charge son contenu
    LaunchedEffect(selectedUri) {
        selectedUri?.let { uri ->
            val fileName = context.getFileName(uri)
            if (fileName?.endsWith(".pl") == true || fileName?.endsWith(".txt") == true) {
                messages.add("?- ['$fileName'].")
                messages.add("Chargement du fichier en cours...")
                isLoading = true

                val content = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                }

                if (!content.isNullOrBlank()) {
                    // On encapsule le contenu dans la commande load_file('...contenu...')
                    val command = "load_file(${content.quoteForProlog()})."
                    val result = prologConsole.loadFileContent(command)
                    messages.removeAt(messages.size - 1)
                    messages.add(result)
                } else {
                    messages.removeAt(messages.size - 1)
                    messages.add("Le fichier est vide ou illisible.")
                }
            } else {
                messages.add("Le fichier sélectionné n'est pas valide (.pl).")
            }
            // On réinitialise selectedUri après traitement
            selectedUri = null
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Console", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            LazyColumn(modifier = Modifier.padding(8.dp)) {
                items(messages) { message ->
                    Text(message)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Entrez une commande") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (inputText.isNotBlank()) {
                    scope.launch {
                        val result = prologConsole.query(inputText)
                        messages.add("?- $inputText")
                        messages.add(result)
                        inputText = ""
                    }
                }
            }) { Text("Envoyer") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            // Bouton d'importation
            Button(
                onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Importer fichier (.pl)")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    scope.launch {
                        val resetResult = prologConsole.reset()
                        messages.clear()
                        messages.add(resetResult)
                        val sharedPreferences = context.getSharedPreferences("console_prefs", Context.MODE_PRIVATE)
                        sharedPreferences.edit { clear() }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Réinitialiser la console")
            }

        }
    }
}

fun Context.getFileName(uri: Uri): String? {
    var name: String? = null
    contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && nameIndex != -1) {
            name = cursor.getString(nameIndex)
        }
    }
    return name
}

// Extension pour convertir une chaîne en littéral Prolog en échappant les apostrophes.
fun String.quoteForProlog(): String {
    return "'" + this.replace("\\", "\\\\")
        .replace("\n", "\\n")
        .replace("'", "\\'") + "'"
}

