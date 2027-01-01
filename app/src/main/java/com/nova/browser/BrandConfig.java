package com.nova.browser;

/**
 * Central Brand & Repository Configuration.
 * To rename this browser in the future:
 *   1. Edit the display strings below.
 *   2. Update app_name in app/src/main/res/values/strings.xml (launcher icon name).
 *   3. Keep applicationId "com.nova.browser" unchanged in app/build.gradle so
 *      existing users keep receiving seamless in-place OTA updates without uninstalling.
 */
public final class BrandConfig {
    private BrandConfig() {}

    public static final String APP_NAME = "NOVA Browser";
    public static final String SHORT_NAME = "NOVA";
    public static final String EDITION_NAME = "Sovereign Edition";
    public static final String HOME_WORDMARK = "NOVA BROWSER";
    public static final String SHIELD_NAME = "NOVA Shield";
    public static final String MAIL_NAME = "NOVA Temp Mail";
    public static final String DOWNLOADER_NAME = "NOVA 4x Downloads";
    public static final String HOME_SCHEME = "nova://home";
    public static final String HOME_BASE_URL = "https://nova.browser";

    public static final String DEV_NAME = "Shah Alam Laskar";
    public static final String DEV_EMAIL = "shahalamlaskar.official@gmail.com";
    public static final String GITHUB_OWNER = "shahalamlaskarofficial";
    public static final String GITHUB_REPO = "Nova-Browser--advanced-";
    public static final String GITHUB_PROFILE_URL = "https://github.com/" + GITHUB_OWNER;
    public static final String RELEASES_API_URL =
            "https://api.github.com/repos/" + GITHUB_OWNER + "/" + GITHUB_REPO + "/releases/latest";
    public static final String RELEASES_PAGE_URL =
            "https://github.com/" + GITHUB_OWNER + "/" + GITHUB_REPO + "/releases";
}
