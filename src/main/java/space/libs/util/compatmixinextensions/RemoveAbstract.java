package space.libs.util.compatmixinextensions;

import java.lang.annotation.*;

/**
 * Removes the annotated element's abstract at runtime.
 */
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface RemoveAbstract {}
