package com.example.profildev

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profildev.ui.theme.ProfilDevTheme

// Ecran stateless : les valeurs et les actions viennent du parent.
@Composable
fun EcranProfil(
    nom: String,
    role: String,
    description: String,
    competences: List<String>,
    projets: List<Projet>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    favoriteProjectIds: List<Int>,
    onFavoriteClick: (Int) -> Unit,
    contact: String,
    disponibilite: String,
    modifier: Modifier = Modifier
) {
    // Ce fond suit le theme, y compris dans les previews
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        FicheProfil(
            nom = nom,
            role = role,
            description = description,
            competences = competences,
            projets = projets,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            showOnlyFavorites = showOnlyFavorites,
            onToggleFavoriteFilter = onToggleFavoriteFilter,
            favoriteProjectIds = favoriteProjectIds,
            onFavoriteClick = onFavoriteClick,
            contact = contact,
            disponibilite = disponibilite,
            onContacterClick = {
                // La zone de contact sera rendue interactive a l'etape suivante
            },
            onDisponibiliteClick = {
                // Pas de logique supplementaire pour le moment
            },
            // padding externe : espace autour de la fiche
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

// La fiche complete avec toutes les infos
@Composable
fun FicheProfil(
    nom: String,
    role: String,
    description: String,
    competences: List<String>,
    projets: List<Projet>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    favoriteProjectIds: List<Int>,
    onFavoriteClick: (Int) -> Unit,
    contact: String,
    disponibilite: String,
    onContacterClick: () -> Unit,
    onDisponibiliteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.large,
        modifier = modifier
    ) {
        // Le contenu peut defiler pour garder le contact accessible sous les projets
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            EnTeteProfil(nom = nom, role = role)

            Text(
                text = description,
                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)
            )

            Text(
                text = "Compétences",
                style = MaterialTheme.typography.titleLarge
            )
            // LazyRow permet de faire defiler les competences horizontalement
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(competences) { competence ->
                    Competence(nom = competence)
                }
            }

            Text(
                text = "Projets",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
            )
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text(text = "Rechercher un projet") },
                placeholder = { Text(text = "Titre, technologie, description") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onToggleFavoriteFilter,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Text(
                    text = if (showOnlyFavorites) {
                        "Afficher tous les projets"
                    } else {
                        "Afficher les favoris uniquement"
                    }
                )
            }

            Text(
                text = if (projets.size > 1) {
                    "${projets.size} projets affichés"
                } else {
                    "${projets.size} projet affiché"
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)
            )

            if (projets.isEmpty()) {
                Text(
                    text = if (showOnlyFavorites && favoriteProjectIds.isEmpty()) {
                        "Aucun favori pour le moment. Affichez tous les projets pour en ajouter."
                    } else {
                        "Aucun projet ne correspond à votre recherche."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            for (projet in projets) {
                key(projet.id) {
                    CarteProjet(
                        projet = projet,
                        estFavori = favoriteProjectIds.contains(projet.id),
                        onFavoriteClick = { onFavoriteClick(projet.id) },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
            }

            InfoSecondaire(
                titre = "Contact",
                valeur = contact,
                modifier = Modifier.padding(top = 16.dp)
            )

            ZoneDisponibilite(
                texte = disponibilite,
                onClick = onDisponibiliteClick,
                modifier = Modifier.padding(top = 12.dp)
            )

            BoutonAction(
                texte = "Me contacter",
                onClick = onContacterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        }
    }
}

// En-tete : avatar a gauche, nom et role a droite
@Composable
fun EnTeteProfil(nom: String, role: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        AvatarProfil()

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nom,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = role,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// Avatar generique : une image locale dans un fond rond
@Composable
fun AvatarProfil(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.avatar_profil),
            // L'avatar est decoratif : le nom est deja affiche juste a cote
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer),
            modifier = Modifier.size(48.dp)
        )
    }
}

// Une competence affichee comme une petite etiquette
@Composable
fun Competence(nom: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Text(
            text = nom,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// Une carte reutilisable pour chaque projet de la liste
@Composable
fun CarteProjet(
    projet: Projet,
    estFavori: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = projet.titre,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = projet.description,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = projet.technologies,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp)
            )
            OutlinedButton(
                onClick = onFavoriteClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Icon(
                    painter = painterResource(
                        if (estFavori) R.drawable.favori_plein else R.drawable.favori_vide
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (estFavori) "Retirer des favoris" else "Ajouter aux favoris")
            }
        }
    }
}

// Le champ affiche une information que l'utilisateur ne peut pas modifier
@Composable
fun InfoSecondaire(titre: String, valeur: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = valeur,
        onValueChange = {},
        label = { Text(text = titre) },
        readOnly = true,
        shape = MaterialTheme.shapes.small,
        modifier = modifier.fillMaxWidth()
    )
}

// La Surface cliquable gere elle-meme le role de bouton pour l'accessibilite
@Composable
fun ZoneDisponibilite(texte: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Text(
            text = texte,
            modifier = Modifier.padding(12.dp)
        )
    }
}

// L'icone accompagne le texte, qui annonce deja l'action au lecteur d'ecran
@Composable
fun BoutonAction(texte: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(R.drawable.icone_contact),
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = texte)
    }
}

@Preview(
    name = "Profil clair",
    showBackground = true,
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun ProfilChefDeProjetPreview() {
    ProfilDevTheme {
        EcranProfil(
            nom = "Jeevons Eya-Jr Iq",
            role = "Chef de projet IT",
            description = "Passionné de technologie et d'astronomie. Je travaille comme chef de projet IT chez Laval Europe.",
            competences = listOf("Gestion de projet", "Kotlin", "Git", "CI/CD", "Docker"),
            projets = projetsDuProfil(),
            searchQuery = "",
            onSearchQueryChange = {},
            showOnlyFavorites = false,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = emptyList(),
            onFavoriteClick = {},
            contact = "linkedin.com/in/jeevons-e-3660a7297",
            disponibilite = "Ouvert aux échanges sur de nouveaux projets"
        )
    }
}

@Preview(
    name = "Profil sombre",
    showBackground = true,
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun ProfilFullStackPreview() {
    ProfilDevTheme {
        EcranProfil(
            nom = "Camille Martin",
            role = "Développeuse full-stack",
            description = "Je travaille sur des applis web de A à Z, du back au front. J'aime quand le code est simple à relire.",
            competences = listOf("JavaScript", "React", "Node.js", "PostgreSQL"),
            projets = listOf(
                Projet(
                    id = 3,
                    titre = "Portfolio (exemple)",
                    description = "Un site pour présenter des projets web.",
                    technologies = "JavaScript, React"
                )
            ),
            searchQuery = "",
            onSearchQueryChange = {},
            showOnlyFavorites = false,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = emptyList(),
            onFavoriteClick = {},
            contact = "camille.martin@exemple.fr",
            disponibilite = "Pas disponible en ce moment"
        )
    }
}
