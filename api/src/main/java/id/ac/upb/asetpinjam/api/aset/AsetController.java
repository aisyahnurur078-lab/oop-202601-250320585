package id.ac.upb.asetpinjam.api.aset;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

/**
 * Minggu 12: endpoint REST untuk aset.
 * Controller tidak berisi logika bisnis — semua delegasi ke AsetService.
 */
@RestController
@RequestMapping("/api/aset")
public class AsetController {

    private final AsetService service;

    public AsetController(AsetService service) {
        this.service = service;
    }

    /** POST /api/aset -> 201 dan isi aset yang baru dibuat. */
    @PostMapping
    public ResponseEntity<AsetResponse> buat(@Valid @RequestBody AsetRequest permintaan) {
        AsetResponse dibuat = service.buat(permintaan);
        return ResponseEntity.status(HttpStatus.CREATED).body(dibuat);
    }

    /** GET /api/aset -> daftar semua aset. */
    @GetMapping
    public List<AsetResponse> semua() {
        return service.semua();
    }

    /** GET /api/aset/{kode} -> 200 atau 404. */
    @GetMapping("/{kode}")
    public AsetResponse cari(@PathVariable String kode) {
        return service.cari(kode);
    }

    /** DELETE /api/aset/{kode} -> 204 atau 404. */
    @DeleteMapping("/{kode}")
    public ResponseEntity<Void> hapus(@PathVariable String kode) {
        service.hapus(kode);
        return ResponseEntity.noContent().build();
    }
}

