# Teotihuacan Audio Guide

![Screenshot](screenshot.png)

An Android audio guide app for kids exploring the Teotihuacan pyramids in Mexico.

## Production Flow

This project uses a multi-tool AI pipeline to go from idea to finished audio guide:

1. **Claude Code** — writes and maintains all Android app code
2. **Gemini** — site and GPS research (Prompt 2); used here because Gemini has direct access to public Google Maps data, making location research more accurate
3. **Claude.ai (Sonnet 4.5)** — kid-friendly description writing (Prompt 3)
4. **Narakeet** — converts the generated descriptions into audio files for in-app playback

## Features

- **Satellite map** — full-screen Google Maps view in satellite mode, centered on the Teotihuacan complex at launch with normal pan, tilt, and zoom enabled
- **My Location** — requests location permission on launch; a crosshairs button positioned just above the zoom controls pans the camera to the user's current position
- **10 site pins** — markers dropped from a SQLDelight database covering the full spread of the complex, from the major pyramids to lesser-known palaces and murals
- **Site info card** — tapping a pin slides up a Material 3 card at the bottom of the screen showing the site name and a 3–4 sentence kid-friendly description; tapping the map dismisses it
- **Audio playback** — each site card has a volume button that plays the site's audio file from `res/raw/`; the button is automatically disabled (grayed out) when the audio file hasn't been added yet
- **API key validation** — build fails with a clear error if the Maps API key is missing from `local.properties`; a runtime check in debug builds catches misconfigured manifests immediately

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Maps:** Google Maps SDK for Android (`maps-compose`)
- **Database:** SQLDelight 2 with Android driver
- **Audio:** Android `MediaPlayer` with files stored in `res/raw/`
- **Min SDK:** 26

## Adding Audio Files

When audio files are ready, add them to `app/src/main/res/raw/` using the filename stored in the database for each site (e.g. `pyramid_of_the_sun.m4a`). The play button enables itself automatically — no code changes needed.

## Prompt 1 — App Building (Claude Code)

I want you to make me an Android app. This is an audio guide for kids for the Teotihuacan pyramids in Mexico. I want it to be a straightforward app with a single activity. This activity uses the Google Maps SDK to zoom to the center of the Teotihuacan pyramids. Use the satellite overlay. Allow showing the user's location with a crosshairs button just above the zoom controls that pans to the user's position. Allow normal map pan, tilt, and zoom.

I also want a database of 10 notable sites inside the pyramid complex, covering the full spread from major pyramids to lesser-known spots. Each site has a GPS coordinate and a 3–4 sentence kid-friendly description. On the map, read from the database and drop red pins for each site. When tapped, show a Material 3 card at the bottom of the screen (capped at 30% of screen height, scrollable if needed) with the site name, a play button just below the title, and the description below that. Tapping the map dismisses the card.

Also add a second location type: museums. Museums have only an ID, GPS coordinate, and name — no description or audio. Display them with a distinct museum icon marker (blue circle with a white museum icon). Tapping a museum pin shows a name-only card at the bottom.

Each site card has an audio play button that plays the site's audio file from `res/raw/`. The button is automatically disabled when the audio file hasn't been added yet. Use m4a files.

Give the app a custom icon: a stepped Mesoamerican pyramid silhouette on a desert sky gradient background.

Use edge-to-edge layout and apply the correct window insets so the map compass and other controls are not obscured by the system bar.

Technical: Use Kotlin, Jetpack Compose, Google Material 3, SQLDelight for the database, and modern best practices. Keep the code simple, easy to read, and well documented. Remove any test classes, code, and dependencies.

## Prompt 2 — Site & GPS Research Agent

I need a list of notable sites at the Teotihuacan archaeological complex in Mexico for an Android audio guide app.

Return exactly 10 sites in this exact format:

```
id: <integer, starting from 1>
name: <site name in English>
latitude: <decimal degrees, 6 decimal places>
longitude: <decimal degrees, 6 decimal places, negative for West>
```

Requirements:
- GPS coordinates must be precise — verify against satellite imagery or authoritative sources
- Cover the full spread of the complex — don't cluster sites together
- Include the major landmarks (Pyramid of the Sun, Pyramid of the Moon, etc.) alongside lesser-known spots

## Prompt 3 — Description Writing Agent

This is for an audio guide app aimed at a kid who loves monsters, mythology, and history. Your audience is a child age 8–12 who gets genuinely excited about ancient civilizations, creepy sacrifices, secret tunnels, and mythical creatures. Match that energy — be enthusiastic, vivid, and dramatic without being scary. Write like you're the coolest museum guide they've ever had.

Below is a list of sites at the Teotihuacan archaeological complex in Mexico. Write a description for each site for this audience.

Requirements:
- 3–4 sentences per site
- Lean into the mythology, monsters, mysteries, and epic history at each location
- Every factual claim must be accurate — cross-reference at least two sources (e.g. academic publications, museum records, UNESCO documentation) before including it
- Do not invent or embellish facts; if something is uncertain, frame it as a mystery rather than stating it as fact
- No tone directions or stage directions (e.g. do not include anything like "[excited]")
- Return results in this exact format:

```
id: <integer matching the site>
name: <site name>
description: <3–4 sentences>
```

Sites:
<paste the output from Prompt 1 here>
