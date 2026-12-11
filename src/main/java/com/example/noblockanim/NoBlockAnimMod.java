package com.example.noblockanim;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mod(value = NoBlockAnimMod.MODID, dist = Dist.CLIENT)
public class NoBlockAnimMod {
    public static final String MODID = "noblockanim";
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("noblockanim.txt");

    public static final Set<ResourceLocation> DISABLED_BLOCKS = new HashSet<>();
    public static boolean IS_RENDERING_FROZEN = false;

    public static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "Остановить анимацию блока",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "No Block Anim"
    );

    public NoBlockAnimMod() {
        loadConfig();
    }

    public static void toggleBlock(ResourceLocation id) {
        Minecraft mc = Minecraft.getInstance();
        if (DISABLED_BLOCKS.contains(id)) {
            DISABLED_BLOCKS.remove(id);
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.literal("§aАнимация включена: " + id), true);
            }
        } else {
            DISABLED_BLOCKS.add(id);
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.literal("§cАнимация остановлена: " + id), true);
            }
        }
        saveConfig();
    }

    private static void loadConfig() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                List<String> lines = Files.readAllLines(CONFIG_PATH);
                for (String line : lines) {
                    ResourceLocation id = ResourceLocation.tryParse(line.trim());
                    if (id != null) DISABLED_BLOCKS.add(id);
                }
            } else {
                DISABLED_BLOCKS.add(ResourceLocation.fromNamespaceAndPath("create", "cogwheel"));
                DISABLED_BLOCKS.add(ResourceLocation.fromNamespaceAndPath("create", "large_cogwheel"));
                DISABLED_BLOCKS.add(ResourceLocation.fromNamespaceAndPath("create", "shaft"));
                saveConfig();
            }
        } catch (Exception ignored) {}
    }

    private static void saveConfig() {
        try {
            List<String> lines = DISABLED_BLOCKS.stream().map(ResourceLocation::toString).collect(Collectors.toList());
            Files.write(CONFIG_PATH, lines);
        } catch (Exception ignored) {}
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(TOGGLE_KEY);
        }
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class GameBusEvents {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            while (TOGGLE_KEY.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) {
                    BlockHitResult hit = (BlockHitResult) mc.hitResult;
                    BlockState state = mc.level.getBlockState(hit.getBlockPos());
                    ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                    if (id != null) {
                        toggleBlock(id);
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
            event.getDispatcher().register(Commands.literal("animtoggle")
                .then(Commands.argument("block_id", StringArgumentType.greedyString())
                    .executes(context -> {
                        String rawId = StringArgumentType.getString(context, "block_id").trim();
                        ResourceLocation id = ResourceLocation.tryParse(rawId);
                        if (id == null) {
                            context.getSource().sendFailure(Component.literal("Неверный ID блока!"));
                            return 0;
                        }
                        toggleBlock(id);
                        return 1;
                    })
                )
            );
        }
    }
}
