package net.minecraft.entity;

import com.mojang.authlib.GameProfile;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.IFMLSidedHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.common.UsernameCache;
import space.libs.CompatLib;
import space.libs.interfaces.IEntity;
import space.libs.util.PlayerUtils;

import java.util.UUID;

public interface IEntityOwnableName {

    String func_70905_p();

    String func_152113_b();

    default void func_152115_b(String uuid) {}

    static String getOwnerName(IEntityOwnableName entity, World world) {
        String uuidName = entity.func_152113_b();
        if (uuidName == null || uuidName.isEmpty()) {
            return "";
        }
        try {
            UUID uuid = UUID.fromString(uuidName);
            if (world != null) {
                EntityPlayer player = world.getPlayerEntityByUUID(uuid);
                if (player != null) {
                    return player.getCommandSenderName();
                }
            }
            MinecraftServer server = MinecraftServer.getServer();
            if (server != null) {
                GameProfile profile = server.getPlayerProfileCache().func_152652_a(uuid);
                if (profile != null && profile.getName() != null) {
                    return profile.getName();
                }
            }
            String cache = UsernameCache.getLastKnownUsername(uuid);
            if (cache != null) {
                return cache;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        CompatLib.LOGGER.error("Cannot get tamable entity owner's name. Return owner's UUID instead.");
        return uuidName;
    }

    static void setOwner(IEntityOwnableName entity, World world, String name) {
        if (name == null || name.isEmpty()) {
            entity.func_152115_b("");
            return;
        } else if (PlayerUtils.IsUUID(name)) {
            entity.func_152115_b(name);
            return;
        }
        if (world != null) {
            EntityPlayer player = world.getPlayerEntityByName(name);
            if (player != null) {
                String uuid = player.getUniqueID().toString();
                entity.func_152115_b(uuid);
                return;
            }
        }
        GameProfile profile = PlayerUtils.GetOrCreateGameProfile(name);
        entity.func_152115_b(profile.getId().toString());
    }

    static World getWorld(IEntityOwnableName entity) {
        if (entity instanceof IEntity) {
            return ((IEntity) entity).compatlib$getWorld();
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            return server.getEntityWorld();
        }
        IFMLSidedHandler handler = FMLCommonHandler.instance().getSidedDelegate();
        if (handler instanceof FMLClientHandler) {
            World world = ((FMLClientHandler) handler).getWorldClient();
            if (world != null) {
                return world;
            }
        }
        CompatLib.throwTrace("Shouldn't be here");
        return null;
    }
}
