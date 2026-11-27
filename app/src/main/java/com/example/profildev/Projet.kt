package com.example.profildev

// L'identifiant reste le meme quand la liste est filtree.
data class Projet(
    val id: Int,
    val titre: String,
    val description: String,
    val technologies: String
)

fun projetsDuProfil(): List<Projet> {
    return listOf(
        Projet(
            id = 1,
            titre = "Profil développeur",
            description = "Une fiche de présentation avec des composants réutilisables.",
            technologies = "Kotlin, Jetpack Compose"
        ),
        Projet(
            id = 2,
            titre = "Product Explorer",
            description = "Un écran de détail pour présenter un produit.",
            technologies = "Kotlin, Jetpack Compose"
        )
    )
}
