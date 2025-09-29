package it.exam.backoffice.notice.controller;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;   // 🔹 추가
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import it.exam.backoffice.notice.dto.NoticeDTO;
import it.exam.backoffice.notice.service.NoticeService;
import it.exam.backoffice.security.dto.UserSecureDTO;
import it.exam.backoffice.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1/notices")
public class NoticeRestController {

    private final NoticeService noticeService;

    // 게시글 전체 목록
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNoticeList(
            @PageableDefault(size = 10, page = 0, sort = "createDate", direction = Direction.DESC) Pageable pageable)
            throws Exception {
        log.info("-------게시글 목록 가져오기--------");
        Map<String, Object> resultMap = noticeService.getNoticeList(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.ok(resultMap));
    }

    // 게시글 상세
    @GetMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<NoticeDTO.Detail>> getNotice(@PathVariable int noticeId) throws Exception {
        log.info("{}번 게시글 가져오기", noticeId);
        NoticeDTO.Detail detail = noticeService.getNotice(noticeId);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.ok(detail));
    }

    // 게시글 등록
    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> writeNotice(
            @ModelAttribute NoticeDTO.Request request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws Exception {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserSecureDTO user = (UserSecureDTO) authentication.getPrincipal();

        request.setWriter(user.getUserId());

        request.setFiles(files);
        Map<String, Object> resultMap = noticeService.writeNotice(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(resultMap));
    }

    // 게시글 수정
    @PutMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateNotice(
            @PathVariable int noticeId,
            @ModelAttribute NoticeDTO.Request request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) throws Exception {
        request.setNoticeId(noticeId);
        request.setFiles(files);
        Map<String, Object> resultMap = noticeService.updateNotice(request);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.ok(resultMap));
    }

    // 게시글 삭제
    @DeleteMapping("/{noticeId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteNotice(@PathVariable int noticeId) throws Exception {
        Map<String, Object> resultMap = noticeService.deleteNotice(noticeId);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.ok(resultMap));
    }

    // 특정 파일 삭제
    @DeleteMapping("/{noticeId}/files/{fileId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteFile(
            @PathVariable int noticeId,
            @PathVariable int fileId) throws Exception {

        Map<String, Object> resultMap = noticeService.deleteFile(fileId);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.ok(resultMap));
    }
}
