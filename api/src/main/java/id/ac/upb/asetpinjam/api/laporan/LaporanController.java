package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minggu 13: laporan memakai stream. */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;

    public LaporanController(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * GET /api/laporan/aset-per-jenis -> jumlah aset per jenis, mis. {"RUANG":2,"LAPTOP":1}.
     * Jenis yang belum punya aset tidak muncul.
     * Memakai stream dengan Collectors.groupingBy + counting.
     */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        aset -> aset.getJenis().name(),
                        java.util.stream.Collectors.counting()
                ));
    }
}
