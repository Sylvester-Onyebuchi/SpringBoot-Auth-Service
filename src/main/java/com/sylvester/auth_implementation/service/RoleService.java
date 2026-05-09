package com.sylvester.auth_implementation.service;


import com.sylvester.auth_implementation.entity.Role;
import com.sylvester.auth_implementation.exception.AlreadyExistException;
import com.sylvester.auth_implementation.exception.NotFoundException;
import com.sylvester.auth_implementation.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.management.relation.RoleNotFoundException;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;


    public void createRole(Role role) {
      if (roleRepository.findByRoleName(role.getRoleName()).isPresent()) {
          throw new AlreadyExistException("Role Already Exist. Try a different one");
      }
        roleRepository.save(role);
    }

    public Role findRoleByRoleName(String roleName) {
        return roleRepository.findByRoleName(roleName).orElseThrow(
                ()-> new NotFoundException("Role Not Found.")
        );

    }
}
