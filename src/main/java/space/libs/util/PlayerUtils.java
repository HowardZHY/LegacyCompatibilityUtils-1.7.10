package space.libs.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import space.libs.core.ICoreUtils;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import static java.util.UUID.nameUUIDFromBytes;

public abstract class PlayerUtils implements ICoreUtils {

    public static Pattern UUID;

    public static GameProfile GetOrCreateGameProfile(String name) {
        if (name == null || name.isEmpty()) {
            try {
                throw new IllegalArgumentException("[CompatLib] Null or empty name while creating GameProfile for legacy ");
            } catch (Throwable t) {
                t.printStackTrace();
            }
            name = "null";
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            GameProfile profile = server.getPlayerProfileCache().getGameProfileForUsername(name);
            if (profile != null) {
                return profile;
            }
        }
        return new GameProfile(nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)), name);
    }
}
