package com.lab.chem.compliance.controller;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.common.enums.InspectionStatus;
import com.lab.chem.compliance.domain.InspectionRecord;
import com.lab.chem.compliance.domain.InspectionTask;
import com.lab.chem.compliance.service.InspectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compliance/inspection")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @PostMapping("/tasks")
    public R<InspectionTask> createTask(@RequestBody InspectionTask task) {
        return R.ok(inspectionService.createTask(task));
    }

    @GetMapping("/tasks/{id}")
    public R<InspectionTask> getTask(@PathVariable Long id) {
        return R.ok(inspectionService.getTask(id));
    }

    @GetMapping("/tasks")
    public R<PageResult<InspectionTask>> getTasks(PageQuery pageQuery) {
        return R.ok(inspectionService.getTasks(pageQuery));
    }

    @GetMapping("/tasks/search")
    public R<PageResult<InspectionTask>> searchTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) InspectionStatus status,
            @RequestParam(required = false) String inspectorId,
            PageQuery pageQuery) {
        return R.ok(inspectionService.searchTasks(keyword, status, inspectorId, pageQuery));
    }

    @PutMapping("/tasks/{id}/start")
    public R<InspectionTask> startTask(@PathVariable Long id) {
        return R.ok(inspectionService.startTask(id));
    }

    @PutMapping("/tasks/{id}/complete")
    public R<InspectionTask> completeTask(@PathVariable Long id,
                                           @RequestParam(required = false) String findings,
                                           @RequestParam(required = false) String issues) {
        return R.ok(inspectionService.completeTask(id, findings, issues));
    }

    @PutMapping("/tasks/mark-overdue")
    public R<Integer> markOverdue() {
        return R.ok(inspectionService.markOverdue());
    }

    @PostMapping("/tasks/{taskId}/records")
    public R<InspectionRecord> addInspectionRecord(@PathVariable Long taskId,
                                                    @RequestBody InspectionRecord record) {
        return R.ok(inspectionService.addInspectionRecord(taskId, record));
    }

    @GetMapping("/tasks/{taskId}/records")
    public R<List<InspectionRecord>> getInspectionRecords(@PathVariable Long taskId) {
        return R.ok(inspectionService.getInspectionRecords(taskId));
    }
}
