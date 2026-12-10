package com.example.noblockanim;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.util.HashSet;
import java.util.Set;

@Mod(NoBlockAnimMod.MODID)
public class NoBlockAnimMod {
    public static final String MODID = "noblockanim";

    public static final Set<ResourceLocation> DISABLED_BLOCKS = new HashSet<>(Set.of(
            ResourceLocation.fromNamespaceAndPath("create", "cogwheel"),
            ResourceLocation.fromNamespaceAndPath("create", "large_cogwheel"),
            ResourceLocation.fromNamespaceAndPath("create", "shaft"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chest")
    ));

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class ClientEvents {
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
                        if (DISABLED_BLOCKS.contains(id)) {
                            DISABLED_BLOCKS.remove(id);
                            context.getSource().sendSuccess(() -> Component.literal("§aАнимация включена: " + id), false);
                        } else {
                            DISABLED_BLOCKS.add(id);
                            context.getSource().sendSuccess(() -> Component.literal("§cАнимация отключена: " + id), false);
                        }
                        return 1;
                    })
                )
            );
        }
    }
}

