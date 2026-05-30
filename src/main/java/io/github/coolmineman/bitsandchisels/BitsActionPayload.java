package io.github.coolmineman.bitsandchisels;

import io.github.coolmineman.bitsandchisels.api.BitUtils;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public record BitsActionPayload(Action action, BlockPos pos, int x1, int y1, int z1, int x2, int y2, int z2, boolean mainHand) implements CustomPayload {
    public static final CustomPayload.Id<BitsActionPayload> ID = new CustomPayload.Id<>(BitsAndChisels.id("action_packet"));
    public static final PacketCodec<RegistryByteBuf, BitsActionPayload> CODEC = PacketCodec.of(BitsActionPayload::write, BitsActionPayload::read);

    public enum Action {
        DIAMOND_CHISEL,
        IRON_CHISEL,
        SMART_CHISEL,
        PLACE_BITS
    }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }

    private static BitsActionPayload read(RegistryByteBuf buf) {
        return new BitsActionPayload(
            buf.readEnumConstant(Action.class),
            buf.readBlockPos(),
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readBoolean()
        );
    }

    private static void write(BitsActionPayload payload, RegistryByteBuf buf) {
        buf.writeEnumConstant(payload.action);
        buf.writeBlockPos(payload.pos);
        buf.writeInt(payload.x1);
        buf.writeInt(payload.y1);
        buf.writeInt(payload.z1);
        buf.writeInt(payload.x2);
        buf.writeInt(payload.y2);
        buf.writeInt(payload.z2);
        buf.writeBoolean(payload.mainHand);
    }

    public static void receive(BitsActionPayload payload, ServerPlayNetworking.Context context) {
        context.server().execute(() -> handle(payload, context.player()));
    }

    private static void handle(BitsActionPayload payload, ServerPlayerEntity player) {
        if (player.getBlockPos().getSquaredDistance(payload.pos) >= 81) return;

        switch (payload.action) {
            case DIAMOND_CHISEL:
                if (player.getMainHandStack().getItem() == BitsAndChisels.DIAMOND_CHISEL) {
                    BitUtils.attemptBreak(player, payload.pos, payload.x1, payload.y1, payload.z1);
                }
                break;
            case IRON_CHISEL:
                if (player.getMainHandStack().getItem() == BitsAndChisels.IRON_CHISEL) {
                    BitUtils.attemptBreakRegion(player, payload.pos, payload.x1, payload.y1, payload.z1, payload.x1 + 3, payload.y1 + 3, payload.z1 + 3);
                }
                break;
            case SMART_CHISEL:
                if (
                    player.getMainHandStack().getItem() == BitsAndChisels.SMART_CHISEL &&
                    payload.x1 <= payload.x2 && payload.y1 <= payload.y2 && payload.z1 <= payload.z2 &&
                    squaredLength(payload.x2 - payload.x1, payload.y2 - payload.y1, payload.z2 - payload.z1) <= 1_000_000
                ) {
                    BitUtils.attemptBreakRegion(player, payload.pos, payload.x1, payload.y1, payload.z1, payload.x2, payload.y2, payload.z2);
                }
                break;
            case PLACE_BITS:
                placeBits(payload, player);
                break;
        }
    }

    private static void placeBits(BitsActionPayload payload, ServerPlayerEntity player) {
        if (
            payload.x1 > payload.x2 || payload.y1 > payload.y2 || payload.z1 > payload.z2 ||
            squaredLength(payload.x2 - payload.x1, payload.y2 - payload.y1, payload.z2 - payload.z1) > 1_000_000
        ) {
            return;
        }

        Hand hand = payload.mainHand ? Hand.MAIN_HAND : Hand.OFF_HAND;
        if (player.getStackInHand(hand).getItem() != BitsAndChisels.BIT_ITEM) return;

        World world = player.getWorld();
        BlockPos.Mutable mut = new BlockPos.Mutable();
        ItemStack stack = player.getStackInHand(hand);
        var state = BitUtils.getBit(stack);
        if (state.isAir()) return;

        placeloop:
        for (int i = payload.x1; i <= payload.x2; i++) {
            for (int j = payload.y1; j <= payload.y2; j++) {
                for (int k = payload.z1; k <= payload.z2; k++) {
                    mut.set(payload.pos.getX() + Math.floorDiv(i, 16), payload.pos.getY() + Math.floorDiv(j, 16), payload.pos.getZ() + Math.floorDiv(k, 16));
                    int x = Math.floorMod(i, 16);
                    int y = Math.floorMod(j, 16);
                    int z = Math.floorMod(k, 16);
                    if (BitUtils.canPlace(player, mut, x, y, z)) {
                        boolean placed = BitUtils.setBit(world, mut, x, y, z, state);
                        if (placed && !player.isCreative()) stack.decrement(1);
                        if (stack.isEmpty()) {
                            for (int a = 0; a < player.getInventory().size(); a++) {
                                ItemStack testStack = player.getInventory().getStack(a);
                                if (!testStack.isEmpty() && testStack.getItem() == BitsAndChisels.BIT_ITEM && BitUtils.getBit(testStack) == state) {
                                    stack = testStack;
                                    break;
                                }
                            }
                            if (stack.isEmpty()) break placeloop;
                        }
                    }
                }
            }
        }

        int blockX1 = payload.pos.getX() + Math.floorDiv(payload.x1, 16);
        int blockY1 = payload.pos.getY() + Math.floorDiv(payload.y1, 16);
        int blockZ1 = payload.pos.getZ() + Math.floorDiv(payload.z1, 16);
        int blockX2 = payload.pos.getX() + Math.floorDiv(payload.x2, 16);
        int blockY2 = payload.pos.getY() + Math.floorDiv(payload.y2, 16);
        int blockZ2 = payload.pos.getZ() + Math.floorDiv(payload.z2, 16);
        for (int i = blockX1; i <= blockX2; i++) {
            for (int j = blockY1; j <= blockY2; j++) {
                for (int k = blockZ1; k <= blockZ2; k++) {
                    mut.set(i, j, k);
                    BitUtils.update(world, mut);
                }
            }
        }
    }

    private static int squaredLength(int x, int y, int z) {
        return x * x + y * y + z * z;
    }
}
