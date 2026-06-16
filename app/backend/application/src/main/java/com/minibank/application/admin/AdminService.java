package com.minibank.application.admin;

import java.util.List;

public interface AdminService {

    List<AdminUserResponse> listUsers();

    List<AdminAccountResponse> listAccounts();

    AdminAccountStatusResponse changeAccountStatus(AdminAccountStatusChangeCommand command);
}
