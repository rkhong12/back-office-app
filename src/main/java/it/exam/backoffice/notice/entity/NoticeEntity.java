package it.exam.backoffice.notice.entity;

import java.util.HashSet;
import java.util.Set;

// import it.exam.backoffice.common.domain.BaseEntity;
import it.exam.backoffice.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name ="tb_notice")
public class NoticeEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int noticeId;

    private String title;

    private String contents;

    private String writer;

    private int viewCount;

    @OneToMany(mappedBy="notice", cascade = CascadeType.ALL, orphanRemoval= true)
    private Set<NoticeFileEntity> fileList = new HashSet<>();

    public void addFiles(NoticeFileEntity entity) {
        if(fileList == null) this.fileList = new HashSet<>(); 
        entity.setNotice(this);
        fileList.add(entity);
    }
}
