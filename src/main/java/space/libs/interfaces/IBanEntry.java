package space.libs.interfaces;

import space.libs.util.MappedName;

import java.util.Date;

public interface IBanEntry {
    @MappedName("getBannedUsername")
    String func_73684_a();

    @MappedName("setBanStartDate")
    void func_73681_a(Date date);

    @MappedName("setBannedBy")
    void func_73687_a(String by);

    @MappedName("setBanReason")
    void func_73689_b(String reason);

    @MappedName("setBanEndDate")
    void func_73691_b(Date date);
}
