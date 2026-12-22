package tn.esprit.UsersService.services;

import tn.esprit.UsersService.dto.RoleDTO;
import tn.esprit.UsersService.enums.NomRole;

import java.util.List;

public interface IRoleService {

    RoleDTO addRole(RoleDTO request);

    List<RoleDTO> getAllRoles();

    RoleDTO getRoleById(Long id);

    RoleDTO getRoleByNom(NomRole nom);

    RoleDTO updateRole(Long id, RoleDTO request);

    void deleteRole(Long id);
}