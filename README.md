# Star Rift

[Play on Cloudflare](https://star-rift-arcade.benedictneildaculabacud.workers.dev/) · [Download the desktop JAR](https://github.com/ben-bacs/spaceship/releases/latest/download/StarRift.jar)

![Star Rift title screen with a white starfighter above a violet mountain range](preview.png)

Steer through waves of alien drones. Catch the yellow **T** for eight seconds of triple fire, the blue **S** for a shield, and the red **+** for an extra life. Chain kills within 1.5 seconds to push your score multiplier up to 5×. Every third wave brings a Dreadnought.

| Action | Mouse or touch | Keyboard |
| --- | --- | --- |
| Start, resume, retry | Press the yellow button | Enter or Space |
| Steer | Drag across the playfield | Left and right arrows or A and D |
| Pause | Pause icon | P or Escape |
| Sound | Speaker icon | M |

Weapons fire automatically. Dodge incoming shots and destroy drones before they pass your ship. The best score stays on the current browser or computer.

## Desktop

Use Java 17 or newer on Windows, macOS or Linux. Download the JAR above and run `java -jar StarRift.jar`. Windows users with a source checkout and a JDK can also double-click `Play.cmd`.

The desktop game only needs the JDK. To compile from source on any platform, run these commands from the repository root.

```sh
javac --release 17 -d target/classes -sourcepath src/main/java src/main/java/rift/Desktop.java
java -cp target/classes rift.Desktop
```

## Browser and desktop builds

With a JDK 17+ and Maven 3.9+, run `mvn clean package`. This runs the tests, creates `target/StarRift.jar` and compiles the browser game into `target/site`. Serve that directory with a static web server. With JDK 18 or later, run `jwebserver -d "$PWD/target/site"` in PowerShell or a POSIX shell.

For Cloudflare Workers Static Assets, use an authenticated Wrangler CLI and run `npx wrangler deploy` after building. Choose a unique worker name in `wrangler.jsonc` for a separate deployment.

## Source

All gameplay, sprites, type, landscapes, animation and synthesized effects are Java. The two entry points share the same 60 Hz simulation and RGB framebuffer.

- `Game.java` handles controls, collisions, waves, pickups and scoring.
- `Pixels.java`, `Art.java`, `Sky.java` and `View.java` draw the game.
- `Audio.java` builds short PCM samples.
- `Desktop.java` uses Swing and Java Sound.
- `Browser.java` supplies the TeaVM bridge to canvas, browser input, storage and Web Audio. The web page uses a small HTML/CSS shell and the generated JavaScript bundle.

There are no external art files to load at runtime. The screenshot above is a capture of the game.
