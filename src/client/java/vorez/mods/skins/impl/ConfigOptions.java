package vorez.mods.skins.impl;

import vorez.mods.skins.impl.CustomServersList.CustomServersList;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;

public class ConfigOptions {
    public boolean shareCached;

    public boolean useCachedSkin;
    public boolean useCachedCape;

    public boolean rememberSkin;
    public boolean rememberCape;

    @Comment("Stops futile attempts to connect to image provider servers when there is no internet connection")
    public boolean smartInternetCheck;

    @Comment("Uses the official Minecraft skin and cape provider")
    public boolean useMojang;

    @Comment("Uses direct texture lookup, bypassing Minecraft's session service. Can help if Minecraft's session service is replaced by a third-party service.")
    public boolean useDirectMojangTextureLookup;

    @Comment("Uses Crafatar as a fallback skin/cape provider")
    public boolean useCrafatar;

    @Comment("Custom URLs for skins and capes")
    public boolean useCustomServer;

    public boolean allowHTTP;

    public CustomServersList customServersList;

    public String linkCustomServerSkin;
    public String linkCustomServerCape;

    public boolean allowHDPlayers;

    @Comment("The maximum resolutions of HD images from custom servers.\n128 = 128x128\n256 = 256x256\n512 = 512x512\n1024 = 1024x1024\n2048 = 2048x2048\n4096 = 4096x4096\n-1 = any")
    public int maxHDResolution;

    @Comment("Disables the heads in the tab menu")
    public boolean disablePlayerHeads;

    public int appearanceDelay;
    public boolean smoothInitialization;

    @Comment("Displays warnings in the logs")
    public boolean logInfo;

    public String[] copyLinks = new String[10];

    public ConfigOptions defaultOptions() {
        shareCached = true;

        useCachedSkin = true;
        useCachedCape = true;

        rememberSkin = true;
        rememberCape = true;

        useMojang = true;
        useDirectMojangTextureLookup = false;

        smartInternetCheck = true;

        useCustomServer = false;
        maxHDResolution = 128;

        allowHTTP = true;
        allowHDPlayers = false;

        customServersList = CustomServersList.CUSTOM;

        linkCustomServerSkin = "https://example.com/skins/%auto%";
        linkCustomServerCape = "https://example.com/capes/%auto%";

        disablePlayerHeads = false;

        appearanceDelay = 1000;
        smoothInitialization = true;

        useCrafatar = false;

        logInfo = true;

        Arrays.fill(copyLinks, "");

        return this;
    }

    public boolean validate() {
        boolean any = false;

        if (copyLinks == null) {
            copyLinks = new String[10];
            Arrays.fill(copyLinks, "");
            any = true;
        } else {
            for (int i = 0; i < copyLinks.length; i++) {
                if (copyLinks[i] == null) {
                    copyLinks[i] = "";
                    any = true;
                }
            }
        }

        if (customServersList == null) {
            customServersList = CustomServersList.CUSTOM;
            any = true;
        }

        if (linkCustomServerSkin == null) {
            linkCustomServerSkin = "https://example.com/skins/%auto%";
            any = true;
        }

        if (linkCustomServerCape == null) {
            linkCustomServerCape = "https://example.com/capes/%auto%";
            any = true;
        }

        if (appearanceDelay < 0 || appearanceDelay > 3000) {
            appearanceDelay = Math.clamp(appearanceDelay, 0, 3000);
            any = true;
        }

        if (maxHDResolution != 128
                && maxHDResolution != 256
                && maxHDResolution != 512
                && maxHDResolution != 1024
                && maxHDResolution != 2048
                && maxHDResolution != 4096
                && maxHDResolution != -1) {

            maxHDResolution = 128;
            any = true;
        }

        return any;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Comment {
        String value();
    }
}
