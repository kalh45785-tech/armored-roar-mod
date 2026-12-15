package com.kalh.armoredroar;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ArmoredRoarMod implements ModInitializer {
    public static final String MOD_ID = "armoredroar";
    public static final Identifier ROAR_ID = Identifier.of(MOD_ID, "armored_roar");
    public static final SoundEvent ARMORED_ROAR_EVENT = SoundEvent.of(ROAR_ID);

    public record RoarPayload() implements CustomPayload {
        public static final Id<RoarPayload> ID = new Id<>(Identifier.of(MOD_ID, "trigger_roar"));
        public static final PacketCodec<RegistryByteBuf, RoarPayload> CODEC = PacketCodec.unit(new RoarPayload());
        @Override
        public Id<? extends CustomPayload> getId() { return ID; }
    }

    @Override
    public void onInitialize() {
        Registry.register(Registries.SOUND_EVENT, ROAR_ID, ARMORED_ROAR_EVENT);
        PayloadTypeRegistry.playC2S().register(RoarPayload.ID, RoarPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(RoarPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                String nbt = player.writeNbt(new net.minecraft.nbt.NbtCompound()).toString().toLowerCase();
                if (nbt.contains("armored") || player.getBoundingBox().getLengthY() > 4.0) {
                    player.getWorld().playSound(null, player.getBlockPos(), ARMORED_ROAR_EVENT, SoundCategory.PLAYERS, 4.0F, 1.0F);
                }
            });
        });
    }
}
