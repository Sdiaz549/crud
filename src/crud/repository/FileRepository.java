package crud.repository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileRepository<T extends Serializable> implements CrudRepository<T> {

    private final String filePath;

    public FileRepository(String filePath) {
        this.filePath = filePath;
    }

    @SuppressWarnings("unchecked")
    private List<T> leerArchivo() {
        File f = new File(filePath);
        if (!f.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<T>) ois.readObject();
        } catch (Exception e) {
            // Si hay error al leer (archivo corrupto), devolvemos lista vacía.
            return new ArrayList<>();
        }
    }

    private void escribirArchivo(List<T> lista) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(lista);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void guardar(T entidad) {
        List<T> lista = leerArchivo();
        lista.add(entidad);
        escribirArchivo(lista);
    }

    @Override
    public T buscar(int id) {
        return leerArchivo().stream().filter(entidad -> {
            try {
                return (int) entidad.getClass().getMethod("getId").invoke(entidad) == id;
            } catch (Exception e) {
                return false;
            }
        }).findFirst().orElse(null);
    }

    @Override
    public List<T> listar() {
        return leerArchivo();
    }

    @Override
    public boolean actualizar(T entidad) {
        List<T> lista = leerArchivo();

        try {
            int idEntidad = (int) entidad.getClass().getMethod("getId").invoke(entidad);

            for (int i = 0; i < lista.size(); i++) {
                int idActual = (int) lista.get(i).getClass().getMethod("getId").invoke(lista.get(i));
                if (idActual == idEntidad) {
                    lista.set(i, entidad);
                    escribirArchivo(lista);
                    return true;
                }
            }
        } catch (Exception ignored) {}

        return false;
    }

    @Override
    public boolean eliminar(int id) {
        List<T> lista = leerArchivo();

        boolean eliminado = lista.removeIf(entidad -> {
            try {
                return (int) entidad.getClass().getMethod("getId").invoke(entidad) == id;
            } catch (Exception e) {
                return false;
            }
        });

        if (eliminado) escribirArchivo(lista);
        return eliminado;
    }
}
