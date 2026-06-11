package com.lab.chem.compliance.service;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.compliance.domain.InspectionRecord;
import com.lab.chem.compliance.domain.InspectionTask;

public interface InspectionService {

    InspectionTask createTask(InspectionTask task);

    InspectionTask startTask(Long taskId);

    InspectionTask completeTask(Long taskId, String findings, String issues);

    int markOverdue();

    InspectionRecord addInspectionRecord(Long taskId, InspectionRecord record);

    InspectionTask getTask(Long taskId);

    PageResult<InspectionTask> getTasks(PageQuery pageQuery);

    PageResult<InspectionTask> searchTasks(String keyword, com.lab.chem.common.enums.InspectionStatus status,
                                           String inspectorId, PageQuery pageQuery);

    java.util.List<InspectionRecord> getInspectionRecords(Long taskId);
}
