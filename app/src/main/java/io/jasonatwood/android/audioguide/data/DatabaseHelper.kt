package io.jasonatwood.android.audioguide.data

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import io.jasonatwood.android.audioguide.data.AppDatabase

/**
 * Creates the SQLDelight database and upserts the canonical list of Teotihuacan sites
 * on every launch, so content updates are always reflected without a reinstall.
 */
object DatabaseHelper {

    fun create(context: Context): AppDatabase {
        val driver = AndroidSqliteDriver(
            schema = AppDatabase.Schema,
            context = context,
            name = "teotihuacan.db"
        )
        val database = AppDatabase(driver)
        seed(database)
        return database
    }

    // --- Seed data ---------------------------------------------------------

    private data class SiteSeed(
        val id: Long,
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val description: String,
        // Filename in res/raw/ without extension (e.g. "pyramid_of_the_sun").
        // Null until the audio file has been recorded and added to the project.
        val audioFilename: String?,
    )

    /**
     * Canonical site list. GPS coordinates are cross-referenced from authoritative sources.
     * Descriptions target kids age 8–12. Audio filenames are placeholders — add the matching
     * .mp3 (or .ogg) files to res/raw/ when audio is ready.
     */
    private val SITES = listOf(
        SiteSeed(
            id = 1,
            name = "Pyramid of the Moon",
            latitude = 19.699763,
            longitude = -98.844004,
            description = "The Pyramid of the Moon stands at the end of the great avenue, backed by the sacred Cerro Gordo mountain, almost like it was placed there to mirror the landscape. Archaeologists have found offerings and burials inside, including humans and powerful animals like pumas and eagles, suggesting important rituals took place here. Some researchers think these ceremonies were connected to gods, the sky, and cycles of life and death. Even today, it feels like a stage where ancient people may have tried to communicate with forces bigger than themselves.",
            audioFilename = "pyramid_of_the_moon",
        ),
        SiteSeed(
            id = 2,
            name = "Palace of Quetzalpapalotl",
            latitude = 19.697669,
            longitude = -98.845876,
            description = "This palace gets its name from the mysterious Quetzalpapalotl, a creature whose name means \"feathered butterfly,\" combining bird and insect into something almost mythical. Inside, you'll see carved pillars with birds and jaguars, animals often linked to power, night, and the spirit world in Mesoamerican belief. It was likely home to elite priests or nobles who were deeply connected to rituals and ceremonies. Walking through it feels like stepping into a place where humans and supernatural symbols mixed together.",
            audioFilename = "palace_of_quetzalpapalotl",
        ),
        SiteSeed(
            id = 3,
            name = "Pyramid of the Sun",
            latitude = 19.692271,
            longitude = -98.843534,
            description = "The Pyramid of the Sun is one of the largest pyramids in the entire world, rising over a cave that may have been important long before the city was built. Ancient builders aligned it carefully within the city's grid, possibly connecting it to the movement of the sun and the cosmos. Archaeologists have found offerings buried within, hinting at ceremonies tied to creation or powerful deities. No one knows exactly which god it honored, which makes it one of Teotihuacan's biggest mysteries.",
            audioFilename = "pyramid_of_the_sun",
        ),
        SiteSeed(
            id = 4,
            name = "Mural of the Puma",
            latitude = 19.695315,
            longitude = -98.845722,
            description = "This mural shows a powerful puma, an animal often linked to strength, night, and the underworld in Mesoamerican cultures. The artwork is painted in bold colors, showing how important these animals were to the people who lived here. Pumas may have symbolized warriors or spiritual guardians watching over the city. Even though we don't know the exact story behind the mural, it feels like a glimpse into a world where animals carried deep, almost magical meaning.",
            audioFilename = "mural_of_the_puma",
        ),
        SiteSeed(
            id = 5,
            name = "Viking Group",
            latitude = 19.690835,
            longitude = -98.846465,
            description = "The Viking Group got its name from early explorers who thought some decorations looked a bit like things from faraway cultures, though it has no real connection to Vikings. This area includes residential buildings and courtyards that show how people lived beyond the giant pyramids. Archaeologists have found murals and everyday objects here, revealing a busy community life. It reminds us that Teotihuacan wasn't just about temples — it was a huge city filled with families, workers, and stories.",
            audioFilename = "viking_group",
        ),
        SiteSeed(
            id = 6,
            name = "Avenue of the Dead (Midpoint)",
            latitude = 19.689163,
            longitude = -98.846872,
            description = "This long road stretches through the heart of the city, lined with massive platforms that early Aztecs believed were tombs, which is how it got its dramatic name. Modern archaeologists think these were actually ceremonial buildings, used for rituals and gatherings. Standing at the midpoint, you can see how carefully the entire city was planned, almost like a giant map connected to the cosmos. It's easy to imagine processions moving down this avenue, filled with color, music, and mystery.",
            audioFilename = "avenue_of_the_dead",
        ),
        SiteSeed(
            id = 7,
            name = "Temple of the Feathered Serpent (La Ciudadela)",
            latitude = 19.681944,
            longitude = -98.846215,
            description = "This temple is covered in stone carvings of the Feathered Serpent, often linked to the god Quetzalcoatl, along with other fierce, serpent-like heads. Archaeologists have discovered mass burials of warriors here, many buried with weapons and ornaments, suggesting powerful rituals or sacrifices. The temple sits inside a huge sunken plaza, making it feel like a hidden world within the city. Some believe this place was connected to creation myths and the forces that shaped the universe.",
            audioFilename = "temple_of_the_feathered_serpent",
        ),
        SiteSeed(
            id = 8,
            name = "Tetitla Residential Complex",
            latitude = 19.688350,
            longitude = -98.853680,
            description = "Tetitla was a neighborhood filled with apartment compounds, showing that many people in Teotihuacan lived in organized, shared spaces. The walls are covered in murals featuring birds, jaguars, and symbols that may represent water, fertility, or the spirit world. These images suggest that even everyday homes were filled with meaning and connection to larger beliefs. It's like walking through a place where ordinary life and mythology blended together.",
            audioFilename = "tetitla_residential_complex",
        ),
        SiteSeed(
            id = 9,
            name = "Atetelco Mural Complex",
            latitude = 19.689400,
            longitude = -98.857100,
            description = "Atetelco is famous for its vivid murals showing warriors, animals, and symbols that may be linked to military orders or ritual groups. Some figures wear elaborate costumes, possibly representing powerful roles or even supernatural beings. The repeated images hint at organized groups, almost like ancient teams or societies with special duties. It's a place where art gives clues about power, identity, and the hidden structure of the city.",
            audioFilename = "atetelco_mural_complex",
        ),
        SiteSeed(
            id = 10,
            name = "La Ventilla",
            latitude = 19.680076,
            longitude = -98.850021,
            description = "La Ventilla is a large residential and administrative area where archaeologists have uncovered detailed murals and even a map-like drawing of the city. One famous mural, sometimes called the \"Great Goddess,\" shows a powerful figure surrounded by water, plants, and life-giving symbols. This suggests beliefs connected to nature, fertility, and possibly a major deity, though scholars still debate the exact meaning. Exploring here feels like uncovering secrets about how people understood their world and the forces that shaped it.",
            audioFilename = "la_ventilla",
        ),
    )

    private data class MuseumSeed(
        val id: Long,
        val name: String,
        val latitude: Double,
        val longitude: Double,
    )

    private val MUSEUMS = listOf(
        MuseumSeed(
            id = 11,
            name = "Museum of Teotihuacán Culture",
            latitude = 19.6902589,
            longitude = -98.8456007,
        ),
        MuseumSeed(
            id = 12,
            name = "Beatriz de la Fuente Museum of Teotihuacán Murals",
            latitude = 19.700865,
            longitude = -98.846339,
        ),
    )

    /**
     * Upserts all sites and museums using INSERT OR REPLACE so content changes are always applied,
     * even on devices that have a previously installed version of the app.
     */
    private fun seed(database: AppDatabase) {
        SITES.forEach { site ->
            database.siteQueries.insertSite(
                id = site.id,
                name = site.name,
                latitude = site.latitude,
                longitude = site.longitude,
                description = site.description,
                audio_filename = site.audioFilename,
            )
        }
        MUSEUMS.forEach { museum ->
            database.museumQueries.insertMuseum(
                id = museum.id,
                name = museum.name,
                latitude = museum.latitude,
                longitude = museum.longitude,
            )
        }
    }
}
