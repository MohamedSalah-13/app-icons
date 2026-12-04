# app-icons

[![Maven Central](https://img.shields.io/maven-central/v/io.github.mohamedsalah-13/app-icons)](https://central.sonatype.com/artifact/io.github.mohamedsalah-13/app-icons)
[![CI](https://github.com/MohamedSalah-13/app-icons/actions/workflows/ci.yml/badge.svg)](https://github.com/MohamedSalah-13/app-icons/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

**English** | [العربية](README.ar.md)

A small Java library that writes all of a program's icon files **from one drawing**, and loads them into JavaFX windows.
Each program keeps only its drawing; writing `.ico`, `.icns` and PNG files is done once here instead of being copied
into every project.

- **When the icon changes** (`com.hamza.icons`): draws every size separately, then writes the Windows file (`.ico`),
  the macOS file (`.icns`), the Linux image, and the program's window images.
- **At run time** (`com.hamza.icons.fx`): puts the icon, in all its sizes, on the window and its dialogs.
- **From SVG** (`com.hamza.icons.svg`): for programs whose icon is an SVG file rather than code, such as web apps;
  no browser needed.
- The library needs Java 21 or newer and the JDK's `java.desktop` module. Loading window icons needs JavaFX,
  and reading SVG needs JSVG.

## What's New

**0.11.1**
- The library is published on Maven Central as `io.github.mohamedsalah-13:app-icons`; no JitPack repository needed.
- The license is now Apache 2.0, replacing the previous closed license.

**0.10.7**
- The `--config` option reads the generation settings from a JSON file.
- PWA template shortcuts are checked for the required `name` and `url` fields.

## Converting SVG from the command line

Download the [CLI jar for v0.11.1](https://github.com/MohamedSalah-13/app-icons/releases/download/v0.11.1/app-icons-0.11.1-cli.jar),
then run it with Java 21 or newer:

```shell
java -jar app-icons-0.11.1-cli.jar logo.svg output
```

To build from source, run `mvn verify` from the project root. The jar is written to `target/app-icons-0.11.1-cli.jar`.

The CLI jar bundles the JSVG library. The command creates `app.ico` and `app.icns` inside `output`,
a 512 `app.png`, and seven images inside `png/` named like `icon-16.png` and `icon-256.png`.
It prints the path of each file once it is written. The `--help` option shows the usage.

Generation compares each file's content byte by byte and writes only the files that are missing or different,
so files that already match keep their modification times. The CLI still prints the paths of all outputs on success.

Outputs may sit next to the inputs. If an output path is the same as the SVG file, the manifest template,
or a local image the drawing reads, generation and `--check` stop with a message naming both paths before
writing any file. Choose another output folder, or rename the source and update its reference in the drawing.

### Android icons from the command line

After downloading the CLI jar, pass the Android resources folder itself as the output folder:

```shell
java -jar app-icons-0.11.1-cli.jar --android --foreground mark.svg --background-color "#17324d" logo.svg app/src/main/res
java -jar app-icons-0.11.1-cli.jar --check --android --foreground mark.svg --background-color "#17324d" logo.svg app/src/main/res
```

`logo.svg` draws the legacy icon in five densities, from `mdpi` to `xxxhdpi`. `mark.svg` draws the foreground layer
of the adaptive icon, and its background color is written to `drawable/ic_launcher_background.xml`. Without
`--foreground`, the main drawing is also used for the foreground layer, and the default background color is white.
Relative images in each SVG are read from that SVG's folder.
`--check` exits with code `1` if a file differs or is missing, and leaves the outputs as they are.

Add `--monochrome mark-mono.svg` with `--android` to generate a separate layer for the themed icon.
Draw the logo on a transparent background in a 108×108 area, like the foreground layer, keeping the logo inside the
safe zone. The option generates `ic_launcher_monochrome.png` in the five densities and links it to the adaptive icon.
Without the option, the adaptive icon uses the `--foreground` layer. Add the same option to `--check` to check the
layer's files, and to `--preview` to see it in sample theme colors.

`--android` also checks resource names before generating or comparing.
For example, an existing `mipmap-mdpi/ic_launcher.webp` conflicts with the generated `mipmap-mdpi/ic_launcher.png`,
and so does the same resource defined in `values-mdpi`. The check treats `mdpi`, `mdpi-v4` and `160dpi` as one
configuration, as AAPT2 does, and allows resources with a different configuration such as `mdpi-v5` or `night-mdpi`.
The diagnostic names the resource and both conflicting paths.

### PWA icons

After downloading the CLI jar, run the following command to generate the web icons and the manifest in the
deployment folder.

```shell
java -jar app-icons-0.11.1-cli.jar --pwa "My App.svg" public
```

| Output inside `public` | Use |
|---|---|
| `icon-192.png` and `icon-512.png` | Two icons with the original transparency |
| `maskable-192.png` and `maskable-512.png` | Opaque white background, with the whole logo inside the safe crop circle |
| `apple-touch-icon.png` | iOS home screen icon, 180×180 on a white background |
| `manifest.webmanifest` | App name from the SVG file name, `standalone` display mode, and relative icon paths |

Put the files next to the app's start page. `start_url` and `scope` point to the manifest's own folder (`./`),
so deployment under a sub-path works. Add these two tags inside the start page's `<head>`:

```html
<link rel="manifest" href="./manifest.webmanifest">
<link rel="apple-touch-icon" sizes="180x180" href="./apple-touch-icon.png">
```

### Customizing the PWA template and icon background

`--pwa` accepts two independent options. `--manifest-template` reads a UTF-8 JSON file.
An example `config/app.webmanifest`:

```json
{
  "name": "Mailbox",
  "short_name": "Mail",
  "theme_color": "#17324d",
  "shortcuts": [{"name": "Inbox", "url": "./inbox"}]
}
```

```shell
java -jar app-icons-0.11.1-cli.jar --pwa --manifest-template config/app.webmanifest --background-color "#17324d" logo.svg public
java -jar app-icons-0.11.1-cli.jar --check --pwa --manifest-template config/app.webmanifest --background-color "#17324d" logo.svg public
```

Keep the template as a source file separate from the outputs. The generator replaces the top-level `icons` array,
keeps the template's other fields, including the `shortcuts` icons, and adds defaults for missing fields. The browser
resolves relative links against the location `manifest.webmanifest` is served from.

Generation and `--check` validate the types of known fields before writing or comparing outputs.
For example, `name` and `start_url` must be strings, and `shortcuts` must be an array of objects. If the first
shortcut's `url` is a number, the command fails with code `1` and the message names `shortcuts[0].url` and the
expected type `string`. Custom fields keep their values, even inside shortcuts and their icons.
Every shortcut needs the string fields `name` and `url`.
If the second shortcut's link is missing, for example, the error names `shortcuts[1].url` in both generation and check.

`--background-color` takes an opaque `#RRGGBB` color for the background of the maskable and Apple touch icons.
The default is white, and the regular icons keep their original transparency. If the template sets
`background_color`, its value is kept in the manifest; otherwise the generator writes the icons' background color there.

### Previewing the icon locally

`--preview` generates a `preview.html` file inside the output folder:

```shell
java -jar app-icons-0.11.1-cli.jar --preview logo.svg output
```

Open `output/preview.html` directly in the browser. The images are embedded in the page, and it shows the small icon
at 16 and 32 pixels, the 180 Apple touch version, and the 192 maskable icon with a circle crop and a rounded-square crop.
`--preview` on its own generates only the preview page. Add `--pwa` to write the web files with it,
or `--background-color "#17324d"` to preview the background color. `--check --preview` compares the page with the
expected content.

`--android --preview` shows the legacy icon, and the foreground layer over the background color with a circle crop
and a rounded-square crop. The page can show or hide the 66dp safe-zone circle.
Use the same `--foreground` and background options with `--check` to check the Android resources and the preview
together. Combined with `--pwa`, the Android and web icons appear on one page.

### Project settings from a JSON file

Version `v0.10.7` added the `--config` option. Keep the settings in Git, for example in
`config/icons.json`. The five relative paths (`input`, `output`, `foreground`, `monochrome` and
`manifest-template`) start from the settings file's folder. Image references inside each SVG stay relative to that
drawing's own folder.

```json
{
  "input": "../art/logo.svg",
  "output": "../public/icons",
  "pwa": true,
  "preview": true,
  "manifest-template": "base.webmanifest",
  "background-color": "#17324d"
}
```

Use the downloaded CLI jar with the same settings to generate, check and clean.

```shell
java -jar app-icons-0.11.1-cli.jar --config config/icons.json
java -jar app-icons-0.11.1-cli.jar --check --config config/icons.json
java -jar app-icons-0.11.1-cli.jar --clean --config config/icons.json
```

`input` and `output` are required. `pwa`, `android` and `preview` take boolean values and default to
`false`. The color, template and Android layer options follow the same rules and defaults as on the command line.
With `--config`, the generation options go in the file, and `--check` or `--clean` is chosen at run time.

### Checking the files in CI

Use the downloaded CLI jar to check the outputs committed to your project.

```shell
# Desktop icons
java -jar app-icons-0.11.1-cli.jar --check logo.svg output

# Web icons and manifest.webmanifest
java -jar app-icons-0.11.1-cli.jar --check --pwa "My App.svg" public
```

`--check` compares the content of each expected file byte by byte, and checks for recorded stale outputs. It reads the
existing files and leaves their content and modification times as they are, even if the output folder itself is
missing. Exit code `0` means everything matches. When there are differences it prints `MISSING`, `DIFFERENT` or
`STALE` with each file's path and exits with code `1`. Read or drawing errors also fail with code `1`, and invalid
command syntax returns `2`.

Generation saves a record named `.app-icons-generated` in the output folder, holding the relative paths and SHA-256
hashes of the files it wrote. Commit it to Git with the icons so CI can detect stale outputs after checkout.
The record belongs to the output folder; use a separate folder for each icon set generated with independent options.
In older folders, tracking starts the first time each file is written or changed. A pre-existing file that matches
exactly keeps its original ownership, and extra files outside the record are ignored by check and clean.

For example, after dropping `--monochrome`, `--android --check` lists the old layer files as `STALE`.
Regular generation keeps them in the record and on disk. To update the icons and remove stale outputs, run:

```shell
java -jar app-icons-0.11.1-cli.jar --android --clean logo.svg app/src/main/res
```

`--clean` deletes only recorded files that still match their hash. If it meets a stale file that was edited or is
used as an input, it stops and names its path. You can move the edited file to another name to keep it, then rerun
the command. `--clean` and `--check` are used in two separate commands.

At the root of the repository where you keep the outputs, add the following rules to `.gitattributes` so the generated
text files keep LF line endings after a Git checkout, including on Windows with `core.autocrlf=true`.

```gitattributes
*.webmanifest text eol=lf
.app-icons-generated text eol=lf
preview.html text eol=lf
**/res/mipmap-anydpi-v26/ic_launcher.xml text eol=lf
**/res/drawable/ic_launcher_background.xml text eol=lf
```

If you write Android resources to a folder not named `res`, adjust the two paths to match it.
For files already tracked, run for example `git add --renormalize -- app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml app/src/main/res/drawable/ic_launcher_background.xml`
and commit the change together with `.gitattributes`.

## Usage

The library is published on Maven Central, so no extra repository is needed. In `pom.xml`:

```xml
<dependency>
    <groupId>io.github.mohamedsalah-13</groupId>
    <artifactId>app-icons</artifactId>
    <version>0.11.1</version>
</dependency>
```

In Gradle:

```kotlin
implementation("io.github.mohamedsalah-13:app-icons:0.11.1")
```

The first version on Maven Central is `0.11.1`. Earlier versions up to `v0.11.0` are available only from JitPack,
under the old coordinates `com.github.MohamedSalah-13:app-icons:<tag>`.

With Java Modules, add `requires com.hamza.icons;` to `module-info.java`.
If you use `SvgDrawing`, also add `requires com.github.weisj.jsvg;` and put JSVG on the
module path at compile and run time. If you use `AppIcons`, add `requires javafx.graphics;`,
or a JavaFX module that makes it available to your application, such as `javafx.controls`.

### 1. Drawing and writing the files

One file in the project, for example `packaging/AppIcon.java`, holding only the drawing:

```java
import com.hamza.icons.IconDrawing;
import com.hamza.icons.IconSet;

public class AppIcon {
    public static void main(String[] args) throws Exception {
        IconSet.of(IconDrawing.grid(256, AppIcon::draw))
                .ico("packaging/app.ico")                       // Windows launcher and installer
                .icns("packaging/app.icns")                     // macOS app
                .png("packaging/app.png", 512)                  // Linux package
                .pngs("src/main/resources/img/icon-%d.png")     // the program's windows
                .write(java.nio.file.Path.of(args.length > 0 ? args[0] : "."))
                .forEach(file -> System.out.println("wrote " + file));
    }

    /** Draws on a 256 grid; size is the actual size in pixels, used to decide which details to drop. */
    static void draw(java.awt.Graphics2D g, int size) {
        boolean tiny = size <= 24;
        g.setColor(new java.awt.Color(0x1D4ED8));
        g.fill(new java.awt.geom.RoundRectangle2D.Double(8, 8, 240, 240, 64, 64));
        if (!tiny) {
            // details that turn into blur at small sizes
        }
    }
}
```

Run it by hand only when the icon changes, from the project root; the generated files are committed to the repository:

```
java -cp "%USERPROFILE%\.m2\repository\io\github\mohamedsalah-13\app-icons\0.11.1\app-icons-0.11.1.jar" packaging\AppIcon.java .
```

The jar is at this path after any Maven build of the project.

- `IconDrawing.grid(256, ...)` lets you draw in fixed coordinates whatever the size. Without it the drawing receives
  pixel coordinates directly, which is what a drawing needs when it wants lines on pixel boundaries at small sizes.
- For a program with more than one icon (a client and a server, for example): one `IconSet` per drawing.
- `ico(path, 16, 32, 48, 256)` chooses the sizes, and so does `pngs(pattern, 16, 32)`.
- File paths are relative to the `write(root)` folder. The program prepares all the files first, then replaces each
  file with an atomic rename on the file system. If replacing a file fails, it tries to restore the previous files and
  delete the new ones. Restoring covers errors at run time; a power cut or a killed process during the replacement
  may leave some files updated.

### 2. The window icon

```java
private static final AppIcons ICONS = AppIcons.load(Main.class::getResourceAsStream, "/img/icon-%d.png");

ICONS.applyTo(stage);                 // the main window
ICONS.applyTo(dialog.getDialogPane().getScene().getWindow());   // a dialog does not inherit its owner's icon
ICONS.largest();                      // the largest image, for an "About" window
```

`Main.class::getResourceAsStream` is written in the program itself, so it reads the program's resources even from a
module that does not open the images package. A size whose file is missing is logged as a warning and skipped, so an
icon never stops the program from starting.

### 3. Android app icon

From the same drawing, into the app's `res` folder (a Flutter app, for example):

```java
String res = "android/app/src/main/res";
IconSet.of(icon)                                      // the full icon: the mark on its background
        .androidLauncher(res)                         // before Android 8
        .androidAdaptive(res, mark, TOP, BOTTOM)      // Android 8 and newer
        .write(appRoot);
```

- `androidLauncher` writes the full icon at 48dp in the five densities: `mipmap-<density>/ic_launcher.png`.
- `androidAdaptive` writes the adaptive icon that the launcher crops to its shape (a circle or a rounded square):
  the mark alone in `mipmap-<density>/ic_launcher_foreground.png`, the background in `drawable/ic_launcher_background.xml`
  (one color, or two colors from top to bottom), and the file combining them, `mipmap-anydpi-v26/ic_launcher.xml`.
- `mark` is a second drawing: **the mark without a background** on a transparent 108dp square. The launcher shows the
  middle 72 and may crop it to a 66 circle, so the mark stays inside the middle 66. If the background were drawn
  inside the image, its corners would show inside the crop.
- The same mark is also given as the monochrome layer, which a themed launcher colors by its shape alone.
- The name is always `ic_launcher`, which is what Android and Flutter expect.

### 4. Drawing from an SVG file

For a web app whose icon is an SVG file: the file itself is the drawing, and each size is drawn from it directly,
with no Playwright and no browser.

```java
IconSet.of(SvgDrawing.of(Path.of("src/main/resources/static/icons/app.svg")))
        .png("src/main/resources/static/icons/app-192.png", 192)
        .png("src/main/resources/static/icons/app-512.png", 512)
        .ico("src/main/resources/static/favicon.ico", 16, 32, 48)
        .write(projectRoot);
```

- `SvgDrawing.of(String)` takes SVG text directly, which suits cases where the variants differ: an icon with rounded
  corners, a maskable one filling the whole square, and a third for iOS. Each variant is its own SVG text and its own
  `IconSet`.
- The file should preferably have a square `viewBox`; what it draws inside fills the icon at every size.
- Images referenced by a relative path in `<image href="images/mark.png">`
  or `xlink:href` are read from the SVG file's folder. Keep the images with the drawing in Git so CI finds them. If an
  image is missing, generation and `--check` stop with a message that includes its name. This applies to the CLI and
  to `SvgDrawing.of(Path)`. If an image reference is an absolute path or a network URL, the error names the SVG file
  and the `href` value before writing outputs. Use a relative path, or embed the image in the drawing with `data:`.
- **This part alone needs another library**, added in your project next to app-icons:

```xml
<dependency>
    <groupId>com.github.weisj</groupId>
    <artifactId>jsvg</artifactId>
    <version>2.2.0</version>
</dependency>
```

  When running with `java -cp`, add its jar to the class path next to the app-icons jar. Programs that do not use
  `SvgDrawing` do not need it.
- The output does not match a browser screenshot byte for byte: the rendering engine differs, so anti-aliasing pixels
  on the edges differ. For two real icons compared with Chromium screenshots, the average difference was under one
  color level out of 255 at sizes 180 and up, and about three levels at size 32, where edges make up most of the image.

## What gets written

| File | Sizes | Format |
|---|---|---|
| `.ico` | 16, 20, 24, 32, 40, 48, 64, 96, 128, 256 | 256 as PNG, the rest as 32-bit bitmaps |
| `.icns` | 32, 64, 128, 256, 512, 1024 | PNG under the types `ic11` `ic12` `ic07` `ic08` `ic09` `ic10` |
| `pngs` | 16, 24, 32, 48, 64, 128, 256 | Transparent PNG |

- The `.ico` sizes are what Explorer, the taskbar and shortcuts request at scaling from 100% to 250%.
- Sizes below 256 are stored as bitmaps because every tool that handles icons reads them (Inno Setup and the resource
  compiler among them), while PNG inside `.ico` is guaranteed only by Windows itself. That makes the file larger:
  about 150 KB.
- For finer control: `Ico.encode(frames, pngFrom)` and `Icns.encode(drawing)` return the bytes directly.

## Publishing a new release on GitHub

Update the project version in `pom.xml` and the release links in this guide, and commit the changes. Put a tag
in the form `v<version>` on the commit to publish and push the tag to GitHub. For example, if the project version is
`1.2.3`, use `git tag -a v1.2.3 -m "App Icons v1.2.3"` then `git push origin v1.2.3`.

CI checks that the tag matches the project version, and runs the Maven tests and the Windows, Linux and macOS checks.
When they pass, it publishes the CLI jar that passed the tests, together with a checksum file of the same name with the
`.sha256` extension. To verify the download on Linux, put both files in one folder and run, for example,
`sha256sum -c app-icons-1.2.3-cli.jar.sha256`.

At the same time, CI signs the library and publishes it to Maven Central, using the secrets `CENTRAL_USERNAME` and
`CENTRAL_PASSWORD` (a Central Portal token), `MAVEN_GPG_KEY` and `MAVEN_GPG_PASSPHRASE`. A release published on Central
cannot be deleted or replaced. Every push to `main` tries the signing without publishing, so a problem with the key
shows up before the tag is pushed.

When you update the version links, update both `README.md` and `README.ar.md`.

## License

The library is licensed under the [Apache License 2.0](LICENSE): you may use, copy, modify and distribute it, in open
source and commercial projects, provided you include the license text and the [NOTICE](NOTICE) file with any copy you
distribute, and mark the files you changed.
