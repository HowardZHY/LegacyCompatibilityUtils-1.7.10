package space.libs.mixins.management;

import com.google.common.net.InetAddresses;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.management.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.libs.interfaces.IBanEntry;
import space.libs.util.MappedName;
import space.libs.util.PlayerUtils;
import space.libs.util.compatmixinextensions.RemoveAbstract;
import space.libs.util.cursedmixinextensions.annotations.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

@RemoveAbstract
@Mixin(BanEntry.class)
public abstract class MixinBanEntry implements IBanEntry {

    @Shadow
    public static SimpleDateFormat dateFormat;

    @Shadow
    public Date banStartDate;

    @Shadow
    public String bannedBy;

    @Shadow
    public Date banEndDate;

    @Shadow
    public String reason;

    @ShadowConstructor @SuppressWarnings("unused")
    public void BanEntry(Object value, Date start, String by, Date end, String reason) {}

    @Shadow
    public abstract Date getBanEndDate();

    @Shadow
    public abstract String getBanReason();

    @MappedName("username")
    public String field_73697_c;

    @MappedName("logger")
    @Public
    private static @Final Logger field_151362_b = LogManager.getLogger();

    @Inject(method = "<init>(Ljava/lang/Object;Ljava/util/Date;Ljava/lang/String;Ljava/util/Date;Ljava/lang/String;)V", at = @At("RETURN"))
    public void init(Object value, Date start, String by, Date end, String reason, CallbackInfo ci) {
        if (value instanceof GameProfile) {
            this.field_73697_c = ((GameProfile)value).getName();
        } else {
            this.field_73697_c = value == null ? "null" : value.toString();
        }
    }

    @Inject(method = "<init>(Ljava/lang/Object;Lcom/google/gson/JsonObject;)V", at = @At("RETURN"))
    public void init(Object value, JsonObject jsonObject, CallbackInfo ci) {
        if (value instanceof GameProfile) {
            this.field_73697_c = ((GameProfile)value).getName();
        } else {
            this.field_73697_c = value == null ? "null" : value.toString();
        }
    }

    @NewConstructor @SuppressWarnings("UnstableApiUsage")
    public void BanEntry(String name) {
        this.BanEntry(InetAddresses.isInetAddress(name) ? name : PlayerUtils.GetOrCreateGameProfile(name), new Date(), null, null, null);
    }

    @MappedName("setBanStartDate")
    @Override
    public void func_73681_a(Date date) {
        this.banStartDate = date != null ? date : new Date();
    }

    @MappedName("getBannedUsername")
    @Override
    public String func_73684_a() {
        return this.field_73697_c;
    }

    @MappedName("getBanStartDate")
    public Date func_73683_b() {
        return this.banStartDate;
    }

    @MappedName("setBannedBy")
    @Override
    public void func_73687_a(String by) {
        this.bannedBy = by;
    }

    @MappedName("buildBanString") @SuppressWarnings("StringBufferReplaceableByString")
    public String func_73685_g() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.func_73684_a());
        stringBuilder.append("|");
        stringBuilder.append(dateFormat.format(this.func_73683_b()));
        stringBuilder.append("|");
        stringBuilder.append(this.func_73690_c());
        stringBuilder.append("|");
        stringBuilder.append((this.getBanEndDate() == null) ? "Forever" : dateFormat.format(this.getBanEndDate()));
        stringBuilder.append("|");
        stringBuilder.append(this.getBanReason());
        return stringBuilder.toString();
    }

    @MappedName("parse")
    @Public @SuppressWarnings("UnstableApiUsage")
    private static BanEntry func_73688_c(String entry) {
        if (entry.trim().length() < 2) {
            return null;
        }
        String[] strs = entry.trim().split(Pattern.quote("|"), 5);
        String name = strs[0].trim();
        BanEntry banEntry = InetAddresses.isInetAddress(name) ?
            new IPBanEntry(name) : new UserListBansEntry(PlayerUtils.GetOrCreateGameProfile(name));
        IBanEntry accessor = (IBanEntry) banEntry;
        byte b = 0;
        if (strs.length <= ++b) {
            return banEntry;
        }
        try {
            accessor.func_73681_a(dateFormat.parse(strs[b].trim()));
        } catch (ParseException parseException) {
            field_151362_b.warn("Could not read creation date format for ban entry '" + accessor.func_73684_a() + "' (was: '" + strs[b] + "')", parseException);
        }
        if (strs.length <= ++b) {
            return banEntry;
        }
        accessor.func_73687_a(strs[b].trim());
        if (strs.length <= ++b) {
            return banEntry;
        }
        try {
            String date = strs[b].trim();
            if (!date.equalsIgnoreCase("Forever") && date.length() > 0) {
                accessor.func_73691_b(dateFormat.parse(date));
            }
        } catch (ParseException parseException) {
            field_151362_b.warn("Could not read expiry date format for ban entry '" + accessor.func_73684_a() + "' (was: '" + strs[b] + "')", parseException);
        }
        if (strs.length <= ++b) {
            return banEntry;
        }
        accessor.func_73689_b(strs[b].trim());
        return banEntry;
    }

    @MappedName("setBanReason")
    @Override
    public void func_73689_b(String reason) {
        this.reason = reason;
    }

    @MappedName("getBannedBy")
    public String func_73690_c() {
        return this.bannedBy;
    }

    @MappedName("setBanEndDate")
    @Override
    public void func_73691_b(Date date) {
        this.banEndDate = date;
    }
}
