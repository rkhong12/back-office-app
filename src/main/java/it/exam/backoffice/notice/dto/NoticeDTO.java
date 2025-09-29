package it.exam.backoffice.notice.dto;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.annotation.JsonFormat;
import it.exam.backoffice.notice.entity.NoticeEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

public class NoticeDTO {

    // 리스트 응답용 DTO
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Response {
        private int noticeId;
        private String title;
        private String writer;
        private int viewCount;

        @JsonFormat(pattern ="yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createDate;

        @JsonFormat(pattern ="yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updateDate;

        public static Response of (NoticeEntity entity) {
            return Response.builder()
                   .noticeId(entity.getNoticeId())
                   .title(entity.getTitle())
                   .writer(entity.getWriter())
                   .viewCount(entity.getViewCount())
                   .createDate(entity.getCreateDate())
                   .updateDate(entity.getUpdateDate())
                   .build();
        }

        public LocalDateTime getModifiedDate(){
            return this.updateDate == null ? this.createDate : this.updateDate;
        }
    }

    // 상세보기 응답 DTO
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Detail {
        private int noticeId;
        private String title;
        private String writer;
        private String contents;
        private int viewCount;

        @JsonFormat(pattern ="yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createDate;

        @JsonFormat(pattern ="yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updateDate;

        private List<NoticeFileDTO> fileList;

        public static Detail of (NoticeEntity entity) {
            List<NoticeFileDTO> fileList =
                    entity.getFileList().stream()
                          .map(NoticeFileDTO::of).toList();

            return Detail.builder()
                   .noticeId(entity.getNoticeId())
                   .title(entity.getTitle())
                   .writer(entity.getWriter())
                   .contents(entity.getContents())
                   .viewCount(entity.getViewCount())
                   .createDate(entity.getCreateDate())
                   .updateDate(entity.getUpdateDate())
                   .fileList(fileList)
                   .build();
        }

        public LocalDateTime getModifiedDate(){
            return this.updateDate == null ? this.createDate : this.updateDate;
        }
    }

    // 요청 DTO
    @Data
    public static class Request {
        private int noticeId;

        @NotBlank(message = "제목은 필수 항목입니다.")
        private String title;

        @NotBlank(message = "내용은 필수 항목입니다.")
        private String contents;

        private String writer;

        private List<MultipartFile> files;
    }
}
