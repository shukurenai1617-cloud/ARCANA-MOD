# Arcana - magic mod for Minecraft 26.2 (Fabric)

## Get the .jar
Easiest (nothing to install): make a free GitHub repository, upload everything in this folder
(including the hidden .github folder), open the Actions tab, wait for "build", download "arcana-mod".
Unzip it and use the jar WITHOUT "sources" in its name.

On your PC: install JDK 25, open a terminal in this folder, run `gradlew.bat build` (Windows)
or `./gradlew build` (Mac/Linux). The jar appears in build/libs.

## Install
Put the jar and Fabric API (26.2 version) into your mods folder. Needs Fabric Loader.

## Items (all in the "Arcana" creative tab, all craftable)
| Item | What it does |
|---|---|
| Fireball Wand | Shoots an explosive fireball |
| Beam Wand | 48 block magic laser that pierces mobs |
| Teleport Wand | Menu: dimension, area map or exact X/Y/Z |
| Movement Wand | Dash where you look. Sneak = super jump |
| Cataclysm Staff | Aim at ground: warning rings, sky pillar, giant blasts. 60s cooldown |
| Inferno Sigil | Summons the Inferno Lord boss |
| Void Heart | Summons the Void Colossus boss |

Recipes for the four basic wands: two blaze rods on a diagonal, with fire charge / diamond /
eye of ender / feather on top. Check the others in a recipe viewer or data/arcana/recipe.

## Warnings
- Cataclysm destroys terrain. Try it in a test world first.
  Set BREAK_BLOCKS = false in Arcana.java to stop block damage.
- Bosses disappear on Peaceful difficulty.
