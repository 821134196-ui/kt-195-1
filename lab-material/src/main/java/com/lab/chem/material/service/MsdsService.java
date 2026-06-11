package com.lab.chem.material.service;

import com.lab.chem.material.domain.MsdsDocument;

import java.util.List;

public interface MsdsService {

    MsdsDocument uploadMsds(MsdsDocument msdsDocument);

    List<MsdsDocument> getMsdsByMaterialId(Long materialId);

    MsdsDocument updateMsds(Long id, MsdsDocument msdsDocument);

    void deleteMsds(Long id);
}
