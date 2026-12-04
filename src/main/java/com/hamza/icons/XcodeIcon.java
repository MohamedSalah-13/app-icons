package com.hamza.icons;

/**
 * What an Xcode app icon set ({@code AppIcon.appiconset}) holds for an iOS app's icon: one 1024-pixel image, from
 * which Xcode 14 and later make every size the device and the App Store need, and the {@code Contents.json} naming it.
 */
final class XcodeIcon {
    static final String IMAGE = "AppIcon-1024.png";
    static final String CONTENTS = "Contents.json";
    static final int SIZE = 1024;

    /** As Xcode writes it, so that opening the set in Xcode leaves the file as it is. */
    static final String CONTENTS_JSON = """
            {
              "images" : [
                {
                  "filename" : "%s",
                  "idiom" : "universal",
                  "platform" : "ios",
                  "size" : "%dx%d"
                }
              ],
              "info" : {
                "author" : "xcode",
                "version" : 1
              }
            }
            """.formatted(IMAGE, SIZE, SIZE);

    private XcodeIcon() {
    }

    static String path(String appiconset, String file) {
        return appiconset.isEmpty() || appiconset.endsWith("/") ? appiconset + file : appiconset + "/" + file;
    }
}
