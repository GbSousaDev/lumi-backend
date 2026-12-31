package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findAllByOrderByReminderTimeAsc();

    List<Reminder> findByCompletedFalseAndReminderTimeLessThanEqual(LocalDateTime now);

}
