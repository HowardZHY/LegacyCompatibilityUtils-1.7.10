package space.libs.mixins.management;

import com.google.common.net.InetAddresses;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.management.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.libs.CompatLib;
import space.libs.interfaces.IBanEntry;
import space.libs.interfaces.IUserList;
import space.libs.util.MappedName;
import space.libs.util.PlayerUtils;
import space.libs.util.cursedmixinextensions.annotations.Public;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Mixin(BanList.class)
public abstract class MixinBanList extends UserList implements IUserList {

    public MixinBanList(File saveFile) {
        super(saveFile);
    }

    @MappedName("fileName")
    public File field_73713_b;

    @MappedName("listActive")
    public boolean field_73714_c;

    @MappedName("theBanList")
    public LowerStringMap field_73715_a;

    @MappedName("logger")
    @Public
    private static @Final Logger field_151356_a = LogManager.getLogger();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void init(File file, CallbackInfo ci) {
        this.field_73713_b = file;
        this.field_73714_c = this.isLanServer();
        this.field_73715_a = new LowerStringMap();
    }

    @MappedName("saveToFile")
    public void func_73703_b(boolean header) {
        this.func_73705_d();
        try {
            if (this.field_73713_b.getName().endsWith(".json")) {
                this.writeChanges();
                return;
            }
            PrintWriter writer = new PrintWriter(new FileWriter(this.field_73713_b, false));
            if (header) {
                writer.println("# Updated " + (new SimpleDateFormat()).format(new Date()) + " by Minecraft " + "1.7.10");
                writer.println("# victim name | ban date | banned by | banned until | reason");
                writer.println();
            }
            for (Object o : this.field_73715_a.values()) {
                BanEntry banentry = (BanEntry) o;
                writer.println(((IBanEntry) banentry).func_73685_g());
            }
            writer.close();
        } catch (IOException e) {
            field_151356_a.error("Could not save ban list", e);
        }
    }

    @MappedName("isBanned") @SuppressWarnings("ConstantValue")
    public boolean func_73704_a(String name) {
        if (!this.func_73710_b()) {
            return false;
        }
        this.func_73705_d();
        if ((Object) this instanceof UserListBans) {
            return ((UserListBans) (Object) this).isUsernameBanned(name) != null;
        }
        return this.hasEntry(name);
    }

    @MappedName("removeExpiredBans")
    public void func_73705_d() {
        this.removeExpired();
    }

    @MappedName("put") @SuppressWarnings("UnstableApiUsage")
    public void func_73706_a(BanEntry entry) {
        if (entry instanceof UserListBansEntry || entry instanceof IPBanEntry) {
            this.addEntry(entry);
        } else {
            Object value = entry.getValue();
            if (value instanceof GameProfile) {
                this.addEntry(new UserListBansEntry((GameProfile) value, entry.banStartDate, entry.bannedBy, entry.banEndDate, entry.reason));
            } else {
                String s = value.toString();
                if (InetAddresses.isInetAddress(s)) {
                    this.addEntry(new IPBanEntry(s, entry.banStartDate, entry.bannedBy, entry.banEndDate, entry.reason));
                } else {
                    CompatLib.LOGGER.warn("Shouldn't go here - custom BanEntry impl?");
                    this.addEntry(new UserListBansEntry(PlayerUtils.GetOrCreateGameProfile(s), entry.banStartDate, entry.bannedBy, entry.banEndDate, entry.reason));
                }
            }
        }
    }

    @MappedName("loadBanList")
    public void func_73707_e() {
        try {
            BufferedReader bufferedReader;
            if (!this.field_73713_b.isFile()) {
                return;
            }
            if (this.field_73713_b.getName().endsWith(".json")) {
                ((IUserList) this).readSavedFile();
                return;
            }
            try {
                bufferedReader = new BufferedReader(new FileReader(this.field_73713_b));
            } catch (FileNotFoundException notFoundException) {
                field_151356_a.error("Could not find ban list", notFoundException);
                return;
            }
            String entry;
            while ((entry = bufferedReader.readLine()) != null) {
                if (!entry.startsWith("#")) {
                    BanEntry banEntry = IBanEntry.parse(entry);
                    if (banEntry != null) {
                        this.field_73715_a.put(((IBanEntry) banEntry).func_73684_a(), banEntry);
                    }
                }
            }
        } catch (IOException e) {
            field_151356_a.error("Could not load ban list", e);
        }
    }

    @MappedName("setListActive")
    public void func_73708_a(boolean active) {
        this.field_73714_c = active;
        this.setLanServer(active);
    }

    @MappedName("remove") @SuppressWarnings("ConstantValue")
    public void func_73709_b(String name) {
        if ((Object) this instanceof UserListBans) {
            GameProfile profile = ((UserListBans) (Object) this).isUsernameBanned(name);
            if (profile != null) {
                this.removeEntry(profile);
            }
        } else {
            this.removeEntry(name);
        }
    }

    @MappedName("isListActive")
    public boolean func_73710_b() {
        return this.isLanServer();
    }

    @MappedName("saveToFileWithHeader")
    public void func_73711_f() {
        this.func_73703_b(true);
    }

    @MappedName("getBannedList") @SuppressWarnings("unchecked")
    public Map<String, BanEntry> func_73712_c() {
        this.func_73705_d();
        return this.field_73715_a;
    }

}
