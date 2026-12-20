# Strike Cannon (Fabric, Minecraft 1.21.11, Java 21)
- Right Shift: open/close the ClickGUI (left-click toggles a module, right-click expands settings, drag the header to move)
- R: fire the cannon at the block you're looking at (module must be enabled)
- Modes: Nuke, Stab Shot, Wither Cannon
- Install the jar + Fabric API on BOTH the server and the clients.
- Who can fire: creative players or names in ALLOWED_PLAYERS (StrikeMod.java).

## Building the jar
Push this folder to GitHub -> Actions tab -> "build" run -> download the "strikecannon-jar" artifact.
If the .github folder didn't upload, create the file .github/workflows/build.yml and paste the contents of build.yml.txt.
Use the jar WITHOUT "-sources" in the name.
