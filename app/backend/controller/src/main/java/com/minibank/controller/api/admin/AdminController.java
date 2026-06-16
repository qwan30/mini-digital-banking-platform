package com.minibank.controller.api.admin;

import com.minibank.application.admin.AdminAccountResponse;
import com.minibank.application.admin.AdminAccountStatusChangeCommand;
import com.minibank.application.admin.AdminAccountStatusResponse;
import com.minibank.application.admin.AdminService;
import com.minibank.application.admin.AdminUserResponse;
import com.minibank.controller.shared.api.ApiResponse;
import com.minibank.controller.shared.api.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserResponse>>> listUsers() {
        return ResponseEntity.ok(ApiResponses.ok(adminService.listUsers()));
    }

    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<AdminAccountResponse>>> listAccounts() {
        return ResponseEntity.ok(ApiResponses.ok(adminService.listAccounts()));
    }

    @PatchMapping("/accounts/{accountId}/status")
    public ResponseEntity<ApiResponse<AdminAccountStatusResponse>> changeAccountStatus(
        @PathVariable UUID accountId,
        @Valid @RequestBody AdminAccountStatusRequest request,
        Authentication authentication
    ) {
        UUID actorId = UUID.fromString(authentication.getName());
        AdminAccountStatusResponse changed = adminService.changeAccountStatus(
            new AdminAccountStatusChangeCommand(actorId, accountId, request.status(), request.reason()));
        return ResponseEntity.ok(ApiResponses.ok(changed));
    }
}
