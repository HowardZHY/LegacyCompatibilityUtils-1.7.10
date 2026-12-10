package space.libs.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import space.libs.CompatLib;
import space.libs.core.ICoreUtils;
import space.libs.interfaces.IServerConfigurationManager;

import java.util.UUID;
import java.util.regex.Pattern;

public abstract class PlayerUtils implements ICoreUtils {

    public static Pattern UUID;

    public static GameProfile GetOrCreateGameProfile(String name) {
        if (name == null || name.isEmpty()) {
            CompatLib.throwTrace("Null or empty name while creating GameProfile for legacy");
            name = "null";
        }
        GameProfile profile = GetGameProfileServer(name);
        if (profile != null) {
            return profile;
        }
        return new GameProfile(GetOfflineUUID(name), name);
    }

    public static GameProfile GetGameProfileServer(String name) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            EntityPlayerMP player = GetPlayerByUsername(server.getConfigurationManager(), name);
            if (player != null) {
                return player.getGameProfile();
            }
            return server.getPlayerProfileCache().getGameProfileForUsername(name);
        }
        return null;
    }

    public static UUID GetOfflineUUID(String name) {
        return EntityPlayer.getUUID(new GameProfile(null, name));
    }

    public static boolean IsUUID(String name) {
        if (name.length() == 36) {
            try {
                UUID uuid = java.util.UUID.fromString(name);
                return uuid.toString().equalsIgnoreCase(name);
            } catch (IllegalArgumentException ignored) {}
        }
        return false;
    }

    public static EntityPlayerMP GetPlayerByUsername(ServerConfigurationManager manager, String name) {
        for (EntityPlayerMP player : ((IServerConfigurationManager) manager).getEntityPlayerMPList()) {
            if (player.getCommandSenderName().equals(name)) {
                return player;
            }
        }
        return null;
    }
}
