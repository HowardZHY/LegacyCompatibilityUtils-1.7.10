package space.libs.interfaces;

import com.google.common.net.InetAddresses;
import net.minecraft.server.management.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import space.libs.util.MappedName;
import space.libs.util.PlayerUtils;

import java.text.ParseException;
import java.util.Date;
import java.util.regex.Pattern;

public interface IBanEntry {

    Logger LOGGER = LogManager.getLogger();

    @MappedName("setBanStartDate")
    void func_73681_a(Date date);

    @MappedName("getBannedUsername")
    String func_73684_a();

    @MappedName("buildBanString")
    String func_73685_g();

    @MappedName("setBannedBy")
    void func_73687_a(String by);

    @MappedName("setBanReason")
    void func_73689_b(String reason);

    @MappedName("setBanEndDate")
    void func_73691_b(Date date);

    @SuppressWarnings("UnstableApiUsage")
    static BanEntry parse(String entry) {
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
            accessor.func_73681_a(BanEntry.dateFormat.parse(strs[b].trim()));
        } catch (ParseException parseException) {
            LOGGER.warn("Could not read creation date format for ban entry '" + accessor.func_73684_a() + "' (was: '" + strs[b] + "')", parseException);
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
                accessor.func_73691_b(BanEntry.dateFormat.parse(date));
            }
        } catch (ParseException parseException) {
            LOGGER.warn("Could not read expiry date format for ban entry '" + accessor.func_73684_a() + "' (was: '" + strs[b] + "')", parseException);
        }
        if (strs.length <= ++b) {
            return banEntry;
        }
        accessor.func_73689_b(strs[b].trim());
        return banEntry;
    }
}
