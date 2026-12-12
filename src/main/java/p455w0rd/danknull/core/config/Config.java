package p455w0rd.danknull.core.config;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;
import p455w0rd.danknull.core.config.Config.Integration.MouseTweaks;
import p455w0rd.danknull.items.DankNullTier;

public final class Config {

    public static final class General {
        public static final String CATEGORY = Configuration.CATEGORY_GENERAL;
        public static boolean legacyRecipes;
        public static boolean disableDankDyeing;
        public static boolean disableBucketInteractions;
        public static boolean disableDock;
        public static boolean allowDockInsertion;
        private static OreDict oreDict = new OreDict(false, OreDict.DEFAULT_BLACKLIST,
                OreDict.DEFAULT_WHITELIST);

        public static OreDict getOreDict() {
            return oreDict;
        }

        public static final class Capacity {
            public static final String CATEGORY = General.CATEGORY + Configuration.CATEGORY_SPLITTER
                    + "capacity";

            private static final int[] maxStackSizes = new int[DankNullTier.VALUES.length];

            public static int getMax(final DankNullTier tier) {
                if (tier.isCreative()) {
                    return Integer.MAX_VALUE;
                }
                final int max = maxStackSizes[tier.ordinal()];
                return max > 0 ? max : tier.getDefaultMaxStackSize();
            }

            public static int[] getMaxStackSizes() {
                return maxStackSizes.clone();
            }
        }
    }

    public static final class OreDict {
        private static final String[] DEFAULT_BLACKLIST = { "head", "itemSkull" };
        private static final String[] DEFAULT_WHITELIST = {};

        public final boolean disabled;
        public final Set<String> blacklist;
        public final Set<String> whitelist;

        public OreDict(final boolean disabled, final String[] blacklist, final String[] whitelist) {
            this.disabled = disabled;
            this.blacklist = toOreNameSet(blacklist);
            this.whitelist = toOreNameSet(whitelist);
        }

        private static Set<String> toOreNameSet(final String[] entries) {
            final Set<String> names = new HashSet<>();
            for (final String entry : entries) {
                final String name = entry.trim();
                if (!name.isEmpty()) {
                    names.add(name);
                }
            }

            return names;
        }

        public List<String> getNames(final ItemStack stack) {
            final List<String> names = new ArrayList<>();
            if (!this.disabled && !stack.isEmpty()) {
                for (final int id : OreDictionary.getOreIDs(stack)) {
                    final String name = OreDictionary.getOreName(id);
                    if (!"Unknown".equals(name) && (this.whitelist.isEmpty()
                            ? !this.blacklist.contains(name)
                            : this.whitelist.contains(name))) {
                        names.add(name);
                    }
                }
            }
            return names;
        }
    }

    @SideOnly(Side.CLIENT)
    public static final class Client {
        private static NetworkManager serverConnection;
        private static int[] serverMaxStackSizes;
        private static OreDict serverOreDict;
        private static boolean serverDisableBucketInteractions;

        public static int getCapacity(final DankNullTier tier) {
            final int maxStackSize = serverMaxStackSizes == null ? 0 : serverMaxStackSizes[tier.ordinal()];
            return maxStackSize > 0 ? maxStackSize : General.Capacity.getMax(tier);
        }

        public static OreDict getOreDict() {
            return serverOreDict == null ? General.getOreDict() : serverOreDict;
        }

        public static boolean areBucketInteractionsDisabled() {
            return serverConnection == null ? General.disableBucketInteractions : serverDisableBucketInteractions;
        }

        public static void setServerSettings(final NetworkManager connection, final int[] maxStackSizes,
                final OreDict oreDict, final boolean disableBucketInteractions) {
            serverConnection = connection;
            serverMaxStackSizes = maxStackSizes;
            serverOreDict = oreDict;
            serverDisableBucketInteractions = disableBucketInteractions;
        }

        public static void clearServerSettings(final NetworkManager connection) {
            if (serverConnection == connection) {
                serverConnection = null;
                serverMaxStackSizes = null;
                serverOreDict = null;
                serverDisableBucketInteractions = false;
            }
        }
    }

    public static final class Misc {
        public static final String CATEGORY = Configuration.CATEGORY_CLIENT
                + Configuration.CATEGORY_SPLITTER + "misc";
        private static final String SNEAK_CLICK_OPENING = "sneakClickOpening";

        public static boolean sneakClickOpening;

        public static void setSneakClickOpening(final boolean enabled) {
            sneakClickOpening = enabled;
            config.getCategory(CATEGORY).get(SNEAK_CLICK_OPENING).set(enabled);
            config.save();
        }
    }

    public static final class Legacy {
        public static final String CATEGORY = Configuration.CATEGORY_CLIENT
                + Configuration.CATEGORY_SPLITTER + "legacy";
        private static final String HUD = "hud";
        private static final String DEFAULT_DISPLAY_NAME = "/dank/null";
        private static final String[] DISPLAY_NAMES = { DEFAULT_DISPLAY_NAME, "/dev/null", "/dank/void" };

        private static String displayName = DEFAULT_DISPLAY_NAME;
        public static boolean toolTips;
        public static boolean hud;
        public static boolean itemGlint;
        public static boolean itemGlintSlow;
        public static boolean superShine;
        public static boolean onlyCycleBlocks;

        public static void setHud(final boolean enabled) {
            hud = enabled;
            config.getCategory(CATEGORY).get(HUD).set(enabled);
            config.save();
        }

        public static String formatDisplayName(final String localizedName) {
            return localizedName.replace(DEFAULT_DISPLAY_NAME, displayName);
        }
    }

    public static final class Hud {
        private static final String SHOW = "show";
        public static final String CATEGORY = Configuration.CATEGORY_CLIENT
                + Configuration.CATEGORY_SPLITTER + "hud";
        public static final String POSITION_CATEGORY = CATEGORY + Configuration.CATEGORY_SPLITTER + "position";
        public static final double DEFAULT_MODERN_X = 0.975;

        public static boolean show;
        private static double modernX;
        private static double modernY;
        private static double legacyX;
        private static double legacyY;

        public static void setShow(final boolean enabled) {
            show = enabled;
            config.getCategory(CATEGORY).get(SHOW).set(enabled);
            config.save();
        }

        public static double getX(final boolean legacy) {
            return legacy ? legacyX : modernX;
        }

        public static double getY(final boolean legacy) {
            return legacy ? legacyY : modernY;
        }

        public static void setPosition(final boolean legacy, final double x, final double y) {
            final String prefix = legacy ? "legacy" : "modern";
            config.getCategory(POSITION_CATEGORY).get(prefix + "X").set(x);
            config.getCategory(POSITION_CATEGORY).get(prefix + "Y").set(y);
            loadPositions();
            config.save();
        }

        private static void loadPositions() {
            modernX = readPosition("modernX", DEFAULT_MODERN_X, "left", "right");
            modernY = readPosition("modernY", 1D, "top", "bottom");
            legacyX = readPosition("legacyX", 1D, "left", "right");
            legacyY = readPosition("legacyY", 1D, "top", "bottom");
        }

        private static double readPosition(final String key, final double defaultValue,
                final String start, final String end) {
            final double value = config.get(POSITION_CATEGORY, key, defaultValue,
                    "HUD position from " + start + " (0) to " + end + " (1)", 0D, 1D)
                    .setShowInGui(false).getDouble();
            return value >= 0D && value <= 1D ? value : defaultValue;
        }
    }

    public static final class Integration {
        public static final String CATEGORY = Configuration.CATEGORY_CLIENT
                + Configuration.CATEGORY_SPLITTER + "integration";

        public static final class MouseTweaks {
            public static final String CATEGORY = Integration.CATEGORY
                    + Configuration.CATEGORY_SPLITTER + "mouseTweaks";

            public static int mouseTweaksAutoSortDelayMillis;
        }
    }

    public static final class ToolTips {
        public static final String CATEGORY = Configuration.CATEGORY_CLIENT
                + Configuration.CATEGORY_SPLITTER + "tooltips";

        public static final class Formatting {
            public static final String CATEGORY = ToolTips.CATEGORY
                    + Configuration.CATEGORY_SPLITTER + "formatting";
            public static final String GENERIC_CATEGORY = CATEGORY
                    + Configuration.CATEGORY_SPLITTER + "generic";
            public static final String HEADER_CATEGORY = GENERIC_CATEGORY
                    + Configuration.CATEGORY_SPLITTER + "header";
            public static final String HINT_CATEGORY = GENERIC_CATEGORY
                    + Configuration.CATEGORY_SPLITTER + "hint";
            public static final String HINT_VALUE_CATEGORY = GENERIC_CATEGORY
                    + Configuration.CATEGORY_SPLITTER + "hintvalue";

            public static final String TIER_COLOR = "tier";

            // A null color uses the Dank's tier color
            @Nullable
            public static TextFormatting headerColor = TextFormatting.WHITE;
            @Nullable
            public static TextFormatting hintColor = TextFormatting.GRAY;
            @Nullable
            public static TextFormatting valueColor;

            public static String headerStyle = TextFormatting.UNDERLINE.toString();
            public static String hintStyle = "";
            public static String valueStyle = "";

            public static final class Count {
                public static final String CATEGORY = Formatting.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "count";
                public static final String HINT_CATEGORY = CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "hint";
                public static final String HINT_VALUE_CATEGORY = CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "hintvalue";

                @Nullable
                public static TextFormatting hintColor = TextFormatting.GRAY;
                @Nullable
                public static TextFormatting valueColor = TextFormatting.GRAY;
                public static String hintStyle = "";
                public static String valueStyle = "";
            }

            public static final class Ghost {
                public static final String CATEGORY = Formatting.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "ghost";
                public static final String NAME_CATEGORY = CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "name";
                public static final String DELETE_CATEGORY = CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "delete";

                @Nullable
                public static TextFormatting nameColor = TextFormatting.GRAY;
                @Nullable
                public static TextFormatting deleteColor = TextFormatting.GRAY;
                public static String nameStyle = "";
                public static String deleteStyle = "";
            }

            public static final class Dyed {
                public static final String CATEGORY = Formatting.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "dyed";

                @Nullable
                public static TextFormatting color = TextFormatting.GRAY;
                public static String style = TextFormatting.ITALIC.toString();
            }

            @Nullable
            private static TextFormatting parseColor(final String value,
                    @Nullable final TextFormatting fallback) {
                if (TIER_COLOR.equalsIgnoreCase(value)) {
                    return null;
                }

                final TextFormatting color = TextFormatting.getValueByName(value);
                return color != null && color.isColor() ? color : fallback;
            }
        }

        public static final class Visibility {
            public static final String CATEGORY = ToolTips.CATEGORY
                    + Configuration.CATEGORY_SPLITTER + "visibility";

            public static final String DEFAULT = "default";
            public static final String ALWAYS_DISPLAY = "alwaysDisplay";
            public static final String HIDE = "hide";

            public static final class Misc {
                public static final String CATEGORY = Visibility.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "misc";

                public static boolean alwaysDisplayToolTips;
                public static boolean showHiddenToolTipsOnSectionDisplay;
                public static String deleteCreativeSlot;
                public static String dyed;
                public static String itemsPerSlot;
                public static String numberOfSlots;
                public static String preview;
            }

            public static final class Count {
                public static final String CATEGORY = Visibility.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "count";

                public static String visibility;
                public static int threshold;
            }

            public static final class OreDict {
                public static final String CATEGORY = Visibility.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "oredict";

                public static String header;
                public static String conversions;
                public static String keybind;
            }

            public static final class Extraction {
                public static final String CATEGORY = Visibility.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "extraction";

                public static String header;
                public static String changeMode;
            }

            public static final class Placement {
                public static final String CATEGORY = Visibility.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "placement";

                public static String header;
                public static String changeMode;
            }

            public static final class Sort {
                public static final String CATEGORY = Visibility.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "sort";

                public static String autoSort;
                public static String changeMode;
                public static String header;
                public static String keybind;
                public static String reorder;
            }

            public static final class Selection {
                public static final String CATEGORY = Visibility.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "selection";

                public static String header;
                public static String keybind;
            }

            public static final class Ghost {
                public static final String CATEGORY = Visibility.CATEGORY
                        + Configuration.CATEGORY_SPLITTER + "ghost";

                public static String delete;
            }
        }
    }

    private static Configuration config;
    private static final boolean DEBUG_RESET = false;

    public static void load(final File configDirectory) {
        final File configFile = new File(configDirectory, "DankVoidAlpha.cfg");

        if (DEBUG_RESET) {
            try {
                Files.deleteIfExists(configFile.toPath());
            } catch (IOException e) {
                throw new UncheckedIOException("Could not reset " + configFile, e);
            }
        }

        config = new Configuration(configFile);
        General.legacyRecipes = config.getBoolean("legacyRecipes", General.CATEGORY, false,
                "Use the original crafting recipes");
        General.disableDankDyeing = config.getBoolean("disableDankDyeing", General.CATEGORY, false,
                "Disables dyeing Danks");
        General.disableBucketInteractions = config.getBoolean("disableBuckets", General.CATEGORY, false,
                "Disable bucket interactions within the Dank");
        General.disableDock = config.getBoolean("disableDock", General.CATEGORY, false,
                "Disable docking Danks and accessing docked Danks");
        General.allowDockInsertion = config.getBoolean("allowDockInsertion", General.CATEGORY, true,
                "Allow automation for docked Danks");
        General.oreDict = new OreDict(
                config.getBoolean("disableOreDictMode", General.CATEGORY, false,
                        "Disable Ore Dictionary conversions"),
                config.getStringList("oreDictBlacklist", General.CATEGORY, OreDict.DEFAULT_BLACKLIST,
                        "Blacklisted Ore Dictionary conversions"),
                config.getStringList("oreDictWhitelist", General.CATEGORY, OreDict.DEFAULT_WHITELIST,
                        "Whitelisted Ore Dictionary conversions. A non-empty whitelist overrides the blacklist"));
        for (final DankNullTier tier : DankNullTier.VALUES) {
            if (!tier.isCreative()) {
                final String key = tier.name().toLowerCase(Locale.ROOT);
                General.Capacity.maxStackSizes[tier.ordinal()] = config.getInt(key,
                        General.Capacity.CATEGORY, tier.getDefaultMaxStackSize(),
                        1, Integer.MAX_VALUE,
                        "Maximum items per slot for the " + tier.NAME + " Dank (original: "
                                + tier.getLegacyMaxStackSize() + ")");
            }
        }

        config.setCategoryLanguageKey(Misc.CATEGORY, "config.dankVoid.misc");
        config.setCategoryLanguageKey(Legacy.CATEGORY, "config.dankVoid.legacy");
        config.getCategory(Legacy.CATEGORY).setPropertyOrder(new ArrayList<>(Arrays.asList(
                "displayName", Legacy.HUD, "tooltips", "onlyCycleBlocks", "superShine", "glint", "glintSlow")));
        config.setCategoryLanguageKey(Hud.CATEGORY, "config.dankVoid.hud");
        config.setCategoryLanguageKey(Hud.POSITION_CATEGORY, "config.dankVoid.hud.position");
        config.setCategoryLanguageKey(Integration.CATEGORY, "config.dankVoid.integration");
        config.setCategoryLanguageKey(MouseTweaks.CATEGORY, "config.dankVoid.integration.mouseTweaks");
        config.setCategoryLanguageKey(ToolTips.CATEGORY, "config.dankVoid.tooltips");
        config.setCategoryLanguageKey(ToolTips.Formatting.CATEGORY, "config.dankVoid.tooltips.formatting");
        config.setCategoryLanguageKey(ToolTips.Formatting.GENERIC_CATEGORY,
                "config.dankVoid.tooltips.formatting.generic");
        config.setCategoryLanguageKey(ToolTips.Formatting.HEADER_CATEGORY,
                "config.dankVoid.tooltips.formatting.header");
        config.setCategoryLanguageKey(ToolTips.Formatting.HINT_CATEGORY,
                "config.dankVoid.tooltips.formatting.hint");
        config.setCategoryLanguageKey(ToolTips.Formatting.HINT_VALUE_CATEGORY,
                "config.dankVoid.tooltips.formatting.hintValue");
        config.setCategoryLanguageKey(ToolTips.Formatting.Count.CATEGORY,
                "config.dankVoid.tooltips.formatting.count");
        config.setCategoryLanguageKey(ToolTips.Formatting.Count.HINT_CATEGORY,
                "config.dankVoid.tooltips.formatting.count.hint");
        config.setCategoryLanguageKey(ToolTips.Formatting.Count.HINT_VALUE_CATEGORY,
                "config.dankVoid.tooltips.formatting.count.hintValue");
        config.setCategoryLanguageKey(ToolTips.Formatting.Ghost.CATEGORY,
                "config.dankVoid.tooltips.formatting.ghost");
        config.setCategoryLanguageKey(ToolTips.Formatting.Ghost.NAME_CATEGORY,
                "config.dankVoid.tooltips.formatting.ghost.name");
        config.setCategoryLanguageKey(ToolTips.Formatting.Ghost.DELETE_CATEGORY,
                "config.dankVoid.tooltips.formatting.ghost.delete");
        config.setCategoryLanguageKey(ToolTips.Formatting.Dyed.CATEGORY,
                "config.dankVoid.tooltips.formatting.dyed");
        config.setCategoryLanguageKey(ToolTips.Visibility.CATEGORY, "config.dankVoid.tooltips.visibility");
        config.setCategoryLanguageKey(ToolTips.Visibility.Misc.CATEGORY,
                "config.dankVoid.tooltips.visibility.misc");
        config.setCategoryLanguageKey(ToolTips.Visibility.Count.CATEGORY,
                "config.dankVoid.tooltips.visibility.count");
        config.setCategoryLanguageKey(ToolTips.Visibility.OreDict.CATEGORY,
                "config.dankVoid.tooltips.visibility.oreDict");
        config.setCategoryLanguageKey(ToolTips.Visibility.Extraction.CATEGORY,
                "config.dankVoid.tooltips.visibility.extraction");
        config.setCategoryLanguageKey(ToolTips.Visibility.Sort.CATEGORY,
                "config.dankVoid.tooltips.visibility.sort");
        config.setCategoryLanguageKey(ToolTips.Visibility.Placement.CATEGORY,
                "config.dankVoid.tooltips.visibility.placement");
        config.setCategoryLanguageKey(ToolTips.Visibility.Selection.CATEGORY,
                "config.dankVoid.tooltips.visibility.selection");
        config.setCategoryLanguageKey(ToolTips.Visibility.Ghost.CATEGORY,
                "config.dankVoid.tooltips.visibility.ghost");
        sync();
    }

    public static Configuration getConfig() {
        return config;
    }

    private static String readTooltipStyle(final String category, final boolean underlineByDefault) {
        return readToolTipStyle(category, underlineByDefault, false);
    }

    private static String readToolTipStyle(final String category, final boolean underlineByDefault,
            final boolean italicByDefault) {
        final StringBuilder style = new StringBuilder();
        if (config.getBoolean("bold", category, false,
                "Make the text bold", "config.dankVoid.tooltips.formatting.bold")) {
            style.append(TextFormatting.BOLD);
        }
        if (config.getBoolean("italic", category, italicByDefault,
                "Italicize the text", "config.dankVoid.tooltips.formatting.italic")) {
            style.append(TextFormatting.ITALIC);
        }
        if (config.getBoolean("underline", category, underlineByDefault,
                "Underline the text", "config.dankVoid.tooltips.formatting.underline")) {
            style.append(TextFormatting.UNDERLINE);
        }
        return style.toString();
    }

    public static void sync() {
        // #region Client

        Misc.sneakClickOpening = config.getBoolean(Misc.SNEAK_CLICK_OPENING, Misc.CATEGORY, true,
                "Open held Danks by sneaking and right-clicking", "config.dankVoid.misc.sneakClickOpening");

        Hud.show = config.getBoolean(Hud.SHOW, Hud.CATEGORY, true,
                "Show the HUD while holding a Dank", "config.dankVoid.hud.show");
        Hud.loadPositions();

        MouseTweaks.mouseTweaksAutoSortDelayMillis = config.getInt("autoSortDelayMillis",
                MouseTweaks.CATEGORY, 1000, 0, Integer.MAX_VALUE,
                "Milliseconds to wait after the last scroll before resuming auto-sort",
                "config.dankVoid.integration.mouseTweaks.autoSortDelay");

        // #region Legacy
        Legacy.displayName = config.getString("displayName", Legacy.CATEGORY,
                Legacy.DEFAULT_DISPLAY_NAME,
                "Choose the display name for Dank items",
                Legacy.DISPLAY_NAMES, "config.dankVoid.legacy.displayName");
        Legacy.toolTips = config.getBoolean("tooltips", Legacy.CATEGORY, false,
                "Use the old /dank/null-style tooltips",
                "config.dankVoid.legacy.tooltips");
        Legacy.hud = config.getBoolean(Legacy.HUD, Legacy.CATEGORY, false,
                "Use the original /dank/null HUD layout",
                "config.dankVoid.legacy.hud");
        Legacy.itemGlint = config.getBoolean("glint", Legacy.CATEGORY, true,
                "Show the enchantment glint on Dank items",
                "config.dankVoid.legacy.glint");
        Legacy.itemGlintSlow = config.getBoolean("glintSlow", Legacy.CATEGORY, true,
                "Slow the enchantment glint",
                "config.dankVoid.legacy.glint.slow");
        Legacy.superShine = config.getBoolean("superShine", Legacy.CATEGORY, false,
                "Use the original Super Shine glint",
                "config.dankVoid.legacy.superShine");
        Legacy.onlyCycleBlocks = config.getBoolean("onlyCycleBlocks", Legacy.CATEGORY, false,
                "Only cycle through blocks while holding a Dank if it contains any blocks",
                "config.dankVoid.legacy.onlyCycleBlocks");
        // #endregion

        // #region ToolTips
        // #region Formatting
        final List<String> tooltipColors = new ArrayList<>();
        for (final TextFormatting formatting : TextFormatting.values()) {
            if (formatting.isColor()) {
                tooltipColors.add(formatting.getFriendlyName());
            }
        }

        tooltipColors.add(ToolTips.Formatting.TIER_COLOR);
        final String[] colorOptions = tooltipColors.toArray(new String[0]);
        final String[] colorTranslationKeys = new String[colorOptions.length];
        for (int i = 0; i < colorOptions.length; i++) {
            colorTranslationKeys[i] = "config.dankVoid.tooltips.formatting.color." + colorOptions[i];
        }
        final String headerColor = config.getString("color", ToolTips.Formatting.HEADER_CATEGORY,
                TextFormatting.WHITE.getFriendlyName(), "The color of the tooltip section headers",
                colorOptions, colorTranslationKeys, "config.dankVoid.tooltips.formatting.header.color");
        final String hintColor = config.getString("color", ToolTips.Formatting.HINT_CATEGORY,
                TextFormatting.GRAY.getFriendlyName(), "The color of the hints",
                colorOptions, colorTranslationKeys, "config.dankVoid.tooltips.formatting.hint.color");
        final String valueColor = config.getString("color", ToolTips.Formatting.HINT_VALUE_CATEGORY,
                ToolTips.Formatting.TIER_COLOR, "The color of the hint values/shortcuts",
                colorOptions, colorTranslationKeys,
                "config.dankVoid.tooltips.formatting.hintValue.color");
        ToolTips.Formatting.headerColor = ToolTips.Formatting.parseColor(headerColor, TextFormatting.WHITE);
        ToolTips.Formatting.hintColor = ToolTips.Formatting.parseColor(hintColor, TextFormatting.GRAY);
        ToolTips.Formatting.valueColor = ToolTips.Formatting.parseColor(valueColor, null);
        ToolTips.Formatting.headerStyle = readTooltipStyle(ToolTips.Formatting.HEADER_CATEGORY, true);
        ToolTips.Formatting.hintStyle = readTooltipStyle(ToolTips.Formatting.HINT_CATEGORY, false);
        ToolTips.Formatting.valueStyle = readTooltipStyle(ToolTips.Formatting.HINT_VALUE_CATEGORY, false);

        final String countHintColor = config.getString("color", ToolTips.Formatting.Count.HINT_CATEGORY,
                TextFormatting.GRAY.getFriendlyName(), "The color of the Count tooltip",
                colorOptions, colorTranslationKeys,
                "config.dankVoid.tooltips.formatting.count.hint.color");
        final String countValueColor = config.getString("color", ToolTips.Formatting.Count.HINT_VALUE_CATEGORY,
                TextFormatting.GRAY.getFriendlyName(), "The color of the Count number",
                colorOptions, colorTranslationKeys,
                "config.dankVoid.tooltips.formatting.count.hintValue.color");
        ToolTips.Formatting.Count.hintColor = ToolTips.Formatting.parseColor(countHintColor,
                TextFormatting.GRAY);
        ToolTips.Formatting.Count.valueColor = ToolTips.Formatting.parseColor(countValueColor,
                TextFormatting.GRAY);
        ToolTips.Formatting.Count.hintStyle = readTooltipStyle(ToolTips.Formatting.Count.HINT_CATEGORY, false);
        ToolTips.Formatting.Count.valueStyle = readTooltipStyle(ToolTips.Formatting.Count.HINT_VALUE_CATEGORY,
                false);

        final String ghostNameColor = config.getString("color", ToolTips.Formatting.Ghost.NAME_CATEGORY,
                TextFormatting.GRAY.getFriendlyName(), "The color of the ghost item's name",
                colorOptions, colorTranslationKeys,
                "config.dankVoid.tooltips.formatting.ghost.name.color");
        final String ghostDeleteColor = config.getString("color", ToolTips.Formatting.Ghost.DELETE_CATEGORY,
                TextFormatting.GRAY.getFriendlyName(), "The color of the Right Click to Delete hint",
                colorOptions, colorTranslationKeys,
                "config.dankVoid.tooltips.formatting.ghost.delete.color");
        ToolTips.Formatting.Ghost.nameColor = ToolTips.Formatting.parseColor(ghostNameColor,
                TextFormatting.GRAY);
        ToolTips.Formatting.Ghost.deleteColor = ToolTips.Formatting.parseColor(ghostDeleteColor,
                TextFormatting.GRAY);
        ToolTips.Formatting.Ghost.deleteStyle = readTooltipStyle(ToolTips.Formatting.Ghost.DELETE_CATEGORY,
                false);

        final String dyedColor = config.getString("color", ToolTips.Formatting.Dyed.CATEGORY,
                TextFormatting.GRAY.getFriendlyName(), "The color of the Dyed tooltip",
                colorOptions, colorTranslationKeys, "config.dankVoid.tooltips.formatting.dyed.color");
        ToolTips.Formatting.Dyed.color = ToolTips.Formatting.parseColor(dyedColor, TextFormatting.GRAY);
        ToolTips.Formatting.Dyed.style = readToolTipStyle(ToolTips.Formatting.Dyed.CATEGORY, false, true);
        // #endregion

        // #region Visibility
        final String[] options = new String[] {
                ToolTips.Visibility.DEFAULT,
                ToolTips.Visibility.ALWAYS_DISPLAY,
                ToolTips.Visibility.HIDE };
        final String[] optionTranslationKeys = new String[] {
                "config.dankVoid.tooltips.visibility.default",
                "config.dankVoid.tooltips.visibility.alwaysDisplay",
                "config.dankVoid.tooltips.visibility.hide"
        };

        ToolTips.Visibility.Misc.alwaysDisplayToolTips = config.getBoolean("alwaysDisplayToolTips",
                ToolTips.Visibility.Misc.CATEGORY, false,
                "Always display tooltips regardless of Shift being held",
                "config.dankVoid.tooltips.visibility.misc.alwaysDisplayTooltips");
        ToolTips.Visibility.Misc.deleteCreativeSlot = config.getString("deleteCreativeSlot",
                ToolTips.Visibility.Misc.CATEGORY, ToolTips.Visibility.DEFAULT,
                "When the Delete Creative Slot hint is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.misc.deleteCreativeSlot");
        ToolTips.Visibility.Misc.dyed = config.getString("dyed",
                ToolTips.Visibility.Misc.CATEGORY,
                ToolTips.Visibility.ALWAYS_DISPLAY, "When the Dyed tooltip is displayed",
                options, optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.misc.dyed");
        ToolTips.Visibility.Misc.itemsPerSlot = config.getString("itemsPerSlot",
                ToolTips.Visibility.Misc.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Items Per Slot tooltip is displayed",
                options, optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.misc.itemsPerSlot");
        ToolTips.Visibility.Misc.numberOfSlots = config.getString("numberOfSlots",
                ToolTips.Visibility.Misc.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Number of Slots tooltip is displayed",
                options, optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.misc.numberOfSlots");
        ToolTips.Visibility.Misc.preview = config.getString("preview", ToolTips.Visibility.Misc.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Contents Preview is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.misc.preview");
        ToolTips.Visibility.Misc.showHiddenToolTipsOnSectionDisplay = config.getBoolean(
                "showHiddenToolTipsOnSectionDisplay", ToolTips.Visibility.Misc.CATEGORY, true,
                "Show hidden tooltips when a key is held for a specific section",
                "config.dankVoid.tooltips.visibility.misc.showHiddenToolTipsOnSectionDisplay");

        ToolTips.Visibility.Count.visibility = config.getString("visibility",
                ToolTips.Visibility.Count.CATEGORY,
                ToolTips.Visibility.ALWAYS_DISPLAY,
                "When the Count tooltip is displayed once the threshold is met",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.count.display");
        ToolTips.Visibility.Count.threshold = config.getInt("threshold", ToolTips.Visibility.Count.CATEGORY,
                10000, 0, Integer.MAX_VALUE, "The minimum value for the Count tooltip to display",
                "config.dankVoid.tooltips.visibility.count.threshold");

        ToolTips.Visibility.OreDict.header = config.getString("header", ToolTips.Visibility.OreDict.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Ore Dictionary mode is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.oreDict.header");
        ToolTips.Visibility.OreDict.conversions = config.getString("conversions",
                ToolTips.Visibility.OreDict.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the list of Ore Dictionary conversions is displayed",
                options, optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.oreDict.conversions");
        ToolTips.Visibility.OreDict.keybind = config.getString("keybind", ToolTips.Visibility.OreDict.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Ore Dictionary shortcut is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.oreDict.keybind");

        ToolTips.Visibility.Sort.autoSort = config.getString("autoSort", ToolTips.Visibility.Sort.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Auto Sort tooltip is displayed", options,
                optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.sort.autoSort");
        ToolTips.Visibility.Sort.changeMode = config.getString("changeSortMode",
                ToolTips.Visibility.Sort.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Change Sort Mode tooltip is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.sort.changeMode");
        ToolTips.Visibility.Sort.header = config.getString("header", ToolTips.Visibility.Sort.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Sort Header tooltip is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.sort.header");
        ToolTips.Visibility.Sort.keybind = config.getString("keybind", ToolTips.Visibility.Sort.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Sort keybind tooltip is displayed", options,
                optionTranslationKeys, "config.dankVoid.tooltips.visibility.sort.keybind");
        ToolTips.Visibility.Sort.reorder = config.getString("reorder", ToolTips.Visibility.Sort.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Reorder Slots tooltip is displayed", options,
                optionTranslationKeys, "config.dankVoid.tooltips.visibility.sort.reorder");

        ToolTips.Visibility.Extraction.header = config.getString("header",
                ToolTips.Visibility.Extraction.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Extraction Header tooltip is displayed",
                options, optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.extraction.header");
        ToolTips.Visibility.Extraction.changeMode = config.getString("changeMode",
                ToolTips.Visibility.Extraction.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Change Extraction Mode tooltip is displayed",
                options, optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.extraction.changeMode");

        ToolTips.Visibility.Placement.header = config.getString("header",
                ToolTips.Visibility.Placement.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the Placement Header tooltip is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.placement.header");
        ToolTips.Visibility.Placement.changeMode = config.getString("changePlacementMode",
                ToolTips.Visibility.Placement.CATEGORY, ToolTips.Visibility.DEFAULT,
                "When the Change Placement Mode tooltip is displayed",
                options, optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.placement.changeMode");

        ToolTips.Visibility.Selection.header = config.getString("header",
                ToolTips.Visibility.Selection.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the selection header is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.selection.header");
        ToolTips.Visibility.Selection.keybind = config.getString("keybind",
                ToolTips.Visibility.Selection.CATEGORY,
                ToolTips.Visibility.DEFAULT, "When the selection keybind is displayed",
                options, optionTranslationKeys,
                "config.dankVoid.tooltips.visibility.selection.keybind");

        ToolTips.Visibility.Ghost.delete = config.getString("delete", ToolTips.Visibility.Ghost.CATEGORY,
                ToolTips.Visibility.ALWAYS_DISPLAY, "When the Right Click to Delete hint is displayed",
                options, optionTranslationKeys, "config.dankVoid.tooltips.visibility.ghost.delete");
        // #endregion

        // #endregion

        // #endregion

        if (config.hasChanged()) {
            config.save();
        }
    }
}
