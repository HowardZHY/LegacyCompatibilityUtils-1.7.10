package space.libs.mixins.management;

import net.minecraft.server.management.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.libs.interfaces.IBanEntry;
import space.libs.interfaces.IUserList;
import space.libs.util.MappedName;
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

    @MappedName("isListActive")
    public boolean func_73710_b() {
        return this.isLanServer();
    }

    @MappedName("setListActive")
    public void func_73708_a(boolean active) {
        this.field_73714_c = active;
        this.setLanServer(active);
    }

    @MappedName("getBannedList") @SuppressWarnings("unchecked")
    public Map<String, BanEntry> func_73712_c() {
        this.func_73705_d();
        return this.field_73715_a;
    }

    @MappedName("isBanned")
    public boolean func_73704_a(String name) {
        if (!this.func_73710_b()) {
            return false;
        }
        this.func_73705_d();
        return this.hasEntry(name);
    }

    @MappedName("put")
    public void func_73706_a(BanEntry entry) {
        this.addEntry(entry);
    }

    @MappedName("remove")
    public void func_73709_b(String name) {
        this.removeEntry(name);
    }

    @MappedName("removeExpiredBans")
    public void func_73705_d() {
        this.removeExpired();
    }

    @MappedName("saveToFileWithHeader")
    public void func_73711_f() {
        this.func_73703_b(true);
    }

    @MappedName("saveToFile")
    public void func_73703_b(boolean header) {
        this.func_73705_d();
        if (this.field_73713_b.getName().endsWith(".json")) {
            this.writeChanges();
            return;
        }
        try {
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
            logger.error("Could not save ban list", e);
        }
    }

    @MappedName("loadBanList")
    public void func_73707_e() {
        try {
            BufferedReader bufferedReader;
            if (!this.field_73713_b.isFile() || this.field_73713_b.getName().endsWith(".json")) {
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
}
