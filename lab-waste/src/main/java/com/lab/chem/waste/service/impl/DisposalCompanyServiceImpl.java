package com.lab.chem.waste.service.impl;

import com.lab.chem.waste.service.DisposalCompanyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DisposalCompanyServiceImpl implements DisposalCompanyService {

    @Override
    public List<Map<String, Object>> getAvailableCompanies() {
        log.info("获取可用处置公司列表 - 占位实现，待对接外部API");
        return new ArrayList<>();
    }

    @Override
    public void syncCompanyInfo() {
        log.info("同步处置公司信息 - 占位实现，待对接外部API");
    }
}
