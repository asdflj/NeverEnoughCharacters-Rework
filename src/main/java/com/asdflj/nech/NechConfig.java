package com.asdflj.nech;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

import com.asdflj.nech.proxy.ClientProxy;
import com.asdflj.nech.utils.Match;

import me.towdium.pinin.Keyboard;

public class NechConfig {

    public static boolean enableVerbose = false;
    public static boolean EnableFZh2Z = true;
    public static boolean EnableFSh2S = true;
    public static boolean EnableFCh2C = true;
    public static boolean EnableFAng2An = true;
    public static boolean EnableFIng2In = true;
    public static boolean EnableFEng2En = true;
    public static boolean EnableFU2V = true;
    public static Spell KeyboardType;
    public static String[] transformerRegExpAdditionalList;
    public static String[] transformerStringAdditionalList;
    public static String[] transformerLateContainsAdditionalList;
    public static String[] transformerMethodBlackList;
    public static String[] defaultTransformerRegExp;
    public static String[] defaultTransformerStringList;
    public static String[] defaultTransformerLateContainsList;

    public NechConfig() {}

    public static void loadConfig(File configFile) {
        Configuration config = new Configuration(configFile);
        config.load();
        config.get(
            "transformers",
            "DefaultTransformerRegExp",
            defaultTransformerRegExp,
            "Default list of methods to transform, of which uses regular expression to match.\nThis list is maintained by the mod and will have no effect if you change it.");
        config.get(
            "transformers",
            "DefaultTransformerString",
            defaultTransformerStringList,
            "Default list of methods to transform, of which uses \"String.contains\" to match.\nThis list is maintained by the mod and will have no effect if you change it.");
        config.get(
            "transformers",
            "DefaultTransformerLateContains",
            defaultTransformerLateContainsList,
            """
                Default list of methods transformed by LateClassTransformer, which is registered after Mixin and therefore sees mixin-injected methods.
                Unlike the lists above, method names here support wildcard '*': "name*" for prefix, "*name" for suffix and "*name*" for contains, because mixin-renamed methods have a random prefix.
                This list is maintained by the mod and will have no effect if you change it.""");
        config.getCategory("transformers")
            .get("DefaultTransformerRegExp")
            .set(defaultTransformerRegExp);
        config.getCategory("transformers")
            .get("DefaultTransformerString")
            .set(defaultTransformerStringList);
        config.getCategory("transformers")
            .get("DefaultTransformerLateContains")
            .set(defaultTransformerLateContainsList);
        transformerRegExpAdditionalList = config.get(
            "transformers",
            "AdditionalTransformerRegExpList",
            new String[0],
            "Additional list of methods to transform, of which uses regular expression to match.\nThe format is \"full.class.path$InnerClass:methodName\"")
            .getStringList();
        transformerStringAdditionalList = config.get(
            "transformers",
            "AdditionalTransformerStringList",
            new String[0],
            "Additional list of methods to transform, of which uses \"String.contains\" to match.\nThe format is \"full.class.path$InnerClass:methodName\"")
            .getStringList();
        transformerLateContainsAdditionalList = config.get(
            "transformers",
            "AdditionalTransformerLateContainsList",
            new String[0],
            "Additional list of methods for LateClassTransformer (registered after Mixin), of which uses \"String.contains\" to match.\nThe format is \"full.class.path$InnerClass:methodName\"; method name supports wildcard '*': \"name*\" for prefix, \"*name\" for suffix and \"*name*\" for contains.")
            .getStringList();
        transformerMethodBlackList = config
            .get(
                "transformers",
                "transformerMethodBlackList",
                new String[0],
                "Blacklist of methods to transform\nThe format is \"full.class.path$InnerClass:methodName\"")
            .getStringList();
        EnableFU2V = config.get("fuzzy", "EnableFU2V", true, "Set to true to enable fuzzy U <=> V")
            .getBoolean();
        EnableFZh2Z = config.get("fuzzy", "EnableFZh2Z", true, "Set to true to enable fuzzy Zh <=> Z")
            .getBoolean();
        EnableFSh2S = config.get("fuzzy", "EnableFSh2S", true, "Set to true to enable fuzzy Sh <=> S")
            .getBoolean();
        EnableFCh2C = config.get("fuzzy", "EnableFCh2C", true, "Set to true to enable fuzzy Ch <=> C")
            .getBoolean();
        EnableFAng2An = config.get("fuzzy", "EnableFAng2An", true, "Set to true to enable fuzzy Ang <=> An")
            .getBoolean();
        EnableFIng2In = config.get("fuzzy", "EnableFIng2In", true, "Set to true to enable fuzzy Ing <=> In")
            .getBoolean();
        EnableFEng2En = config.get("fuzzy", "EnableFEng2En", true, "Set to true to enable fuzzy Eng <=> En")
            .getBoolean();
        String keyboardTypeString = config
            .get(
                "general",
                "KeyboardType",
                "quanpin",
                "Set the type of the keyboard, acceptable options are: quanpin, daqian, xiaohe and ziranma.")
            .getString();

        try {
            KeyboardType = NechConfig.Spell.valueOf(keyboardTypeString.toUpperCase());
        } catch (IllegalArgumentException var4) {
            ClientProxy.LOGGER.error("Invalid keyboard type: " + keyboardTypeString);
            KeyboardType = NechConfig.Spell.QUANPIN;
        }

        if (config.hasChanged()) {
            config.save();
        }

    }

    public static void setKeyboard(Spell keyboard) {
        KeyboardType = keyboard;
        Match.onConfigChange();
    }

    static {
        KeyboardType = NechConfig.Spell.QUANPIN;
        transformerRegExpAdditionalList = new String[0];
        transformerStringAdditionalList = new String[0];
        transformerLateContainsAdditionalList = new String[0];
        transformerMethodBlackList = new String[0];
        defaultTransformerRegExp = new String[] { "appeng.client.me.ItemRepo:updateView",
            "net.p455w0rd.wirelesscraftingterminal.client.me.ItemRepo:updateView",
            "com.glodblock.github.client.me.FluidRepo:updateView",
            "com.glodblock.github.client.me.EssentiaRepo:updateView",
            "com.glodblock.github.client.me.FluidRepo:addEntriesToView",
            "com.sinthoras.visualprospecting.integration.model.layers.UndergroundFluidLayerManager:computeSearch",
            "com.sinthoras.visualprospecting.database.veintypes.VeinTypeCaching:lambda$recalculateSearch$0",
            "com.sinthoras.visualprospecting.database.veintypes.VeinType:matchesPattern",
            "stevesaddons.interfaces.GuiLabeler:getSearchedStrings",
            "stevesaddons.asm.StevesHooks:containerAdvancedSearch",
            "appeng.integration.modules.NEIHelpers.NEICellSearchFilter$Filter:matches",
            "com.glodblock.github.nei.NEISearchFilter$Filter:matches",
            "mcp.mobius.waila.handlers.nei.ModNameFilter$Filter:matches",
            "mcp.mobius.waila.handlers.nei.OreDictFilter$Filter:matches",
            "net.noiraude.gtnhcredits.repository.CreditsController:getRegexFilteredNames",
            "stevesaddons.threading.SearchItems$SearchEntry:search" };
        defaultTransformerStringList = new String[] { "extracells.gui.GuiFluidTerminal:updateFluids",
            "extracells.gui.GuiFluidStorage:updateFluids",
            "witchinggadgets.client.ThaumonomiconIndexSearcher:buildEntryList",
            "net.glease.tc4tweak.modules.researchBrowser.ThaumonomiconIndexSearcher:buildEntryList",
            "appeng.client.gui.implementations.GuiInterfaceTerminal:refreshList",
            "appeng.client.gui.implementations.GuiInterfaceTerminal:itemStackMatchesSearchTerm",
            "appeng.client.gui.implementations.GuiInterfaceTerminal:interfaceSectionMatchesSearchTerm",
            "appeng.client.gui.implementations.GuiInterfaceTerminal$InterfaceTerminalList:update",
            "appeng.client.gui.implementations.GuiCraftConfirm:updateSearchGoToList",
            "appeng.client.gui.implementations.GuiCraftingCPU:updateSearchGoToList",
            "com.glodblock.github.client.gui.GuiInterfaceTerminalWireless:refreshList",
            "com.glodblock.github.client.gui.GuiInterfaceTerminalWireless:itemStackMatchesSearchTerm",
            "com.glodblock.github.client.gui.GuiInterfaceWireless$InterfaceWirelessList:updateList",
            "com.glodblock.github.client.gui.GuiInterfaceWireless:itemStackMatchesSearchTerm",
            "com.glodblock.github.client.gui.GuiLevelTerminal$LevelTerminalList:update",
            "com.glodblock.github.client.gui.GuiLevelTerminal:itemStackMatchesSearchTerm",
            "com.glodblock.github.client.gui.GuiInterfaceWireless$InterfaceWirelessList:update",
            "appeng.client.gui.widgets.GuiCraftingTree:updateSearchGoToList",
            "vswe.stevesfactory.components.ComponentMenuLiquid:updateSearch",
            "vswe.stevesfactory.components.ComponentMenuItem:updateSearch",
            "betterquesting.api2.client.gui.panels.lists.CanvasQuestSearch:queryMatches",
            "me.towdium.jecalculation.utils.Utilities$I18n:contains",
            "logisticspipes.gui.orderer.GuiOrderer:isSearched", "logisticspipes.gui.orderer.GuiRequestTable:isSearched",
            "mrtjp.projectred.transportation.GuiRequester$$anonfun$stringMatch$1$1:apply",
            "gregtech.crossmod.navigator.PowerfailLayerManager:onSearch",
            "binnie.core.machines.storage.WindowCompartment$9:updateSearch",
            "net.minecraft.client.gui.inventory.GuiContainerCreative:updateFilteredItems", "bfl:updateFilteredItems",
            "appeng.client.gui.implementations.GuiCraftConfirm:updateFilteredList",
            "appeng.container.implementations.CraftingCpuEntry:matchesSearch",
            "com.glodblock.github.client.gui.GuiLevelTerminal:stackMatchesSearchTerm",
            "vswe.stevesfactory.components.ComponentMenuContainer$2:updateSearch",
            "betterquesting.api2.client.gui.panels.lists.CanvasQuestDatabase:queryMatches",
            "betterquesting.api2.client.gui.panels.lists.CanvasItemDatabase:queryMatches",
            "betterquesting.api2.client.gui.panels.lists.CanvasFluidDatabase:queryMatches",
            "betterquesting.api2.client.gui.panels.lists.CanvasEntityDatabase:queryMatches",
            "betterquesting.api2.client.gui.panels.lists.CanvasFileDirectory:queryMatches",
            "betterquesting.client.gui2.editors.GuiTaskEditor$1:queryMatches",
            "betterquesting.client.gui2.editors.GuiRewardEditor$1:queryMatches",
            "logisticspipes.gui.popup.GuiAddMacro:isSearched", "logisticspipes.gui.popup.GuiAddTracking:isSearched",
            "crazypants.enderio.machine.invpanel.client.ItemFilter$ModFilter:matches",
            "crazypants.enderio.machine.invpanel.client.ItemFilter$NameFilter:matches",
            "journeymap.client.ui.waypoint.WaypointManager:updateItems",
            "dev.rndmorris.salisarcana.lib.ResearchHelper:matchesTerm",
            "net.noiraude.gtnhcredits.repository.CreditsController:getRegexFilteredNames",
            "mrtjp.projectred.transportation.GuiRequester$$anonfun$fallbackStringMatch$1$1:apply",
            "mrtjp.core.gui.NodeItemList$$anonfun$stringMatch$1$1:apply",
            "gregtech.crossmod.navigator.PowerfailLayerManager:matchesSearch",
            "gregtech.common.gui.modularui.multiblock.MTEVoidMinerBaseGui:matchesSearch",
            "gregtech.common.gui.modularui.multiblock.dronecentre.DroneCentreGuiUtil:matchesSearchFilter",
            "gregtech.common.gui.modularui.multiblock.dronecentre.panel.ProductionPanel:clientMatchesSearchFilter",
            "gregtech.common.gui.modularui.multiblock.dronecentre.widget.CameraViewportWidget:matchesAndMore",
            "gregtech.common.gui.modularui.item.RedstoneSnifferGui:processAdvancedFrequencies",
            "gregtech.common.gui.modularui.multiblock.TileEntityModuleMinerGui:asteroidContainsOre",
            "detrav.gui.OresList:setFilter", "binnie.core.craftgui.database.WindowAbstractDatabase$2$1:isValid",
            "binnie.extratrees.craftgui.ControlTileSelect:refresh",
            "binnie.genetics.craftgui.ControlGeneScroll:refresh",
            "binnie.genetics.gui.AnalystPageDatabase$1:onTextEdit",
            "vazkii.botania.client.gui.lexicon.GuiLexiconIndex:matchesSearch",
            "vazkii.botania.client.gui.lexicon.GuiLexiconHistory:buildEntries",
            "tuhljin.automagy.gui.GUIScribe:updateStacksDisplay",
            "tuhljin.automagy.gui.GUIScribe:updateRequestedStacksDisplay",
            "blockrenderer6343.integration.nei.GuiMultiblockHandler:matchesSearch",
            "com.creativemd.creativecore.common.gui.controls.GuiItemStackSelector:shouldShowItem",
            "com.creativemd.littletiles.common.gui.BlockDisplayWidget$DropDownWrapper:updateFilter",
            "com.chaosthedude.naturescompass.gui.GuiNaturesCompass:findMatchedBiomes",
            "com.brandon3055.draconicevolution.client.gui.componentguis.GUIManual:isValidPage",
            "serverutils.lib.gui.misc.GuiSelectItemStack$ItemStackButton:shouldAdd",
            "serverutils.lib.gui.misc.GuiButtonListBase$2:add", "serverutils.lib.gui.CheckBoxList:getActiveEntries",
            "me.eigenraven.personalspace.gui.WBlockDropdown:updateFilteredEntries",
            "com.github.lunatrius.ingameinfo.client.gui.GuiTagList:filter",
            "com.eldrinn.tasknh.gui.widget.TaskListWidget:matchesQuery",
            "com.gtnewhorizons.angelica.client.gui.FontConfigScreen:filterFonts",
            "com.gtnewhorizons.angelica.client.gui.DynamicLightsEntityFilter:containsAllTerms",
            "net.coderbot.iris.shaderpack.option.menu.ShaderSearchEngine:computeMatchTier",
            "me.flashyreese.mods.reeses_sodium_options.util.StringUtils:fuzzySearch",
            "com.leobeliik.extremesoundmuffler.gui.MainScreen:updateText",
            "com.gitlab.cdagaming.craftpresence.utils.gui.impl.DynamicSelectorGui:getFilteredList",
            "com.gitlab.cdagaming.unilib.utils.gui.impl.SelectorGui:getFilteredList",
            "com.hfstudio.guidenh.bridge.preview.FluidPreviewService:search",
            "com.hfstudio.guidenh.guide.internal.editor.reference.GuideEditorReferenceCatalog:search",
            "com.hfstudio.guidenh.guide.mediawiki.MediaWikiSpecialSearchSupport:filterFlatEntries",
            "com.hfstudio.guidenh.guide.mediawiki.MediaWikiSpecialSearchSupport:filterGroupedEntries",
            "com.hfstudio.guidenh.guide.mediawiki.MediaWikiSpecialPageResolver:matchesSourceTranslationQuery",
            "com.hfstudio.guidenh.guide.mediawiki.MediaWikiSpecialPageResolver:matchesPageTranslationSelector",
            "com.hfstudio.guidenh.guide.internal.syntax.values.NameSnapshot:match",
            "com.hfstudio.guidenh.integration.betterquesting.BetterQuestingBindingProvider:search",
            "com.hfstudio.guidenh.integration.thaumcraft.ThaumcraftBindingProvider:search",
            "com.hfstudio.guidenh.client.capture.ui.CaptureBatchPanel:filtered",
            "com.hfstudio.guidenh.client.capture.ui.CaptureSettingsPanel:filter" };
        defaultTransformerLateContainsList = new String[] {
            "net.minecraft.client.gui.inventory.GuiContainerCreative:*$archaicfix$lambda*",
            "com.blamejared.controlling.client.gui.SearchType:lambda$getPredicate$*" };
    }

    public static enum Spell {

        QUANPIN(Keyboard.QUANPIN),
        DAQIAN(Keyboard.DAQIAN),
        XIAOHE(Keyboard.XIAOHE),
        ZIRANMA(Keyboard.ZIRANMA),
        SOUGOU(Keyboard.SOUGOU),
        GUOBIAO(Keyboard.GUOBIAO),
        MICROSOFT(Keyboard.MICROSOFT),
        PINYINPP(Keyboard.PINYINPP),
        ZIGUANG(Keyboard.ZIGUANG);

        public final Keyboard keyboard;

        private Spell(Keyboard keyboard) {
            this.keyboard = keyboard;
        }

        public Keyboard get() {
            return this.keyboard;
        }
    }
}
