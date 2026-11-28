NOTS AFK GUARD — Paper plugin source project
Author: NotChirag669
Target: Paper API 26.3
Java toolchain: JDK 25

WHAT IT DOES
- Spawns a named Zombie guard called ChiragStaff1.
- Equips it with an iron sword.
- Makes it select nearby hostile Monster entities as targets.
- Cancels targeting of players and cancels its damage against players.
- Makes it invulnerable and restores its health while active.
- The Zombie uses its normal mob AI to walk toward and attack hostile mobs.

COMMANDS
/notsguard spawn  — spawn/recreate the guard at your location
/notsguard remove — remove the guard
/notsguard status — check whether it is loaded
Permission: notsguard.admin (operators by default)

BUILD
1. Install JDK 25 and Gradle 9+ on a computer.
2. Open this project folder in IntelliJ IDEA or run: gradle build
3. The plugin JAR will be in build/libs/NOTS-AFK-GUARD-1.0.0.jar
4. Put that JAR in the Paper server's plugins folder and restart.

IMPORTANT LIMITATIONS
- This is a named Zombie entity controlled by a plugin, not a real authenticated player or a Citizens-style player NPC.
- It cannot keep an Aternos server online or bypass Aternos AFK shutdown/ban rules.
- Aternos generally does not allow uploading arbitrary custom plugin JARs; check its supported plugin catalogue. If this JAR cannot be uploaded there, it cannot be installed on that Aternos server.
- This project is source code; it is not a precompiled JAR. It has not been compiled or tested against your exact server build.
- Use only on a server where you have permission to install plugins.
