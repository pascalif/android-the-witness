# Build, Environment, and System Rules

- **Gradle and Android Builds:**
  - Always use `./gradlew` at the project root rather than a Gradle installation in `/tmp`.
  - At the end of every Android build (e.g., `./gradlew assembleDebug`), always provide the `adb` CLI command to push/install the APK onto the phone (e.g., `adb install -r app/build/outputs/apk/debug/app-debug.apk`).

- **Python Package Management (`pip`):**
  - Never install a package with `pip install` without immediately adding it to the `requirements.txt` file at the root of the project (with its exact or minimum version, e.g., `requests>=2.31.0`).
  - If `requirements.txt` does not exist yet, create it upon first installation.
  - Never create a virtual environment (`.venv`, `venv`) inside the project directory to prevent conflicts with the host machine's IDE; use `/tmp/.venv` if an isolated environment is needed within the sandbox.

- **System Dependencies (`apt`):**
  - If an Ubuntu package needs to be installed via `apt-get install`, systematically add it to a `## System Prerequisites` section in `README.md` (or in an `apt-packages.txt` file).
