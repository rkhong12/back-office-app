package it.exam.backoffice.notice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.exam.backoffice.notice.entity.NoticeFileEntity;

public interface NoticeFileRepository extends JpaRepository<NoticeFileEntity, Integer> {

}
