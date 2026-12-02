// Copyright © 2026 Tadeusz Stagraczyński (Szybka) — projekt serwera Bomisu.pl.
// Wszelkie prawa zastrzeżone. Kod do wglądu; kopiowanie, modyfikowanie i dalsze udostępnianie:
// wyłącznie na zasadach opisanych w LICENSE.md.

package pl.bomisu.wings.client;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public final class WingsForBomisuClient implements ClientModInitializer {
    private static final String WINGS_NAMESPACE = "bomisu_wings";
    private static final String WINGS_PREFIX = WINGS_NAMESPACE + ":";
    public static final ResourceLocation CLIENT_MOD_CHANNEL =
        ResourceLocation.fromNamespaceAndPath(WINGS_NAMESPACE, "client_mod");
    private static final ResourceLocation INDEPENDENT_WINGS_CHANNEL =
        ResourceLocation.fromNamespaceAndPath(WINGS_NAMESPACE, "client_mod_v2");

    @Override
    public void onInitializeClient() {
        registerChannel(CLIENT_MOD_CHANNEL);
        registerChannel(INDEPENDENT_WINGS_CHANNEL);
    }

    private static void registerChannel(ResourceLocation channel) {
        var type = new CustomPacketPayload.Type<ClientModPayload>(channel);
        var payload = new ClientModPayload(type);
        StreamCodec<RegistryFriendlyByteBuf, ClientModPayload> codec = StreamCodec.unit(payload);
        PayloadTypeRegistry.playC2S().register(type, codec);
        PayloadTypeRegistry.playS2C().register(type, codec);
        ClientPlayNetworking.registerGlobalReceiver(type, (ignored, context) -> {});
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (ClientPlayNetworking.canSend(type)) {
                ClientPlayNetworking.send(payload);
            }
        });
    }

    // © Tadeusz Stagraczyński (Szybka) · Bomisu.pl — wszelkie prawa zastrzeżone; zob. LICENSE.md.
    public static boolean shouldHideEntity(Entity entity) {
        if (!(entity instanceof Display.ItemDisplay itemDisplay)) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.options.getCameraType().isFirstPerson()) {
            return false;
        }
        ItemStack stack = itemDisplay.getItemStack();
        // Iterate getComponents() instead of calling ItemStack.get(...) directly:
        // in 1.21.5+ get() moved to DataComponentGetter with a new Intermediary ID.
        for (TypedDataComponent<?> component : stack.getComponents()) {
            if (component.type() == DataComponents.ITEM_MODEL) {
                Object value = component.value();
                return value != null && value.toString().startsWith(WINGS_PREFIX)
                    && (itemDisplay.getVehicle() == minecraft.player
                        || isOwnedDisplay(itemDisplay, minecraft.player.getUUID()));
            }
        }
        return false;
    }

    private static boolean isOwnedDisplay(Display.ItemDisplay display, UUID owner) {
        String identity = WINGS_PREFIX + owner + ":";
        UUID id = display.getUUID();
        return id.equals(UUID.nameUUIDFromBytes((identity + "left").getBytes(StandardCharsets.UTF_8)))
            || id.equals(UUID.nameUUIDFromBytes((identity + "right").getBytes(StandardCharsets.UTF_8)));
    }

    private record ClientModPayload(Type<ClientModPayload> type) implements CustomPacketPayload {}
}
