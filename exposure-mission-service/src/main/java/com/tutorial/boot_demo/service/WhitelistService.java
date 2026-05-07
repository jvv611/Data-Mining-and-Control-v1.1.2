package com.tutorial.boot_demo.service;
import com.tutorial.boot_demo.dao.WhitelistRepository;
import com.tutorial.boot_demo.model.Whitelist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WhitelistService {

    @Autowired
    private WhitelistRepository whitelistRepository;

    public Page<Whitelist> getAllWhitelists(Pageable pageable) {
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<Whitelist> whitelists = whitelistRepository.findAllWhitelists(limit, offset);
        long total = whitelistRepository.countAllWhitelists();
        return new PageImpl<>(whitelists, pageable, total);
    }

    // Add a new whitelist entry
    public Whitelist addWhitelist(Whitelist whitelist) {
        return whitelistRepository.save(whitelist);
    }

    // Get all whitelist entries
    public List<Whitelist> getAllWhitelists() {
        return whitelistRepository.findAll();
    }

    // Get a whitelist entry by ID
    public Whitelist getWhitelistById(Integer id) {
        return whitelistRepository.findById(id).orElse(null);
    }

    // Update a whitelist entry
    public Whitelist updateWhitelist(Integer id, Whitelist updatedWhitelist) {
        Whitelist existingWhitelist = whitelistRepository.findById(id).orElse(null);
        if (existingWhitelist != null) {
            existingWhitelist.setContent(updatedWhitelist.getContent());
            return whitelistRepository.save(existingWhitelist);
        }
        return null;
    }


    // Delete a whitelist entry
    public boolean deleteWhitelist(Integer id) {
        if (whitelistRepository.existsById(id)) {
            whitelistRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
