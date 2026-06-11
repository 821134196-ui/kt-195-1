package com.lab.chem.waste.service;

import java.util.List;
import java.util.Map;

public interface DisposalCompanyService {

    List<Map<String, Object>> getAvailableCompanies();

    void syncCompanyInfo();
}
