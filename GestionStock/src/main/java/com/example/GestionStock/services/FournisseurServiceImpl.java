package com.example.GestionStock.services;

import com.example.GestionStock.entities.Fournisseur;
import com.example.GestionStock.repositories.FournisseurRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FournisseurServiceImpl implements FournisseurService {

    private final FournisseurRepository fournisseurRepository;

    public FournisseurServiceImpl(FournisseurRepository fournisseurRepository) {
        this.fournisseurRepository = fournisseurRepository;
    }

    @Override
    public List<Fournisseur> findAll() {
        return fournisseurRepository.findAll();
    }

    @Override
    public Optional<Fournisseur> findById(Long id) {
        return fournisseurRepository.findById(id);
    }

    @Override
    public Fournisseur save(Fournisseur fournisseur) {
        return fournisseurRepository.save(fournisseur);
    }

    @Override
    public void deleteById(Long id) {
        fournisseurRepository.deleteById(id);
    }

    @Override
    public long count() {
        return fournisseurRepository.count();
    }
}
