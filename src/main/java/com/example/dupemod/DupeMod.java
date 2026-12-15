package com.example.dupemod;

import com.example.dupemod.network.DupePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DupeMod implements ModInitializer {
    public static final String MOD_ID = "dupemod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(DupePayload.TYPE, DupePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(DupePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            DupeLogic.Result result = DupeLogic.tryDupe(player);
            if (result != DupeLogic.Result.OK) {
                player.sendSystemMessage(Component.literal(result.message));
            }
        });
    }
}
