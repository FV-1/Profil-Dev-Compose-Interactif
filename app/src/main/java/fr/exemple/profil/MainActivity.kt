package fr.exemple.profil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private val couleursClaires = lightColorScheme(
    primary = Color(0xFF215B51),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC9EEE1),
    onPrimaryContainer = Color(0xFF10382E),
    secondaryContainer = Color(0xFFC9EEE1),
    onSecondaryContainer = Color(0xFF10382E),
    background = Color(0xFFF0F4F1),
    onBackground = Color(0xFF182620),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF182620),
    surfaceVariant = Color(0xFFE2EBE5),
    onSurfaceVariant = Color(0xFF42534C),
    outline = Color(0xFF65786D),
    error = Color(0xFFB3261E)
)

private val couleursSombres = darkColorScheme(
    primary = Color(0xFF9CD7C6),
    onPrimary = Color(0xFF07372E),
    primaryContainer = Color(0xFF244C42),
    onPrimaryContainer = Color(0xFFD0F3E7),
    secondaryContainer = Color(0xFF244C42),
    onSecondaryContainer = Color(0xFFD0F3E7),
    background = Color(0xFF121B17),
    onBackground = Color(0xFFE2EDE6),
    surface = Color(0xFF1F2A24),
    onSurface = Color(0xFFE2EDE6),
    surfaceVariant = Color(0xFF304139),
    onSurfaceVariant = Color(0xFFC2D2C8),
    outline = Color(0xFF92A69A),
    error = Color(0xFFF2B8B5)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThemeProfil {
                ConteneurProfil()
            }
        }
    }
}

@Composable
private fun ThemeProfil(sombre: Boolean = isSystemInDarkTheme(), contenu: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (sombre) couleursSombres else couleursClaires,
        content = contenu
    )
}

@Composable
private fun ConteneurProfil(viewModel: ProfilViewModel = viewModel()) {
    val etat by viewModel.etat.collectAsState()
    EcranProfil(
        profil = camille,
        projetsAffiches = etat.projetsAffiches,
        recherche = etat.recherche,
        favorisUniquement = etat.favorisUniquement,
        idsFavoris = etat.idsFavoris,
        onRechercheChange = viewModel::modifierRecherche,
        onFiltreFavorisClick = viewModel::basculerFiltreFavoris,
        onFavoriClick = viewModel::basculerFavori,
        onContact = {
            // Une future version pourra ouvrir un client de messagerie.
        }
    )
}

@Composable
private fun EcranProfil(
    profil: Profil,
    projetsAffiches: List<Projet>,
    recherche: String,
    favorisUniquement: Boolean,
    idsFavoris: Set<Int>,
    onRechercheChange: (String) -> Unit,
    onFiltreFavorisClick: () -> Unit,
    onFavoriClick: (Int) -> Unit,
    onContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier) { margesSysteme ->
        Box(
            modifier = Modifier.fillMaxWidth().padding(margesSysteme),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { EnteteProfil(profil) }
                item { TitreSection("Compétences") }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(profil.competences) { competence -> Pastille(competence) }
                    }
                }
                item { TitreSection("Projets") }
                item { ChampRecherche(recherche, onRechercheChange) }
                item {
                    BarreFiltre(
                        nombreAffiches = projetsAffiches.size,
                        favorisUniquement = favorisUniquement,
                        onFiltreFavorisClick = onFiltreFavorisClick
                    )
                }
                if (projetsAffiches.isEmpty()) {
                    item { MessageListeVide(favorisUniquement) }
                }
                items(projetsAffiches, key = { it.id }) { projet ->
                    CarteProjet(
                        projet = projet,
                        favori = projet.id in idsFavoris,
                        onFavoriClick = { onFavoriClick(projet.id) }
                    )
                }
                item { TitreSection("Contact") }
                item { ZoneContact(profil, onContact) }
            }
        }
    }
}

@Composable
private fun EnteteProfil(profil: Profil, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Image(
                        painter = painterResource(R.drawable.avatar_camille),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.BottomEnd).size(16.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Box(Modifier.padding(3.dp)) {
                            Surface(
                                modifier = Modifier.size(10.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                content = {}
                            )
                        }
                    }
                }
                Column {
                    Text(
                        profil.nom,
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        profil.role,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(profil.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Pastille(profil.disponibilite)
        }
    }
}

@Composable
private fun TitreSection(titre: String, modifier: Modifier = Modifier) {
    Text(
        text = titre,
        modifier = modifier.padding(top = 6.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun Pastille(texte: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            texte,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun ChampRecherche(
    recherche: String,
    onRechercheChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = recherche,
        onValueChange = onRechercheChange,
        singleLine = true,
        label = { Text("Rechercher un projet") },
        placeholder = { Text("Titre ou technologie") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (recherche.isNotEmpty()) {
                IconButton(onClick = { onRechercheChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Effacer la recherche")
                }
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun BarreFiltre(
    nombreAffiches: Int,
    favorisUniquement: Boolean,
    onFiltreFavorisClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (nombreAffiches > 1) "$nombreAffiches projets affichés" else "$nombreAffiches projet affiché",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FilterChip(
            selected = favorisUniquement,
            onClick = onFiltreFavorisClick,
            label = { Text("Favoris uniquement") },
            leadingIcon = {
                Icon(
                    imageVector = if (favorisUniquement) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        )
    }
}

@Composable
private fun MessageListeVide(favorisUniquement: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = if (favorisUniquement) {
            "Aucun projet favori ne correspond à la recherche."
        } else {
            "Aucun projet ne correspond à la recherche."
        },
        modifier = modifier.fillMaxWidth().padding(vertical = 12.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun CarteProjet(
    projet: Projet,
    favori: Boolean,
    onFavoriClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(projet.titre, style = MaterialTheme.typography.titleSmall)
                Text(
                    projet.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    projet.technologies.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onFavoriClick) {
                Icon(
                    imageVector = if (favori) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (favori) {
                        "Retirer ${projet.titre} des favoris"
                    } else {
                        "Ajouter ${projet.titre} aux favoris"
                    },
                    tint = if (favori) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun ZoneContact(profil: Profil, onContact: () -> Unit, modifier: Modifier = Modifier) {
    var contactVisible by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = { contactVisible = !contactVisible }, modifier = Modifier.fillMaxWidth()) {
            Text(if (contactVisible) "Masquer les informations de contact" else "Afficher les informations de contact")
        }
        if (contactVisible) {
            OutlinedTextField(
                value = profil.email,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = { Text("Adresse e-mail") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = profil.localisation,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = { Text("Localisation") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onContact, modifier = Modifier.fillMaxWidth()) {
                Text("Contacter Camille")
            }
        }
    }
}

@Preview(name = "Tous les projets, aucun favori", widthDp = 390, heightDp = 1100, showBackground = true)
@Composable
private fun ApercuTousLesProjets() {
    val etat = ProfilUiState(projets = projetsCamille)
    ThemeProfil(sombre = false) {
        EcranProfil(
            profil = camille,
            projetsAffiches = etat.projetsAffiches,
            recherche = etat.recherche,
            favorisUniquement = etat.favorisUniquement,
            idsFavoris = etat.idsFavoris,
            onRechercheChange = {},
            onFiltreFavorisClick = {},
            onFavoriClick = {},
            onContact = {}
        )
    }
}

@Preview(name = "Recherche Kotlin, favoris uniquement", widthDp = 390, heightDp = 1100, showBackground = true)
@Composable
private fun ApercuRechercheFavoris() {
    val etat = ProfilUiState(
        projets = projetsCamille,
        recherche = "Kotlin",
        favorisUniquement = true,
        idsFavoris = setOf(1, 3, 4)
    )
    ThemeProfil(sombre = true) {
        EcranProfil(
            profil = camille,
            projetsAffiches = etat.projetsAffiches,
            recherche = etat.recherche,
            favorisUniquement = etat.favorisUniquement,
            idsFavoris = etat.idsFavoris,
            onRechercheChange = {},
            onFiltreFavorisClick = {},
            onFavoriClick = {},
            onContact = {}
        )
    }
}
