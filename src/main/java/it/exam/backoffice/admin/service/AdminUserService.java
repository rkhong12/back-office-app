package it.exam.backoffice.admin.service;

import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface AdminUserService {

    Map<String, Object> getUserList(String searchText, String delYn, Pageable pageable);

}
