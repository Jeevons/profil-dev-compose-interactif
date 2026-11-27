package com.example.profildev

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Ce petit etat concerne uniquement l'affichage de cette zone.
@Composable
fun ContactProfil(
    contact: String,
    disponibilite: String,
    modifier: Modifier = Modifier
) {
    var contactVisible by rememberSaveable {
        mutableStateOf(false)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        BoutonAction(
            texte = if (contactVisible) "Masquer le contact" else "Afficher le contact",
            onClick = { contactVisible = !contactVisible },
            modifier = Modifier.fillMaxWidth()
        )

        if (contactVisible) {
            InfoSecondaire(
                titre = "Contact",
                valeur = contact,
                modifier = Modifier.padding(top = 12.dp)
            )
            ZoneDisponibilite(
                texte = disponibilite,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}
