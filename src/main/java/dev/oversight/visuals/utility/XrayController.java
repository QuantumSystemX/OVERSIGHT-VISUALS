package dev.oversight.visuals.utility;

import dev.oversight.visuals.OversightVisualsClient;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

public final class XrayController {
    private static final Set<String> BLOCKS = new LinkedHashSet<>();
    private static boolean loaded;
    private static final Set<String> DEFAULTS = Set.of(
            "minecraft:coal_ore", "minecraft:deepslate_coal_ore",
            "minecraft:iron_ore", "minecraft:deepslate_iron_ore",
            "minecraft:copper_ore", "minecraft:deepslate_copper_ore",
            "minecraft:gold_ore", "minecraft:deepslate_gold_ore",
            "minecraft:redstone_ore", "minecraft:deepslate_redstone_ore",
            "minecraft:lapis_ore", "minecraft:deepslate_lapis_ore",
            "minecraft:diamond_ore", "minecraft:deepslate_diamond_ore",
            "minecraft:emerald_ore", "minecraft:deepslate_emerald_ore",
            "minecraft:nether_quartz_ore", "minecraft:nether_gold_ore",
            "minecraft:ancient_debris"
    );
    private static final Path FILE = net.fabricmc.loader.api.FabricLoader.getInstance()
            .getConfigDir().resolve("oversight_xray.txt");

    private XrayController() { }

    public static void load() {
        if (loaded) return;
        loaded = true;
        if (Files.exists(FILE)) {
            try {
                for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                    String id = line.trim();
                    if (!id.isEmpty() && valid(id)) BLOCKS.add(id);
                }
            } catch (IOException ignored) { }
        }
        else BLOCKS.addAll(DEFAULTS);
        save();
    }

    public static Set<String> blocks() {
        load();
        return Set.copyOf(BLOCKS);
    }

    public static boolean add(String id) {
        load();
        String normalized = id == null ? "" : id.trim().toLowerCase(java.util.Locale.ROOT);
        if (!valid(normalized) || !BLOCKS.add(normalized)) return false;
        save();
        return true;
    }

    public static void remove(String id) {
        load();
        if (BLOCKS.remove(id)) save();
    }

    private static boolean valid(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key != null && BuiltInRegistries.BLOCK.containsKey(key);
    }

    public static boolean enabled() {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get("xray")
                .map(module -> module.isEnabled()).orElse(false);
    }

    public static boolean shouldHide(BlockState state) {
        if (!enabled() || state.isAir()) return false;
        load();
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        return !BLOCKS.contains(id);
    }

    public static void refresh() {
        var client = net.minecraft.client.Minecraft.getInstance();
        if (client.levelRenderer != null) client.levelRenderer.allChanged();
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, BLOCKS.stream().sorted().toList(), StandardCharsets.UTF_8);
        } catch (IOException ignored) { }
    }
}
