package it.exam.backoffice.admin.controller;

import it.exam.backoffice.security.entity.UserEntity;
import it.exam.backoffice.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")
public class AdminUserController {

    private final UserRepository userRepository;

    // 회원 리스트 조회
    @GetMapping("/user")
    public ResponseEntity<Page<UserEntity>> getUserList(
            @RequestParam(required = false, defaultValue = "") String searchText,
            @RequestParam(required = false, defaultValue = "ALL") String delYn,
            @PageableDefault(size = 10, page = 0) Pageable pageable) {

        // 👉 여기서는 간단하게 전체 조회 (추후 검색 조건/삭제 여부 추가 가능)
        Page<UserEntity> result = userRepository.findAll(pageable);

        return ResponseEntity.ok(result);
    }
}
