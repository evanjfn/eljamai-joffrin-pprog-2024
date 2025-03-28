package fr.team92.pprog2024

import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import android.content.Context
import android.net.Uri
import android.util.Log
import android.provider.OpenableColumns
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import fr.team92.pprog2024.prolog.PrologConsole
import fr.team92.pprog2024.ui.components.ActivityForm
import fr.team92.pprog2024.ui.components.PersonForm

sealed class Screen(val route: String, val label: String, val icon: @Composable () -> Unit) {
    object Console : Screen("console", "Console", { Icon(Icons.Default.Edit, contentDescription = "Console") })
    object Persons : Screen("persons", "Personnes", { Icon(Icons.Default.Person, contentDescription = "Personnes") })
    object Activities : Screen("activities", "Activités", { Icon(Icons.Default.DateRange, contentDescription = "Activités") })
}

class MainActivity : ComponentActivity() {

    private val messages = mutableStateListOf<String>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoreMessages()
        setContent {
            MaterialTheme {
                MainScreen(messages)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        saveMessages()
    }

    private fun saveMessages() {
        val sharedPreferences = getSharedPreferences("console_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().putStringSet("consoleMessages", messages.toSet()).apply()
    }


    private fun restoreMessages() {
        val sharedPreferences = getSharedPreferences("console_prefs", Context.MODE_PRIVATE)
        val savedMessages = sharedPreferences.getStringSet("consoleMessages", emptySet())?.toList() ?: emptyList()
        messages.clear()
        messages.addAll(savedMessages)
    }

}

@Composable
fun MainScreen(messages: MutableList<String>) {
    val navController = rememberNavController()
    val screens = listOf(Screen.Console, Screen.Persons, Screen.Activities)
    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentRoute = currentRoute(navController)
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { screen.icon() },
                        label = { Text(screen.label) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationRoute!!) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Console.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Console.route) { ConsoleScreen(messages) }
            composable(Screen.Persons.route) { PersonsScreen() }
            composable(Screen.Activities.route) { ActivitiesScreen() }
        }
    }
}

@Composable
fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}

@Composable
fun ConsoleScreen(messages: MutableList<String>) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val prologConsole = remember { PrologConsole() }

    // Uri du fichier sélectionné
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Launcher pour sélectionner un fichier texte
    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        selectedUri = uri
    }

    // Lorsque le fichier esr selectionné, on charge son contenu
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
                    val result = prologConsole.loadFileContent(content)
                    messages.removeAt(messages.size - 1)
                    messages.add(result)
                } else {
                    messages.removeAt(messages.size - 1)
                    messages.add("Le fichier est vide ou illisible.")
                }
            } else {
                messages.add("Le fichier sélectionné n'est pas valide (.pl).")
            }
            // réinitialise selectedUri après traitement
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
                    val result = prologConsole.query(inputText)
                    messages.add("?- $inputText")
                    messages.add(result)
                    inputText = ""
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
                    prologConsole.reset()
                    messages.clear()

                    val sharedPreferences = context.getSharedPreferences("console_prefs", Context.MODE_PRIVATE)
                    sharedPreferences.edit().clear().apply()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Réinitialiser Console")
            }
        }
    }
}

@Composable
fun PersonsScreen() {
    val persons = remember { mutableStateListOf<MutableMap<String, String>>() }
    var showDialog by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Personnes", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(persons) { person ->
                PersonRow(person) { persons.remove(person) }
            }
        }
        Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Ajouter une personne")
        }
    }
    if (showDialog) {
        PersonForm(
            onDismiss = { showDialog = false },
            onSave = { newPerson ->
                persons.add(newPerson)
                showDialog = false
            }
        )
    }
}

@Composable
fun PersonRow(person: MutableMap<String, String>, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = person["name"] ?: "Inconnu",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Âge : ${person["age"] ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Budget : ${person["budget"] ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                person["disponibilites"]?.let {
                    Text(
                        text = "Disponibilités : $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Supprimer"
                )
            }
        }
    }
}

@Composable
fun ActivitiesScreen() {
    val activities = remember { mutableStateListOf<MutableMap<String, String>>() }
    var showDialog by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Activités", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(activities) { activity ->
                ActivityRow(activity) { activities.remove(activity) }
            }
        }
        Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Ajouter une activité")
        }
    }
    if (showDialog) {
        ActivityForm(
            onDismiss = { showDialog = false },
            onSave = { newActivity ->
                activities.add(newActivity)
                showDialog = false
            }
        )
    }
}

@Composable
fun ActivityRow(activity: MutableMap<String, String>, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = activity["name"] ?: "Inconnue",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Prix : ${activity["price"] ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Durée : ${activity["duree"] ?: "-"}h",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = "Créneaux : ${activity["creneaux"] ?: "-"}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Intensité : ${activity["intensite"] ?: "-"}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Lieu : ${activity["lieu"] ?: "-"}",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Supprimer"
                )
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