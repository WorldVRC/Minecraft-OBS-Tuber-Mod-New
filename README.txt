Skin Avatar Link (Fabric, Minecraft 1.21.11, Java Edition, client-side only)

It only READS your worn armor, held item and damage state and writes a small file at
  <your user folder>/.skin-avatar-link/state.json
for the Skin Avatar OBS plugin to read. It does not change the game or talk to the internet.

Build:
  1. Install JDK 21.
  2. In this folder run:   gradlew build        (Windows: gradlew.bat build)
  3. Take build/libs/skin-avatar-link-1.0.0.jar (NOT the -sources jar) and put it in your
     .minecraft/mods folder (or your launcher instance's mods folder) next to Fabric API.

In OBS: on your Skin Avatar source, open "Minecraft game link" and tick the link box.

No Java on your computer? Build it on GitHub instead:
  1. Make a new GitHub repo and upload everything in this folder to its root
     (including the hidden .github folder).
  2. Open the Actions tab, run "Build mod jar" (it also runs on every push).
  3. When it finishes, download "skin-avatar-link-jar" from the run page, unzip it,
     and put the jar in your mods folder.
