package net.minecraft.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import space.libs.CompatLib;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static java.util.UUID.nameUUIDFromBytes;

public interface IEntityOwnableName {

    String func_70905_p();

    String func_152113_b();

    default void func_152115_b(String uuid) {}

    static String getOwnerName(IEntityOwnableName entity, World world) {
        String name = entity.func_152113_b();
        try {
            UUID uuid = UUID.fromString(name);
            if (world != null) {
                EntityPlayer player = world.getPlayerEntityByUUID(uuid);
                name = player.getCommandSenderName();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        CompatLib.LOGGER.error("Cannot get tamable entity owner's name. Return owner's UUID instead.");
        return name;
    }

    static void setOwner(IEntityOwnableName entity, World world, String name) {
        if (world != null) {
            EntityPlayer player = world.getPlayerEntityByName(name);
            if (player != null) {
                String uuid = player.getUniqueID().toString();
                entity.func_152115_b(uuid);
                return;
            }
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            GameProfile profile = server.getPlayerProfileCache().getGameProfileForUsername(name);
            if (profile == null) {
                profile = new GameProfile(nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)), name);
            }
            entity.func_152115_b(profile.getId().toString());
        }
        CompatLib.LOGGER.warn("Shouldn't go here if a Legacy Mod tried to set tamable entity owner as someone not online.");
    }
}
