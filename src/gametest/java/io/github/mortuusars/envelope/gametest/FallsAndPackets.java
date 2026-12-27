package io.github.mortuusars.envelope.gametest;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.network.packet.serverbound.ServerboundAddressTagApplyPacket;
import io.github.mortuusars.envelope.network.packet.serverbound.ServerboundMailboxAddressTagApplyPacket;
import io.github.mortuusars.envelope.network.packet.serverbound.ServerboundMailboxPlacePacket;
import io.github.mortuusars.envelope.world.block.mailbox.MailboxBlockEntity;
import io.github.mortuusars.envelope.world.mail.address.type.BlockAddress;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Falling through paper boxes, and packets a normal client never sends: far away mailboxes and slots out of range.
 */
final class FallsAndPackets {
    private static final int DROP = 20;
    private static final float HEALTH = 100;

    private FallsAndPackets() {
    }

    static void run(ClientGameTestContext context, TestSingleplayerContext singleplayer, Path results, List<String> problems) {
        List<String> lines = new ArrayList<>();
        try {
            Cow[] cows = new Cow[2];
            BlockPos[] ground = new BlockPos[1];
            singleplayer.getServer().runOnServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ServerLevel level = player.level();
                ground[0] = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, player.blockPosition().offset(-12, 0, -12));
                level.setBlock(ground[0], Envelope.Blocks.PAPER_BOX.get().defaultBlockState(), 3);
                level.setBlock(ground[0].above(8), Envelope.Blocks.PAPER_BOX.get().defaultBlockState(), 3);
                cows[0] = dropCow(level, ground[0]);
                cows[1] = dropCow(level, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, ground[0].offset(-6, 0, 0)));
            });
            context.waitTicks(100);
            singleplayer.getServer().runOnServer(server -> {
                ServerLevel level = (ServerLevel) cows[0].level();
                float throughBoxes = HEALTH - cows[0].getHealth();
                float onGround = HEALTH - cows[1].getHealth();
                check(lines, problems, "both boxes broken", level.getBlockState(ground[0]).isAir() && level.getBlockState(ground[0].above(8)).isAir());
                check(lines, problems, "cow reached the ground, at " + cows[0].getY() + " of " + ground[0].getY(),
                      cows[0].onGround() && Math.abs(cows[0].getY() - ground[0].getY()) < 0.6);
                check(lines, problems, "boxes soften the fall: damage " + throughBoxes + ", without boxes " + onGround,
                      onGround > 10 && throughBoxes < onGround / 2);
                cows[0].discard();
                cows[1].discard();

                packets(server.getPlayerList().getPlayers().getFirst(), lines, problems);
            });
        } catch (Throwable e) {
            lines.add("FAIL  " + e);
            problems.add("falls and packets: " + e);
        }
        EnvelopeClientGameTest.write(results.resolve("falls_and_packets.txt"), lines);
    }

    private static Cow dropCow(ServerLevel level, BlockPos ground) {
        Cow cow = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(HEALTH);
        cow.setHealth(HEALTH);
        cow.snapTo(ground.getX() + 0.5, ground.getY() + DROP, ground.getZ() + 0.5);
        level.addFreshEntity(cow);
        return cow;
    }

    private static void packets(ServerPlayer player, List<String> lines, List<String> problems) {
        ServerLevel level = player.level();
        player.giveExperienceLevels(30);
        BlockPos near = player.blockPosition().offset(2, 0, 0);
        BlockPos far = player.blockPosition().offset(20, 0, 0);
        for (BlockPos pos : List.of(near, far)) {
            level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(pos, Envelope.Blocks.MAILBOX.get().defaultBlockState(), 3);
            ((MailboxBlockEntity) level.getBlockEntity(pos)).setAddress(new BlockAddress("Packets " + pos.getX()));
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Envelope.Items.ADDRESS_TAG.get()));
        new ServerboundMailboxAddressTagApplyPacket(InteractionHand.MAIN_HAND, "Far renamed", far).handle(PacketFlow.SERVERBOUND, player);
        check(lines, problems, "far mailbox is not renamed", !addressOf(level, far).contains("Far renamed"));
        new ServerboundMailboxAddressTagApplyPacket(InteractionHand.MAIN_HAND, "Near renamed", near).handle(PacketFlow.SERVERBOUND, player);
        check(lines, problems, "near mailbox is renamed", addressOf(level, near).contains("Near renamed"));

        int size = player.getInventory().getNonEquipmentItems().size();
        check(lines, problems, "slot past the inventory is refused",
              !new ServerboundAddressTagApplyPacket(size, Optional.empty()).handle(PacketFlow.SERVERBOUND, player));

        level.setBlock(far, Blocks.AIR.defaultBlockState(), 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Envelope.Items.MAILBOX.get()));
        new ServerboundMailboxPlacePacket(InteractionHand.MAIN_HAND, "Far placed",
              new BlockHitResult(Vec3.atCenterOf(far.below()), Direction.UP, far.below(), false)).handle(PacketFlow.SERVERBOUND, player);
        check(lines, problems, "mailbox is not placed far away", level.getBlockState(far).isAir());

        // The stone's top is taken by the near mailbox: placing fails and must not rename it
        new ServerboundMailboxPlacePacket(InteractionHand.MAIN_HAND, "Occupied",
              new BlockHitResult(Vec3.atCenterOf(near.below()), Direction.UP, near.below(), false)).handle(PacketFlow.SERVERBOUND, player);
        check(lines, problems, "failed placement does not rename the mailbox there", addressOf(level, near).contains("Near renamed"));

        level.setBlock(near, Blocks.AIR.defaultBlockState(), 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static String addressOf(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MailboxBlockEntity mailbox ? String.valueOf(mailbox.getAddress()) : "no mailbox";
    }

    private static void check(List<String> lines, List<String> problems, String name, boolean ok) {
        lines.add((ok ? "OK    " : "FAIL  ") + name);
        if (!ok) {
            problems.add("falls and packets: " + name);
        }
    }
}
