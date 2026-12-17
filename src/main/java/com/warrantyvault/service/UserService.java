
package com.warrantyvault.service;

import com.warrantyvault.dto.RegisterRequest;
import com.warrantyvault.entity.User;

public interface UserService {

    User register(RegisterRequest request);

}
