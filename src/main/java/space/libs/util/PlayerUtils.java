package space.libs.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import space.libs.CompatLib;
import space.libs.core.ICoreUtils;
import space.libs.interfaces.IServerConfigurationManager;

import java.nio.charset.StandardCharsets;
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

    @SuppressWarnings("unused")
    public static UUID GamProfileUUID(String id, String name) {
        if (id != null && !id.isEmpty()) {
            String s = id.trim();
            try {
                if (s.length() == 32) {
                    s = s.substring(0, 8) + "-" + s.substring(8, 12) + "-" + s.substring(12, 16) + "-" + s.substring(16, 20) + "-" + s.substring(20);
                }
                if (s.length() == 36) {
                    return java.util.UUID.fromString(s);
                }
            } catch (IllegalArgumentException ignored) {}
        }
        return java.util.UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
    }
}
