package com.gunadarma.rpl.controller;

import com.gunadarma.rpl.models.ProdukRepository;
import com.gunadarma.rpl.models.ProdukModels;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ProdukController {
    @Autowired
    private ProdukRepository repo;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("listProduk", repo.findAll());
        return "index";
    }

    @GetMapping("/tambah")
    public String formTambah(Model model) {
        model.addAttribute("produk", new ProdukModels());
        return "tambah";
    }

    @PostMapping("/simpan")
    public String simpan(ProdukModels produk) {
        repo.save(produk);
        return "redirect:/";
    }

    @GetMapping("/hapus/{id}")
    public String hapus(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String formEdit(@PathVariable Long id, Model model) {
        ProdukModels produk = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("ID tidak ditemukan"));
        model.addAttribute("produk", produk);
        return "tambah";
    }
}
