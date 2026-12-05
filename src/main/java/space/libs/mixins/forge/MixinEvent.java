package space.libs.mixins.forge;

import cpw.mods.fml.common.eventhandler.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.annotation.Annotation;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(Event.class)
public abstract class MixinEvent {

    public boolean isCancelable;

    public boolean hasResult;

    private static Map<Class<?>, Map<Class<?>, Boolean>> annotationMap = new ConcurrentHashMap<>();

    @SuppressWarnings("all")
    public boolean hasAnnotation(Class<? extends Annotation> annotation) {
        Class<?> me = getClass();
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

    @Shadow
    public abstract boolean isCancelable();

    @Shadow
    public abstract boolean hasResult();

    @Inject(method = "<init>", at = @At("RETURN"))
    public void init(CallbackInfo ci) {
        this.isCancelable = this.isCancelable(); //hasAnnotation(Cancelable.class);
        this.hasResult = this.hasResult(); //hasAnnotation(Event.HasResult.class);
    }
}
