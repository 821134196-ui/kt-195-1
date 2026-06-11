package com.lab.chem.compliance.service.impl;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.InspectionStatus;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.compliance.domain.InspectionRecord;
import com.lab.chem.compliance.domain.InspectionTask;
import com.lab.chem.compliance.repository.InspectionRecordRepository;
import com.lab.chem.compliance.repository.InspectionTaskRepository;
import com.lab.chem.compliance.service.InspectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InspectionServiceImpl implements InspectionService {

    private final InspectionTaskRepository taskRepository;
    private final InspectionRecordRepository recordRepository;

    @Override
    @Transactional
    public InspectionTask createTask(InspectionTask task) {
        task.setStatus(InspectionStatus.PENDING);
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public InspectionTask startTask(Long taskId) {
        InspectionTask task = getTaskOrThrow(taskId);
        if (task.getStatus() != InspectionStatus.PENDING) {
            throw new BusinessException("只有待检查状态的任务才能开始，当前状态: " + task.getStatus());
        }
        task.setStatus(InspectionStatus.IN_PROGRESS);
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public InspectionTask completeTask(Long taskId, String findings, String issues) {
        InspectionTask task = getTaskOrThrow(taskId);
        if (task.getStatus() != InspectionStatus.IN_PROGRESS) {
            throw new BusinessException("只有进行中的任务才能完成，当前状态: " + task.getStatus());
        }
        task.setStatus(InspectionStatus.COMPLETED);
        task.setCompletedDate(LocalDate.now());
        task.setFindings(findings);
        task.setIssues(issues);
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public int markOverdue() {
        return taskRepository.markOverdue(LocalDate.now());
    }

    @Override
    @Transactional
    public InspectionRecord addInspectionRecord(Long taskId, InspectionRecord record) {
        getTaskOrThrow(taskId);
        record.setTaskId(taskId);
        return recordRepository.save(record);
    }

    @Override
    public InspectionTask getTask(Long taskId) {
        return getTaskOrThrow(taskId);
    }

    @Override
    public PageResult<InspectionTask> getTasks(PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<InspectionTask> page = taskRepository.findAll(pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public PageResult<InspectionTask> searchTasks(String keyword, InspectionStatus status,
                                                   String inspectorId, PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<InspectionTask> page = taskRepository.search(keyword, status, inspectorId, pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public List<InspectionRecord> getInspectionRecords(Long taskId) {
        return recordRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
    }

    private InspectionTask getTaskOrThrow(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException("检查任务不存在: " + taskId));
    }

    private PageRequest buildPageRequest(PageQuery pageQuery) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(pageQuery.getSortDir())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(pageQuery.getPageNum() - 1, pageQuery.getPageSize(),
                Sort.by(direction, pageQuery.getSortBy()));
    }
}
