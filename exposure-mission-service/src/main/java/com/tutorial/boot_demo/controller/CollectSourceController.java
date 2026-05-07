package com.tutorial.boot_demo.controller;
import com.tutorial.boot_demo.dao.CollectSourceRepository;
import com.tutorial.boot_demo.model.CollectSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CollectSourceController {

    @Autowired
    private CollectSourceRepository collectSourceRepository;

    @GetMapping("/collect-sources")
    public List<CollectSource> getCollectSources() {
        return collectSourceRepository.findAll();
    }

    @GetMapping("/img-collect-sources")
    public List<CollectSource> getImgCollectSources() {
        return collectSourceRepository.findCollectSourcesByType(3);
    }
    @GetMapping("/special-collect-sources")
    public List<CollectSource> getspecialCollectSources() {
        return collectSourceRepository.findCollectSourcesByType(3);
    }

}
