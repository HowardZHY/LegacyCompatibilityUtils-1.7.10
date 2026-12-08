package space.libs.interfaces;

import space.libs.fml.ExistingAliasException;

public interface IFMLControlledNamespacedRegistry {

    default void addPersistentAlias(String fromName, String toName) throws ExistingAliasException {}

}
