package it.exam.backoffice.notice.dto;

import java.time.LocalDateTime;
import it.exam.backoffice.notice.entity.NoticeFileEntity;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class NoticeFileDTO {

    private int fileId;
    private String fileName;     // 원본 파일명
    private String storedName;   // 저장 파일명
    private String filePath;     // 저장 경로
    private Long fileSize;       // 파일 크기 
    private LocalDateTime createDate;

    public static NoticeFileDTO of(NoticeFileEntity entity) {
        return NoticeFileDTO.builder()
              .fileId(entity.getFileId())
              .fileName(entity.getFileName())
              .storedName(entity.getStoredName())
              .filePath(entity.getFilePath())
              .fileSize(entity.getFileSize())   
              .createDate(entity.getCreateDate())
              .build();
    }
}
