# Building the ports

Use Python 3.10 or newer to prepare an independent project. For example, run `python ports/prepare.py 26.4` from the repository root. Enter `build/port-26.4` and run `./gradlew clean build` or `gradlew.bat clean build` on Windows. Use JDK 25 for 26.x or JDK 21 for 1.21.x. For 1.21.11, build from the repository root directly.

The original project is the default source. Each entry in versions.json specifies which files to replace and which to omit. Shared files are stored once. Apply edits to the original files or the appropriate overrides. The preparation script refuses to overwrite an existing output directory.

The published ports used direct javac builds against the exact client and Fabric API. Older builds used Mojang mappings and Tiny Remapper 0.12.2 with its Mixin extension. Mod Menu is a compile-only API dependency. Install the Mod Menu release matching the game if desired. The generated Gradle projects have been checked for source and metadata consistency. The Gradle build path has not been run successfully here.
