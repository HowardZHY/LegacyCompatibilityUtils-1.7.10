package space.libs.util.forge;

import cpw.mods.fml.common.ModMetadata;
import cpw.mods.fml.common.eventhandler.Event;

import java.lang.annotation.Annotation;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class ForgeUtils {

    public static ModMetadata createModData(String modID, String name, String version, String author) {
        ModMetadata data = new ModMetadata();
        data.modId = modID;
        data.name = name;
        data.version = version;
        data.authorList.add(author);
        return data;
    }

    @SuppressWarnings("all")
    public static boolean hasAnnotation(Event instance, Class<? extends Annotation> annotation, Map<Class<?>, Map<Class<?>, Boolean>> annotationMap) {
        Class<?> me = instance.getClass();
        Map<Class<?>, Boolean> list = annotationMap.get(me);
        if (list == null) {
            list = new ConcurrentHashMap<>();
            annotationMap.put(me, list);
        }
        Boolean cached = list.get(annotation);
        if (cached != null)
            return cached;
        Class<?> cls = me;
        while (cls != Event.class) {
            if (cls.isAnnotationPresent(annotation)) {
                list.put(annotation, Boolean.TRUE);
                return true;
            }
            cls = cls.getSuperclass();
        }
        list.put(annotation, Boolean.FALSE);
        return false;
    }

    public static String getCallerClass(int index) {
        StackTraceElement[] stack = new Throwable().getStackTrace();
        return stack[index].getClassName();
    }
}
