package io.github.coolmineman.bitsandchisels.claimsgarbage;

import java.util.ArrayList;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class StupidUtil {
    private StupidUtil() { }

    private static final ArrayList<Stupid> ugg = new ArrayList<>();

    public static boolean canBreak(ServerPlayerEntity player, BlockPos pos) {
        for (Stupid s : ugg) {
            if (!s.canBreak(player, pos)) return false;
        }
        return true;
    }

    public static boolean canPlace(ServerPlayerEntity player, BlockPos pos) {
        for (Stupid s : ugg) {
            if (!s.canPlace(player, pos)) return false;
        }
        return true;
    }
}
