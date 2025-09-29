package it.exam.backoffice.notice.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import it.exam.backoffice.notice.dto.NoticeDTO;
import it.exam.backoffice.notice.dto.NoticeFileDTO;
import it.exam.backoffice.notice.entity.NoticeEntity;
import it.exam.backoffice.notice.entity.NoticeFileEntity;
import it.exam.backoffice.notice.repository.NoticeRepository;
import it.exam.backoffice.notice.repository.NoticeFileRepository;
import it.exam.backoffice.common.utils.FileUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NoticeService {

  private final NoticeRepository noticeRepository;
  private final NoticeFileRepository noticeFileRepository;
  private final FileUtils fileUtils;

  @Value("${server.file.upload.path}")
  String filePath;

  @Transactional(readOnly = true)
  public Map<String, Object> getNoticeList(Pageable pageable) throws Exception {
    Map<String, Object> resultMap = new HashMap<>();

    Page<NoticeEntity> noticeList = noticeRepository.findAll(pageable);

    List<NoticeDTO.Response> list = noticeList.getContent().stream()
        .map(NoticeDTO.Response::of).toList();

    resultMap.put("total", noticeList.getTotalElements());
    resultMap.put("page", noticeList.getNumber());
    resultMap.put("content", list);

    return resultMap;
  }
  
  @Transactional(readOnly = true)
  public NoticeDTO.Detail getNotice(int noticeId) throws Exception {
    NoticeEntity entity = noticeRepository.getNotice(noticeId)
        .orElseThrow(() -> new RuntimeException("찾는 게시글이 없음"));
    return NoticeDTO.Detail.of(entity);
  }

  @Transactional
  public Map<String, Object> writeNotice(NoticeDTO.Request request) throws Exception {
    Map<String, Object> resultMap = new HashMap<>();

    NoticeEntity entity = new NoticeEntity();
    entity.setTitle(request.getTitle());
    entity.setContents(request.getContents());
    entity.setWriter(request.getWriter());
    entity = noticeRepository.save(entity);

    if (request.getFiles() != null && !request.getFiles().isEmpty()) {
        for (MultipartFile file : request.getFiles()) {
            if (!file.isEmpty()) {
                Map<String, Object> fileMap = fileUtils.uploadFiles(file, filePath);
                if (fileMap != null) {
                    NoticeFileEntity fileEntity = new NoticeFileEntity();
                    fileEntity.setFileName(fileMap.get("fileName").toString());
                    fileEntity.setStoredName(fileMap.get("storedFileName").toString());
                    fileEntity.setFilePath(fileMap.get("filePath").toString());
                    fileEntity.setFileSize(file.getSize());

                    // 연관관계 설정
                    fileEntity.setNotice(entity);

                    // 3. 파일 저장
                    noticeFileRepository.save(fileEntity);
                } else {
                    throw new RuntimeException("파일 업로드 오류");
                }
            }
        }
    }

    noticeRepository.save(entity);

    resultMap.put("resultCode", 200);
    resultMap.put("resultMsg", "OK");

    return resultMap;
  }


  @Transactional
  public Map<String, Object> updateNotice(NoticeDTO.Request request) throws Exception {
    Map<String, Object> resultMap = new HashMap<>();

    NoticeEntity entity = noticeRepository.getNotice(request.getNoticeId())
        .orElseThrow(() -> new RuntimeException("찾는 게시글이 없음"));

    NoticeDTO.Detail detail = NoticeDTO.Detail.of(entity);
    boolean fileChanged = false;

    if (request.getFiles() != null && !request.getFiles().isEmpty()) {
        // 기존 파일 삭제
        if (detail.getFileList() != null && !detail.getFileList().isEmpty()) {
            for (NoticeFileDTO file : detail.getFileList()) {
                String oldFilePath = filePath + file.getStoredName();
                fileUtils.deleteFile(oldFilePath);
            }
            entity.getFileList().clear();
        }

        // 새 파일 추가
        for (MultipartFile file : request.getFiles()) {
          if (!file.isEmpty()) {
            Map<String, Object> fileMap = fileUtils.uploadFiles(file, filePath);
            if (fileMap != null) {
              NoticeFileEntity fileEntity = new NoticeFileEntity();
              fileEntity.setFileName(fileMap.get("fileName").toString());
              fileEntity.setStoredName(fileMap.get("storedFileName").toString());
              fileEntity.setFilePath(fileMap.get("filePath").toString());
              fileEntity.setFileSize(file.getSize());

              // 양방향 매핑 설정
              entity.addFiles(fileEntity);

              // cascade가 안 먹을 경우 대비 → 직접 저장
              noticeFileRepository.save(fileEntity);
            } else {
              throw new RuntimeException("파일 업로드 오류");
            }
          }
        }
        fileChanged = true;
    }

    entity.setTitle(request.getTitle());
    entity.setContents(request.getContents());
    if (fileChanged) {
        entity.setUpdateDate(java.time.LocalDateTime.now());
    }
    noticeRepository.save(entity);

    resultMap.put("resultCode", 200);
    resultMap.put("resultMsg", "OK");

    return resultMap;
  }


  @Transactional
  public Map<String, Object> deleteNotice(int noticeId) throws Exception {
    Map<String, Object> resultMap = new HashMap<>();

    NoticeEntity entity = noticeRepository.getNotice(noticeId)
        .orElseThrow(() -> new RuntimeException("찾는 게시글이 없음"));

    NoticeDTO.Detail detail = NoticeDTO.Detail.of(entity);

    noticeRepository.delete(entity);

    if (detail.getFileList() != null && !detail.getFileList().isEmpty()) {
      for (NoticeFileDTO file : detail.getFileList()) {
        String oldFilePath = filePath + file.getStoredName();
        fileUtils.deleteFile(oldFilePath);
      }
    }

    resultMap.put("resultCode", 200);
    resultMap.put("resultMsg", "OK");

    return resultMap;
  }
  
  @Transactional
  public Map<String, Object> deleteFile(int fileId) throws Exception {
    Map<String, Object> resultMap = new HashMap<>();
    NoticeFileEntity fileEntity = noticeFileRepository.findById(fileId)
        .orElseThrow(() -> new RuntimeException(("파일없음")));

    String oldFilePath = fileEntity.getFilePath() + fileEntity.getStoredName();
    fileUtils.deleteFile(oldFilePath);

    noticeFileRepository.delete(fileEntity);

    resultMap.put("resultCode", 200);
    resultMap.put("resultMsg", "OK");

    return resultMap;
  }

}
