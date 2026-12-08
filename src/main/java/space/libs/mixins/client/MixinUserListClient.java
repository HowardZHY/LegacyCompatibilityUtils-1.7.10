package space.libs.mixins.client;

import com.google.common.base.Charsets;
import com.google.common.io.Files;
import com.google.gson.Gson;
import net.minecraft.server.management.UserList;
import net.minecraft.server.management.UserListEntry;
import org.apache.commons.io.IOUtils;
import org.spongepowered.asm.mixin.*;
import space.libs.interfaces.IUserList;

import java.io.*;
import java.lang.reflect.ParameterizedType;
import java.util.Collection;
import java.util.Map;

@Mixin(UserList.class)
public abstract class MixinUserListClient implements IUserList {

    @Shadow
    protected @Final Gson gson;

    @Shadow
    private @Final File saveFile;

    @Shadow
    private @Final Map<String, UserListEntry> values;

    @Shadow
    private static @Final ParameterizedType saveFileFormat;

    @Shadow
    public abstract String getObjectKey(Object obj);

    @Override
    public File getSaveFile() {
        return this.saveFile;
    }

    @Override
    public boolean hasEntries() {
        return this.values.size() < 1;
    }

    @Override @SuppressWarnings("UnstableApiUsage")
    public void readSavedFile() throws IOException {
        Collection<UserListEntry> collection;
        BufferedReader bufferedreader = null;
        try {
            bufferedreader = Files.newReader(this.saveFile, Charsets.UTF_8);
            collection = this.gson.fromJson(bufferedreader, saveFileFormat);
        } finally {
            IOUtils.closeQuietly(bufferedreader);
        }
        if (collection != null) {
            this.values.clear();
            for (UserListEntry userlistentry : collection) {
                if (userlistentry.getValue() != null) {
                    this.values.put(this.getObjectKey(userlistentry.getValue()), userlistentry);
                }
            }
        }
    }
}
