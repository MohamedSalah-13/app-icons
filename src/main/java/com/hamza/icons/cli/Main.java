package com.hamza.icons.cli;

import com.hamza.icons.IconDrawing;
import com.hamza.icons.IconSet;
import com.hamza.icons.svg.SvgDrawing;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Command-line entry point for the standalone CLI jar. */
public final class Main {
    private static final String USAGE = "Usage: java -jar app-icons-<version>-cli.jar [--check | --clean] [--preview] "
            + "[--android [--foreground <file.svg>] [--monochrome <file.svg>]] [--pwa [--manifest-template <file>]] [--ios] "
            + "[--background-color <#RRGGBB>] <input.svg> <output-directory>\n"
            + "   or: java -jar app-icons-<version>-cli.jar [--check | --clean] --config <project.json>";

    private Main() {
    }

    public static void main(String[] args) {
        int status = run(args);
        if (status != 0) {
            System.exit(status);
        }
    }

    private static int run(String[] args) {
        if (args.length == 1 && ("--help".equals(args[0]) || "-h".equals(args[0]))) {
            System.out.println(USAGE);
            System.out.println("Writes app.ico, app.icns, app.png (512px) and png/icon-<size>.png.");
            System.out.println("--pwa writes web icons, maskable icons, favicon.ico, apple-touch-icon.png and manifest.webmanifest.");
            System.out.println("--android writes legacy and adaptive launcher icons into an Android res directory.");
            System.out.println("--ios writes AppIcon-1024.png and Contents.json into an Xcode app icon set: the output directory,");
            System.out.println("      such as ios/Runner/Assets.xcassets/AppIcon.appiconset. It runs alone, without --android, --pwa or --preview.");
            System.out.println("--foreground supplies a separate adaptive foreground SVG (default: input SVG).");
            System.out.println("--monochrome supplies a separate themed icon SVG (default: adaptive foreground).");
            System.out.println("--preview writes a self-contained preview.html with Android views when --android is set.");
            System.out.println("--manifest-template preserves custom manifest fields and replaces the top-level icons array.");
            System.out.println("--background-color sets the Android adaptive, maskable, Apple touch and iOS app icon backgrounds (default: #ffffff).");
            System.out.println("--check compares expected files without writing. Exit 0 for a match, 1 for differences or errors.");
            System.out.println("--check also reports STALE files from earlier generations.");
            System.out.println("--clean generates the selected outputs and removes unchanged, previously generated stale files.");
            System.out.println("--config reads input, output and generation options from JSON. Paths are relative to the config file.");
            System.out.println("--version prints the version of app-icons.");
            return 0;
        }
        if (args.length == 1 && "--version".equals(args[0])) {
            // From the jar's manifest; classes run outside a built jar have none.
            String version = Main.class.getPackage().getImplementationVersion();
            System.out.println("app-icons " + (version == null ? "(version unknown)" : version));
            return 0;
        }
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.err.println(USAGE);
            return 2;
        } catch (IOException e) {
            System.err.println("app-icons: " + e.getMessage());
            return 1;
        }
        try {
            Path input = options.input();
            Path output = options.output();
            // ImageIO would otherwise write a temporary cache while discovering linked images.
            ImageIO.setUseCache(false);
            Set<Path> inputs = new LinkedHashSet<>();
            if (options.config() != null) {
                inputs.add(options.config());
            }
            IconDrawing drawing = SvgDrawing.of(input, inputs::add);
            IconDrawing foreground = options.foreground() == null ? drawing : SvgDrawing.of(options.foreground(), inputs::add);
            IconDrawing monochrome = options.monochrome() == null ? null : SvgDrawing.of(options.monochrome(), inputs::add);
            IconSet icons = options.iconSet(drawing, foreground, monochrome, null);
            if (options.template() != null) {
                inputs.add(options.template());
            }
            List<Path> outputs = icons.outputPaths(output);
            rejectInputOverwrites(outputs, inputs);
            if (options.android()) {
                AndroidResourceConflicts.check(output.toAbsolutePath().normalize(), outputs);
            }
            if (options.template() != null) {
                // A template changes the manifest contents, never the planned output paths.
                icons = options.iconSet(drawing, foreground, monochrome, Files.readString(options.template()));
            }
            Set<Path> catalog = allOutputPaths(output);
            if (options.check()) {
                var differences = icons.check(output);
                var stale = icons.staleOutputs(output, catalog);
                differences.forEach((path, reason) -> System.err.println(reason + " " + path));
                stale.forEach(path -> System.err.println("STALE " + path));
                if (!differences.isEmpty() || !stale.isEmpty()) {
                    return 1;
                }
                System.out.println("All expected files match.");
            } else {
                List<Path> written = icons.writeTracked(output, catalog, inputs, options.clean());
                written.forEach(System.out::println);
                if (options.ios()) {
                    reportUnlistedFiles(output, written);
                }
            }
            return 0;
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("app-icons: " + e.getMessage());
            return 1;
        }
    }

    private static void rejectInputOverwrites(List<Path> outputs, Set<Path> inputs) throws IOException {
        for (Path output : outputs) {
            if (Files.notExists(output)) {
                continue;
            }
            for (Path input : inputs) {
                if (Files.isSameFile(output, input)) {
                    throw new IOException("Output " + output + " conflicts with input file " + input);
                }
            }
        }
    }

    /** Xcode warns about each file in an app icon set that its Contents.json does not name, such as an older icon's sizes. */
    private static void reportUnlistedFiles(Path appiconset, List<Path> written) throws IOException {
        Set<Path> names = new HashSet<>();
        written.forEach(path -> names.add(path.getFileName()));
        List<Path> unlisted;
        try (var files = Files.list(appiconset)) {
            unlisted = files.filter(file -> !names.contains(file.getFileName()))
                    .filter(file -> !file.getFileName().toString().startsWith("."))
                    .sorted()
                    .toList();
        }
        if (!unlisted.isEmpty()) {
            System.err.println("app-icons: Contents.json does not name these files, so Xcode warns about each of them."
                    + " Delete them if they belong to the earlier icon:");
            unlisted.forEach(file -> System.err.println("  " + file));
        }
    }

    private static Set<Path> allOutputPaths(Path root) {
        // Enumerate the same presets without rendering. A tracking file cannot authorize arbitrary paths.
        IconDrawing drawing = (g, size) -> {};
        var catalog = IconSet.of(drawing);
        desktop(catalog).pwa("App").androidLauncher("").androidAdaptive("", drawing, Color.WHITE, Color.WHITE, drawing)
                .preview(Color.WHITE).iosAppIcon("");
        return Set.copyOf(catalog.outputPaths(root));
    }

    private static IconSet desktop(IconSet icons) {
        return icons.ico("app.ico").icns("app.icns").png("app.png", 512).pngs("png/icon-%d.png");
    }

    private record Options(Path input, Path output, boolean pwa, boolean check, boolean clean, boolean preview,
                           boolean android, boolean ios, Path foreground, Path monochrome, Path template, Color background, Path config) {
        static Options parse(String[] args) throws IOException {
            List<String> invocation = List.of(args);
            int index = invocation.indexOf("--config");
            if (index < 0) {
                return parseOptions(args, null);
            }
            Path config = Path.of(value(args, index + 1, "--config"));
            List<String> modes = new ArrayList<>(invocation);
            modes.subList(index, index + 2).clear();
            for (String mode : modes) {
                if (!mode.equals("--check") && !mode.equals("--clean")) {
                    throw new IllegalArgumentException("With --config, specify generation options in the file. Unexpected argument: " + mode);
                }
            }
            try {
                modes.addAll(ProjectConfig.arguments(config));
                return parseOptions(modes.toArray(String[]::new), config);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid project config " + config + ": " + e.getMessage(), e);
            }
        }

        private static Options parseOptions(String[] args, Path config) {
            List<String> paths = new ArrayList<>(2);
            Set<String> flags = new HashSet<>();
            Path template = null;
            Path foreground = null;
            Path monochrome = null;
            Color background = Color.WHITE;
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                if (!arg.startsWith("--")) {
                    paths.add(arg);
                    continue;
                }
                if (!flags.add(arg)) {
                    throw new IllegalArgumentException("Repeated option: " + arg);
                }
                switch (arg) {
                    case "--pwa", "--check", "--clean", "--preview", "--android", "--ios" -> { }
                    case "--foreground" -> foreground = Path.of(value(args, ++i, arg));
                    case "--monochrome" -> monochrome = Path.of(value(args, ++i, arg));
                    case "--manifest-template" -> template = Path.of(value(args, ++i, arg));
                    case "--background-color" -> {
                        String color = value(args, ++i, arg);
                        if (!color.matches("#[0-9a-fA-F]{6}")) {
                            throw new IllegalArgumentException("Expected #RRGGBB for " + arg);
                        }
                        background = Color.decode(color);
                    }
                    default -> throw new IllegalArgumentException("Unknown option: " + arg);
                }
            }
            boolean pwa = flags.contains("--pwa");
            boolean preview = flags.contains("--preview");
            boolean android = flags.contains("--android");
            boolean ios = flags.contains("--ios");
            if (flags.contains("--check") && flags.contains("--clean")) {
                throw new IllegalArgumentException("--check and --clean cannot be combined");
            }
            if (ios && (android || pwa || preview)) {
                // Xcode warns about every file in an app icon set that is not the icon.
                throw new IllegalArgumentException("--ios writes into an app icon set of its own and cannot be combined"
                        + " with --android, --pwa or --preview");
            }
            if (!android && foreground != null) {
                throw new IllegalArgumentException("--foreground requires --android");
            }
            if (!android && monochrome != null) {
                throw new IllegalArgumentException("--monochrome requires --android");
            }
            if (!pwa && template != null) {
                throw new IllegalArgumentException("Manifest templates require --pwa");
            }
            if (!pwa && !preview && !android && !ios && flags.contains("--background-color")) {
                throw new IllegalArgumentException("Icon backgrounds require --android, --ios, --pwa or --preview");
            }
            if (paths.size() != 2) {
                throw new IllegalArgumentException("Expected the SVG path and output directory");
            }
            Path output = Path.of(paths.get(1));
            if (ios) {
                // Writing Contents.json anywhere else, such as the ios folder itself, would only add a stray file.
                Path set = output.toAbsolutePath().normalize().getFileName();
                if (set == null || !set.toString().toLowerCase(Locale.ROOT).endsWith(".appiconset")) {
                    throw new IllegalArgumentException("With --ios, the output directory is the app icon set itself,"
                            + " such as ios/Runner/Assets.xcassets/AppIcon.appiconset: " + output);
                }
            }
            return new Options(Path.of(paths.get(0)), output, pwa, flags.contains("--check"), flags.contains("--clean"), preview,
                    android, ios, foreground, monochrome, template, background, config);
        }

        private static String value(String[] args, int index, String option) {
            if (index == args.length || args[index].isBlank() || args[index].startsWith("--")) {
                throw new IllegalArgumentException("Missing value for " + option);
            }
            return args[index];
        }

        IconSet iconSet(IconDrawing drawing, IconDrawing foregroundDrawing, IconDrawing monochromeDrawing,
                        String manifestTemplate) {
            IconSet icons = IconSet.of(drawing);
            if (android) {
                icons.androidLauncher("").androidAdaptive("", foregroundDrawing, background, background, monochromeDrawing);
            }
            if (ios) {
                icons.iosAppIcon("", background);
            }
            if (pwa) {
                String name = input.getFileName().toString().replaceFirst("(?i)\\.svg$", "").strip();
                icons.pwa(name.isEmpty() ? "App" : name, background, manifestTemplate);
            } else if (!preview && !android && !ios) {
                desktop(icons);
            }
            if (preview) {
                if (android) {
                    icons.androidPreview(foregroundDrawing, background, pwa, monochromeDrawing);
                } else {
                    icons.preview(background);
                }
            }
            return icons;
        }
    }
}
