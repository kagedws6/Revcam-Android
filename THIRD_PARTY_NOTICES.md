# Third-party notices

The Gradle wrapper scripts and `android/gradle/wrapper/gradle-wrapper.jar` are
unmodified Gradle 8.13 wrapper files from the Gradle project, licensed under
Apache License 2.0. Their original copyright and license headers are retained.

- Source: https://github.com/gradle/gradle/tree/v8.13.0/gradle/wrapper
- License: https://www.apache.org/licenses/LICENSE-2.0
- Wrapper JAR checksum reference: https://services.gradle.org/distributions/gradle-8.13-wrapper.jar.sha256

The build resolves these dependencies, which retain their respective licenses:

- Gradle 8.13 and Android Gradle Plugin 8.13.2: Apache License 2.0.
- JSON-java 20240303 (JVM compilation/tests only; Android provides its own JSON API):
  https://github.com/stleary/JSON-java/tree/20240303 (public domain).
- JUnit 4.13.2 (tests only): Eclipse Public License 1.0.
- Arduino-ESP32 3.3.11 and its toolchain/framework dependencies: see the upstream
  https://github.com/espressif/arduino-esp32/tree/3.3.11 licenses. Arduino core
  contributions are primarily LGPL 2.1; bundled SDK components have separate licenses.
- Existing draft tools resolve Pillow and sexpdata under their own licenses.

No vendor datasheets, Open Headunit code or USB serial driver library source is
bundled in this repository. The app's narrow CDC transport uses Android's USB APIs.
