package com.lab.chem.material.controller;

import com.lab.chem.common.domain.R;
import com.lab.chem.material.domain.MsdsDocument;
import com.lab.chem.material.service.MsdsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/msds")
@RequiredArgsConstructor
public class MsdsController {

    private final MsdsService msdsService;

    @PostMapping
    public R<MsdsDocument> upload(@Valid @RequestBody MsdsDocument msdsDocument) {
        return R.ok(msdsService.uploadMsds(msdsDocument));
    }

    @GetMapping("/material/{materialId}")
    public R<List<MsdsDocument>> getByMaterialId(@PathVariable Long materialId) {
        return R.ok(msdsService.getMsdsByMaterialId(materialId));
    }

    @PutMapping("/{id}")
    public R<MsdsDocument> update(@PathVariable Long id, @Valid @RequestBody MsdsDocument msdsDocument) {
        return R.ok(msdsService.updateMsds(id, msdsDocument));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        msdsService.deleteMsds(id);
        return R.ok();
    }
}
