# GunBot - Minecraft Gun Bot Plugin

GunBot is a Minecraft server plugin for Paper 1.21 that spawns combat bots armed with guns. Each bot is a tough zombie-like entity that holds a custom gun item, wanders around the world with smooth movement, and automatically shoots nearby players with hitscan attacks. Bots are fully managed through a simple command, making the plugin ideal for adding enemies or targets to arenas, minigames, and survival challenges.

## Install

1. Build the plugin with Maven (Java 21 required): run `mvn package` in the project root. The resulting jar is `target/plugin.jar`.
2. Copy `plugin.jar` into the `plugins` folder of your Paper server (version 1.21 or newer).
3. Restart the server. The plugin enables automatically and logs `GunBot enabled.` in the console.
4. Grant the `gunbot.use` permission to players or operators who should manage bots.

## Use

1. Give yourself the `gunbot.use` permission (or be a server operator).
2. Run `/gunbot spawn` while standing where you want a bot to appear. A bot named "Gun Bot" is created at your location with a gun in hand and 30 health.
3. Watch it wander randomly and shoot players within a 20-block range when it has line of sight. Each shot deals 3 damage and plays a shooting sound.
4. Run `/gunbot list` to see how many bots are currently active.
5. Run `/gunbot remove` to remove all active bots at once.
6. Bots persist until removed, restart the server, or the plugin is disabled.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/8b62df44-51e8-476e-8a48-f069a739a370?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=8b62df44-51e8-476e-8a48-f069a739a370
