package com.JoyoPaten.JovoVerse.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import com.JoyoPaten.JovoVerse.model.itemLibrary;
import com.JoyoPaten.JovoVerse.model.user;
import com.JoyoPaten.JovoVerse.model.TransaksiDetail;
import com.JoyoPaten.JovoVerse.model.admin;
import com.JoyoPaten.JovoVerse.model.Buku;
import com.JoyoPaten.JovoVerse.model.Jurnal;
import com.JoyoPaten.JovoVerse.model.Transaksi;
import com.JoyoPaten.JovoVerse.model.peminjam;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class MenuController {
    @Autowired
    private user user;
    
    @Autowired
    private admin admin;

    // ... (Metode lain seperti rakBukuPage, daftarBukuPage, dll tetap sama)
    @GetMapping("/rak-buku")
    public String rakBukuPage(HttpSession session, Model model) {
        user userInSession = (user) session.getAttribute("user");
        if (userInSession == null) {
            return "redirect:/login";
        }

        peminjam peminjamService = new peminjam(userInSession.getUsername(), userInSession.getPassword());
        List<Transaksi> semuaTransaksi = peminjamService.findByUsername1(userInSession.getUsername());

        List<TransaksiDetail> sedangDipinjam = semuaTransaksi.stream()
            .filter(t -> t.getStatus() == 0 || t.getStatus() == 1)
            .map(t -> new TransaksiDetail(t, this.user.findById(t.getIdItem())))
            .collect(Collectors.toList());

        List<TransaksiDetail> riwayatPeminjaman = semuaTransaksi.stream()
            .filter(t -> t.getStatus() == 2 || t.getStatus() == 3)
            .map(t -> new TransaksiDetail(t, this.user.findById(t.getIdItem())))
            .collect(Collectors.toList());

        model.addAttribute("sedangDipinjam", sedangDipinjam);
        model.addAttribute("riwayatPeminjaman", riwayatPeminjaman);
        model.addAttribute("page", "rak-buku");
        return "rak-buku";
    }

    @GetMapping("/daftar-buku")
    public String daftarBukuPage(Model model) {
        List<itemLibrary> itemList = user.findAll();
        model.addAttribute("itemList", itemList);
        model.addAttribute("page", "daftar-buku");
        return "daftar-buku";
    }

    @PostMapping("/search-item")
    public String searchItem(@RequestParam("keyword") String keyword, Model model) {
        itemLibrary result = user.findByTitle(keyword);
        List<itemLibrary> itemList = new ArrayList<>();
        if (result != null) {
            itemList.add(result);
        }
        model.addAttribute("itemList", itemList);
        model.addAttribute("page", "daftar-buku");
        return "daftar-buku";
    }

    @GetMapping("/tambah-buku")
    public String showTambahBukuForm(HttpSession session, Model model) {
        user user = (user) session.getAttribute("user");
        if (user == null || user.getRole() != 1) {
            return "redirect:/login";
        }
        model.addAttribute("page", "tambah-item");
        return "tambah-buku";
    }

    @GetMapping("/tambah-jurnal")
    public String showTambahJurnalForm(HttpSession session, Model model) {
        user user = (user) session.getAttribute("user");
        if (user == null || user.getRole() != 1) {
            return "redirect:/login";
        }
        model.addAttribute("page", "tambah-item");
        return "tambah-jurnal";
    }

    @GetMapping("/edit-item")
    public String showEditItemPage(HttpSession session, Model model) {
        user userInSession = (user) session.getAttribute("user");
        if (userInSession == null || userInSession.getRole() != 1) {
            return "redirect:/login";
        }
        List<itemLibrary> itemList = user.findAll();
        model.addAttribute("itemList", itemList);
        model.addAttribute("page", "edit-item");
        return "edit-item";
    }

    @GetMapping("/edit-buku/{id}")
    public String showEditBukuForm(@PathVariable("id") String id, HttpSession session, Model model) {
        user userInSession = (user) session.getAttribute("user");
        if (userInSession == null || userInSession.getRole() != 1) {
            return "redirect:/login";
        }

        itemLibrary item = user.findById(id);
        if (item instanceof Buku) {
            model.addAttribute("buku", item);
            model.addAttribute("page", "edit-item");
            return "edit-buku";
        }
        return "redirect:/edit-item?error=notfound";
    }

    @GetMapping("/edit-jurnal/{id}")
    public String showEditJurnalForm(@PathVariable("id") String id, HttpSession session, Model model) {
        user userInSession = (user) session.getAttribute("user");
        if (userInSession == null || userInSession.getRole() != 1) {
            return "redirect:/login";
        }

        itemLibrary item = user.findById(id);
        if (item instanceof Jurnal) {
            model.addAttribute("jurnal", item);
            model.addAttribute("page", "edit-item");
            return "edit-jurnal";
        }
        return "redirect:/edit-item?error=notfound";
    }

   @GetMapping("/acc-peminjaman")
    public String showAccPeminjaman(HttpSession session, Model model) {
        user userInSession = (user) session.getAttribute("user");

        if (userInSession == null || userInSession.getRole() != 1) {
            return "redirect:/login";
        }

        admin.setUsername(userInSession.getUsername());
        admin.setPassword(userInSession.getPassword());

        List<TransaksiDetail> pendingList = admin.findPendingTransaksiDetails();

        model.addAttribute("pendingList", pendingList);
        model.addAttribute("page", "acc-peminjaman");

        return "acc-peminjaman";
    }

    @GetMapping("/manajemen-pengembalian")
    public String showManajemenPengembalian(HttpSession session, Model model) {
        user userInSession = (user) session.getAttribute("user");
        if (userInSession == null || userInSession.getRole() != 1) {
            return "redirect:/login";
        }

        List<TransaksiDetail> activeList = admin.findActiveTransaksiDetails();

        model.addAttribute("activeList", activeList);
        model.addAttribute("page", "manajemen-pengembalian");
        return "manajemen-pengembalian";
    }

    /**
     * [BARU] Menampilkan halaman manajemen denda.
     */
    @GetMapping("/manajemen-denda")
    public String showManajemenDenda(HttpSession session, Model model) {
        user userInSession = (user) session.getAttribute("user");
        if (userInSession == null || userInSession.getRole() != 1) {
            return "redirect:/login"; // Hanya untuk admin
        }

        List<TransaksiDetail> dendaList = admin.findDendaTransaksiDetails();
        model.addAttribute("dendaList", dendaList);
        model.addAttribute("page", "manajemen-denda");
        return "manajemen-denda"; // File HTML baru
    }
     
    @GetMapping("/home")
    public String homePage(HttpSession session, Model model) {
        user userInSession = (user) session.getAttribute("user");
        if (userInSession == null) {
            return "redirect:/login";
        }

        peminjam peminjamService = new peminjam(userInSession.getUsername(), userInSession.getPassword());
        List<Transaksi> daftarTransaksi = peminjamService.findByUsername1(userInSession.getUsername());

        long totalPinjam = daftarTransaksi.size();
        long sedangPinjam = daftarTransaksi.stream().filter(t -> t.getStatus() == 1).count();
        long terlambat = daftarTransaksi.stream().filter(t -> t.getStatus() == 1 && t.getDeadline() != null && t.getDeadline().toLocalDate().isBefore(LocalDate.now())).count();

        List<TransaksiDetail> riwayatTransaksi = new ArrayList<>();
        for (Transaksi tx : daftarTransaksi) {
            itemLibrary item = this.user.findById(tx.getIdItem());
            if (item != null) {
                riwayatTransaksi.add(new TransaksiDetail(tx, item));
            }
        }
        
        Collections.reverse(riwayatTransaksi);

        model.addAttribute("totalPinjam", totalPinjam);
        model.addAttribute("sedangPinjam", sedangPinjam);
        model.addAttribute("terlambat", terlambat);
        model.addAttribute("riwayatTransaksi", riwayatTransaksi);
        
        model.addAttribute("page", "home");
        return "home";
    }
}