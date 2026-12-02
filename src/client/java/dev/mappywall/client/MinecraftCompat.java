package dev.mappywall.client;

import java.util.List;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.util.PlayerInput;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.World;

final class MinecraftCompat {
    private static final String CATEGORY_TRANSLATION_KEY = "key.categories.mappywall.controls";

    private MinecraftCompat() {
    }

    static List<ItemStack> mainStacks(PlayerInventory inventory) {
        return inventory.getMainStacks();
    }

    static int selectedSlot(PlayerInventory inventory) {
        return inventory.getSelectedSlot();
    }

    static void setSelectedSlot(PlayerInventory inventory, int slot) {
        inventory.setSelectedSlot(slot);
    }

    static int topYInclusive(HeightLimitView world) {
        return world.getBottomY() + world.getHeight() - 1;
    }

    static World world(ClientPlayerEntity player) {
        return player.getWorld();
    }

    static KeyBinding createKeyBinding(String translationKey, int keyCode) {
        return new KeyBinding(translationKey, InputUtil.Type.KEYSYM, keyCode, CATEGORY_TRANSLATION_KEY);
    }

    static boolean isGliding(ClientPlayerEntity player) {
        return player.isGliding();
    }

    static void startGliding(ClientPlayerEntity player) {
        player.startGliding();
    }

    static void sendLookAndOnGround(ClientPlayerEntity player, float yaw, float pitch) {
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                yaw,
                pitch,
                player.isOnGround(),
                player.horizontalCollision
        ));
    }

    static void sendPlayerInput(
            ClientPlayerEntity player,
            boolean forward,
            boolean back,
            boolean left,
            boolean right,
            boolean jump,
            boolean sneak,
            boolean sprint
    ) {
        player.networkHandler.sendPacket(new PlayerInputC2SPacket(new PlayerInput(
                forward,
                back,
                left,
                right,
                jump,
                sneak,
                sprint
        )));
    }

    static void sendVehicleMove(ClientPlayerEntity player, Entity vehicle) {
        player.networkHandler.sendPacket(VehicleMoveC2SPacket.fromVehicle(vehicle));
    }

    static void setBoatControls(Entity boat, boolean pressingLeft, boolean pressingRight, boolean pressingForward) {
        if (boat instanceof AbstractBoatEntity abstractBoat) {
            abstractBoat.setInputs(false, false, pressingForward, false);
            abstractBoat.setPaddlesMoving(pressingLeft, pressingRight);
        }
    }
}
