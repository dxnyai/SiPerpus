package siperpus.repository;

import java.util.List;
import java.util.Optional;
import siperpus.exception.DataTidakDitemukanException;

/**
 * Kontrak generik penyimpanan data untuk seluruh entitas SiPerpus.
 *
 * @param <T>  tipe entitas
 * @param <ID> tipe kunci identitas
 */
public interface Repository<T, ID> {
    void simpan(T entitas);
    Optional<T> cari(ID id);
    T ambil(ID id) throws DataTidakDitemukanException;
    List<T> semua();
}
