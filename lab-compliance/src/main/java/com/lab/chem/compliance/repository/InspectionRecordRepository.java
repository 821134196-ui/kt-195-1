package com.lab.chem.compliance.repository;

import com.lab.chem.compliance.domain.InspectionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InspectionRecordRepository extends JpaRepository<InspectionRecord, Long> {

    List<InspectionRecord> findByTaskIdOrderByCreatedAtDesc(Long taskId);
}
