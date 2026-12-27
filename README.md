# Android Conversion Calculator

A historical Android/Java calculator and unit-conversion application, with 40 conversion choices for length, volume, mass, pressure, time, speed and temperature.

## Conversion engine

The conversion screen now uses a separate, deterministic Java conversion engine. It handles signed and localized decimal input, rejects malformed or non-finite values and overflow, and keeps the selected source/destination labels aligned with the computation. Calculator results populate the conversion input rather than the output.

Conversion conventions: US customary liquid volume and short tons, SI-derived length/mass definitions, conventional inches of mercury, and an **approximate** weeks-to-months conversion based on the mean Gregorian year (365.2425 days). The tool is for general calculations rather than measurement certification.

## Run the conversion checks without Android Studio

With JDK 9 or later, from the repository root (PowerShell):

```powershell
$out = Join-Path ([IO.Path]::GetTempPath()) ("conversion-checks-" + [Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory $out | Out-Null
javac --release 8 -encoding UTF-8 -d $out app/src/main/java/com/jasonstanl3y/helloworld/ConversionEngine.java tests/ConversionEngineChecks.java
if ($LASTEXITCODE -ne 0) { throw "Compilation failed" }
java -cp $out com.jasonstanl3y.helloworld.ConversionEngineChecks
if ($LASTEXITCODE -ne 0) { throw "Conversion checks failed" }
```

On Linux/macOS:

```sh
out=$(mktemp -d)
javac --release 8 -encoding UTF-8 -d "$out" app/src/main/java/com/jasonstanl3y/helloworld/ConversionEngine.java tests/ConversionEngineChecks.java &&
java -cp "$out" com.jasonstanl3y.helloworld.ConversionEngineChecks
```

Standalone verification on December 26, 2026: **774 checks passed, 0 failures** (JDK 21, Java 8 target). Checks cover all 40 selectable conversions, temperature boundaries, locale-aware parsing, malformed-input and overflow rejection, label fallback, and deterministic round trips.

## Historical Android build

The original project uses Android Gradle Plugin 3.1.1, Gradle 4.4, compile/target SDK 26 and Android support libraries (not AndroidX). Its legacy Android build and emulator/device UI still require separate compatibility and runtime verification. The standalone Java checks do **not** claim that the Android APK builds or that the historical calculator screen is fully restored. No APK is included as a new release.

This repository preserves the original project history and contributors. The maintenance updates focus on conversion correctness, error handling, reproducibility and documentation.
