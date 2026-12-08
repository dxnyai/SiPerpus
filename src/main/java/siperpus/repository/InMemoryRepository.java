package siperpus.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import siperpus.exception.DataTidakDitemukanException;

/**
 * Implementasi repositori berbasis memori menggunakan LinkedHashMap agar urutan data terjaga.
 *
 * @param <T>  tipe entitas
 * @param <ID> tipe kunci identitas
 */
public class InMemoryRepository<T, ID> implements Repository<T, ID> {
    private final String namaEntitas;
    private final Function<T, ID> pengambilId;
    private final Map<ID, T> data = new LinkedHashMap<>();

    public InMemoryRepository(String namaEntitas, Function<T, ID> pengambilId) {
        this.namaEntitas = Objects.requireNonNull(namaEntitas, "Nama entitas wajib diisi.");
        this.pengambilId = Objects.requireNonNull(pengambilId, "Fungsi pengambil ID wajib diisi.");
    }

    @Override
    public void simpan(T entitas) {
        if (entitas == null) {
            throw new IllegalArgumentException(namaEntitas + " tidak boleh null.");
        }
        ID id = pengambilId.apply(entitas);
        if (id == null) {
            throw new IllegalArgumentException("ID " + namaEntitas + " tidak boleh null.");
        }
        data.put(id, entitas);
    }

    @Override
    public Optional<T> cari(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public T ambil(ID id) throws DataTidakDitemukanException {
        return cari(id).orElseThrow(() -> new DataTidakDitemukanException(namaEntitas, String.valueOf(id)));
    }

    @Override
    public List<T> semua() {
        return List.copyOf(data.values());
    }
}
