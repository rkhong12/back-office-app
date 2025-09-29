package it.exam.backoffice.notice.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.exam.backoffice.notice.entity.NoticeEntity;

public interface NoticeRepository extends JpaRepository<NoticeEntity, Integer>, JpaSpecificationExecutor<NoticeEntity> {
     
  // 파일 리스트 fetch join 포함 목록 조회
  @EntityGraph(attributePaths = {"fileList"})
  Page<NoticeEntity> findAll(Pageable pageable);

  @Query(value="""
      select n from NoticeEntity n left join fetch n.fileList
      where n.noticeId = :noticeId
      """)
  Optional<NoticeEntity> getNotice(@Param("noticeId") int noticeId);
}
