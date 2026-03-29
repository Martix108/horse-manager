package Stadnina.util;

import Stadnina.entity.Stable;

import java.io.*;
import java.util.List;

public class SerializationUtil {
    public static void saveStables(List<Stable> stables, String path) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(stables);
        }
    }

    public static List<Stable> loadStables(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (List<Stable>) ois.readObject();
        }
    }
}
