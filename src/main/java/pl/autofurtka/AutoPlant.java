package pl.autofurtka;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.Blocks;

/**
 * Client-side planting helper. Trigger: right-click with a hoe while targeting farmland.
 * Sends a look packet toward the target, performs the interaction, then restores local view.
 */
public final class AutoPlant {
    public static boolean enabled = false;
    public static boolean silentRotations = true;
    public static boolean autoSelect = true;
    public static boolean antiBreak = true;
    public static int selectedSeed = 0;
    public static int delayTicks = 2;
    private static int cooldown = 0;
    private static boolean wasUseDown = false;

    private AutoPlant() {}

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;
        if (cooldown > 0) cooldown--;
        boolean useDown = client.options.useKey.isPressed();
        if (!enabled || !useDown || wasUseDown || cooldown > 0) { wasUseDown = useDown; return; }
        wasUseDown = useDown;

        ClientPlayerEntity player = client.player;
        if (!(player.getMainHandStack().getItem() instanceof HoeItem)) return;
        if (!(client.crosshairTarget instanceof BlockHitResult hit)) return;
        BlockPos pos = hit.getBlockPos();
        if (!client.world.getBlockState(pos).isOf(Blocks.FARMLAND)) return;

        int seedSlot = findSeedSlot(player);
        if (seedSlot < 0) return;
        int oldSlot = player.getInventory().getSelectedSlot();
        float oldYaw = player.getYaw(), oldPitch = player.getPitch();
        Vec3d eye = player.getEyePos();
        Vec3d target = Vec3d.ofCenter(pos).add(0, 0.5, 0);
        double dx = target.x - eye.x, dy = target.y - eye.y, dz = target.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(MathHelper.atan2(dy, horizontal) * 180.0 / Math.PI));

        if (autoSelect) player.getInventory().setSelectedSlot(seedSlot);
        if (silentRotations) {
            player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, player.isOnGround(), player.horizontalCollision));
        } else {
            player.setYaw(yaw); player.setPitch(pitch);
        }

        BlockHitResult seedHit = new BlockHitResult(Vec3d.ofCenter(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        client.interactionManager.interactBlock(player, Hand.MAIN_HAND, seedHit);
        player.swingHand(Hand.MAIN_HAND);

        if (autoSelect) player.getInventory().setSelectedSlot(oldSlot);
        if (silentRotations) {
            player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround(oldYaw, oldPitch, player.isOnGround(), player.horizontalCollision));
        } else {
            player.setYaw(oldYaw); player.setPitch(oldPitch);
        }
        cooldown = Math.max(1, delayTicks);
    }

    private static int findSeedSlot(ClientPlayerEntity player) {
        Item wanted = switch (selectedSeed) {
            case 1 -> Items.PUMPKIN_SEEDS;
            case 2 -> Items.WHEAT_SEEDS;
            case 3 -> Items.BEETROOT_SEEDS;
            case 4 -> Items.CARROT;
            case 5 -> Items.POTATO;
            default -> Items.MELON_SEEDS;
        };
        for (int i = 0; i < 9; i++) if (player.getInventory().getStack(i).isOf(wanted)) return i;
        return -1;
    }
}
