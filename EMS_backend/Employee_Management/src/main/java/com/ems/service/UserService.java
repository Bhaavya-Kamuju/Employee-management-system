package com.ems.service;

import java.util.List;
import com.ems.model.User;

public interface UserService {

    List<User> getEmployeesByHrId(Long hrId);

}
