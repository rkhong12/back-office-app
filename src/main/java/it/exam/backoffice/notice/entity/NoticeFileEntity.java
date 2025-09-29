package it.exam.backoffice.notice.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name ="tb_notice_files")
public class NoticeFileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int fileId;

    private String fileName;
    private String storedName;
    private String filePath;
    private Long fileSize;

    @Column(updatable = false)
    private LocalDateTime createDate;

    @ManyToOne
    @JoinColumn(name = "notice_id")
    private NoticeEntity notice;

    @PrePersist
    public void onCreate() {
        this.createDate = LocalDateTime.now();
    }
}
