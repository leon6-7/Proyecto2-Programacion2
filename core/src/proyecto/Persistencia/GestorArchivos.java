package proyecto.Persistencia;

import java.io.*;
import java.nio.file.*;

import proyecto.excepciones.ArchivoCorruptoException;

public class GestorArchivos {
    public synchronized void guardar(File f, Serializable dato) throws ArchivoCorruptoException {
        File tmp = null;
        try {
            Files.createDirectories(f.toPath().toAbsolutePath().getParent());
            tmp = File.createTempFile("dato", ".tmp", f.getAbsoluteFile().getParentFile());
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(tmp))) {
                out.writeObject(dato);
            }
            Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ArchivoCorruptoException("No se pudo guardar: " + f.getName());
        } finally {
            if (tmp != null)
                tmp.delete();
        }
    }

    public synchronized <T> T leer(File f, Class<T> tipo) throws ArchivoCorruptoException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return tipo.cast(in.readObject());
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new ArchivoCorruptoException("Archivo faltante o corrupto: " + f.getName());
        }
    }

    public void borrarRecursivo(File f) throws ArchivoCorruptoException {
        if (!f.exists()){
            return;
        }

        if (f.isDirectory() && !Files.isSymbolicLink(f.toPath())) {
            File[] hijos = f.listFiles();
            if (hijos == null)
                throw new ArchivoCorruptoException("No se pudo leer carpeta");
            for (File hijo : hijos)
                borrarRecursivo(hijo);
        }
        if (!f.delete())
            throw new ArchivoCorruptoException("No se pudo borrar: " + f.getName());
    }
}
