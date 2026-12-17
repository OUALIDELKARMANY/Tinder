package fr.unica.miage.komeet.ui.profile

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailScreen(
    profileId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileDetailViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(profileId) { viewModel.load(profileId) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Détail du Profil", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            val p = state.profile
            if (p == null) {
                if (state.message == null) CircularProgressIndicator()
            } else {
                AsyncImage(
                    model = p.pictureUrl,
                    contentDescription = p.firstName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                )
                Text("${p.firstName} ${p.lastName}, ${p.age} ans", style = MaterialTheme.typography.headlineSmall)
                Text("Genre : ${p.gender ?: "non renseigné"}")
                Text("Email : ${p.email ?: "non renseigné"}")
                Text("Téléphone : ${p.phone ?: "non renseigné"}")

                val loc = p.location
                val street = listOfNotNull(loc.streetNumber?.toString(), loc.streetName).joinToString(" ")
                val town = listOfNotNull(loc.postcode, loc.city).joinToString(" ")
                val address = listOfNotNull(street, town, loc.department, loc.country)
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
                Text("Adresse :\n$address")

                Button(onClick = { viewModel.like(p.id) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Liker")
                }
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${p.firstName}, ${p.age} ans, ${loc.city} (KoMeet)")
                        }
                        context.startActivity(Intent.createChooser(intent, "Partager"))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Partager") }
            }
        }
    }
}