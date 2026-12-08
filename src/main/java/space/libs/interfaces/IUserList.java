package space.libs.interfaces;

import java.io.File;
import java.io.IOException;

public interface IUserList {

    File getSaveFile();

    boolean hasEntries();

    default void readSavedFile() throws IOException {}

}
