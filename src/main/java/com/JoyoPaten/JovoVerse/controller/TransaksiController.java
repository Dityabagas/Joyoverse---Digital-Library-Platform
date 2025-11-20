package com.JoyoPaten.JovoVerse.controller;

import com.JoyoPaten.JovoVerse.model.Transaksi;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.JoyoPaten.JovoVerse.model.admin;
import com.JoyoPaten.JovoVerse.model.peminjam;
import com.JoyoPaten.JovoVerse.model.user;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/transaksi")
public class TransaksiController {

    private final admin adminService;
    private final peminjam peminjamService;

    @Autowired
    public TransaksiController(admin adminService, peminjam peminjamService) {
        this.adminService = adminService;
        this.peminjamService = peminjamService;
    }

    // ... (Metode lain seperti getAllTransaksi, saveTransaksi, dll tetap sama)
    @GetMapping("/all")
    public ResponseEntity<?> getAllTransaksi(HttpSession session) {
        if (!(session.getAttribute("user") instanceof admin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Akses ditolak");
        }
        return ResponseEntity.ok(adminService.findAll1());
    }

    @GetMapping
    public List<Transaksi> getByUsername(@RequestParam String username) {
        return peminjamService.findByUsername1(username);
    }

    @PostMapping("/save")
    public boolean saveTransaksi(@RequestParam String username, @RequestParam String idItem, HttpSession session) {
        if (!(session.getAttribute("user") instanceof peminjam)) {
            return false;
        }
        peminjam user = (peminjam) session.getAttribute("user");
        Date defaultDate = Date.valueOf("1970-01-01");
        Transaksi trx = new Transaksi(username, idItem, defaultDate, defaultDate, defaultDate, 0, 0);
        return user.save(trx);
    }

    @PostMapping("/acc")
    public boolean pinjam(@RequestParam String username, @RequestParam String idItem, HttpSession session) {
        if (!(session.getAttribute("user") instanceof admin)) {
            return false;
        }
        admin user = (admin) session.getAttribute("user");
        return user.updateStatus(username, idItem);
    }

    @PostMapping("/perpanjang")
    public ResponseEntity<String> perpanjangDeadline(
            @RequestParam String username,
            @RequestParam String idItem,
            HttpSession session) {

        if (!(session.getAttribute("user") instanceof peminjam)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Akses ditolak.");
        }
        peminjam user = (peminjam) session.getAttribute("user");

        List<Transaksi> userTransactions = peminjamService.findByUsername1(username);
        Optional<Transaksi> trxToExtendOpt = userTransactions.stream()
                .filter(t -> t.getIdItem().equals(idItem) && t.getStatus() == 1)
                .findFirst();

        if (trxToExtendOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Transaksi tidak ditemukan atau sudah dikembalikan.");
        }

        boolean success = user.Perpanjang(username, idItem, trxToExtendOpt.get().getDeadline());

        if (success) {
            return ResponseEntity.ok("Deadline berhasil diperpanjang 7 hari.");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Gagal memperpanjang deadline. Perpanjangan hanya bisa H-1 deadline.");
        }
    }

    @PostMapping("/kembali")
    public ResponseEntity<Boolean> kembali(
            @RequestParam String username, 
            @RequestParam String idItem, 
            @RequestParam Date deadline, 
            HttpSession session) {
        
        if (!(session.getAttribute("user") instanceof admin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(false);
        }
        
        admin user = (admin) session.getAttribute("user");
        boolean success = user.updateKembali(username, idItem, deadline);
        
        if (success) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    /**
     * [BARU] Endpoint untuk menandai denda sudah dibayar.
     */
    @PostMapping("/bayar-denda")
    public ResponseEntity<String> bayarDenda(
        @RequestParam String username, 
        @RequestParam String idItem, 
        HttpSession session) {
        
        if (!(session.getAttribute("user") instanceof admin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Akses ditolak.");
        }

        boolean success = adminService.bayarDenda(username, idItem);
        if (success) {
            return ResponseEntity.ok("Pembayaran denda berhasil dikonfirmasi.");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Gagal memperbarui data denda.");
        }
    }
}